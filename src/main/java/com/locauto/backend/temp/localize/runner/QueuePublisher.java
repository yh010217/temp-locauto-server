package com.locauto.backend.temp.localize.runner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;
import com.locauto.backend.temp.localize.service.LocalizeStorageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.BatchResultErrorEntry;
import software.amazon.awssdk.services.sqs.model.SendMessageBatchRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageBatchRequestEntry;
import software.amazon.awssdk.services.sqs.model.SendMessageBatchResponse;

@Component
@Slf4j
@RequiredArgsConstructor
public class QueuePublisher {

	private final SqsAsyncClient sqs; // bean 구성 필요
	private final LocalizeStorageService storageService;
	private final ObjectMapper objectMapper; // bean 구성 필요

	@Value("${custom.aws.sqs.queue-url}")
	private String queueUrl;

	public void publishBatch(Long projectId, List<TranslateRequestWithId> requests) {
		for (TranslateRequestWithId request : requests) {
			try {
				storageService.storeLocalizeRequest(request, projectId, request.getJobId());
			} catch (JsonProcessingException je) {
				log.error("Failed to store localize request to S3 because of json processing jobId={}",
					request.getJobId(), je);
				// 예외 처리 로직 추가 (재시도, 알림 등)
			} catch (Exception e) {
				log.error("Failed to store localize request to S3. jobId={}", request.getJobId(), e);
			}
		}
		for (int i = 0; i < requests.size(); i += 10) {
			List<TranslateRequestWithId> chunk = requests.subList(i, Math.min(i + 10, requests.size()));
			sendChunk(projectId, chunk, 0);
		}
	}

	private void sendChunk(Long projectId, List<TranslateRequestWithId> chunk, int attempt) {
		List<SendMessageBatchRequestEntry> entries = new ArrayList<>(chunk.size());
		for (int idx = 0; idx < chunk.size(); idx++) {
			TranslateRequestWithId request = chunk.get(idx);

			// 메시지 body는 가볍게: 필요한 최소 필드 + S3 포인터
			String body = toJson(Map.of(
				"jobId", request.getJobId(),
				"projectId", projectId
			));

			// 배치 내 unique Id 필수
			SendMessageBatchRequestEntry e = SendMessageBatchRequestEntry.builder()
				.id("m-" + idx)
				.messageBody(body)
				// FIFO 사용 시:
				// .messageGroupId(String.valueOf(projectId))
				// .messageDeduplicationId(r.requestId())
				.build();

			entries.add(e);
		}

		SendMessageBatchRequest req = SendMessageBatchRequest.builder()
			.queueUrl(queueUrl)
			.entries(entries)
			.build();

		sqs.sendMessageBatch(req).whenComplete((resp, ex) -> {
			if (ex != null) {
				log.error("SQS batch send failed (size={}).", chunk.size(), ex);
				// 전체 실패 재시도(백오프) 로직 넣어도 OK
				retryFailed(projectId, chunk, attempt);
				return;
			}
			// 부분 실패 처리
			if (!resp.failed().isEmpty()) {
				resp.failed().forEach(f -> log.warn("SQS send failed id={}, code={}, msg={}",
					f.id(), f.code(), f.message()));
				// 실패 항목만 추려 재시도 (지수 백오프 + Jitter 권장)
				retryFailedSpecific(resp, projectId, chunk, attempt);
			}
		});
	}

	private void retryFailedSpecific
		(SendMessageBatchResponse resp, Long projectId, List<TranslateRequestWithId> chunk, int attempt) {
		// resp.failed().id() 와 chunk index 매핑 필요(m-<idx> 이용)
		List<TranslateRequestWithId> failed = new ArrayList<>();
		for (BatchResultErrorEntry fe : resp.failed()) {
			int idx = Integer.parseInt(fe.id().substring(2)); //m- 제거
			failed.add(chunk.get(idx));
		}
		// 간단 재시도 (실서비스는 백오프 + 최대 횟수 + DLQ 조합 권장)
		if (!failed.isEmpty()) {
			retryFailed(projectId, failed, attempt);
		}
	}

	private void retryFailed(Long projectId, List<TranslateRequestWithId> chunk, int attempt) {
		// 간단 재시도 (실서비스는 백오프 + 최대 횟수 + DLQ 조합 권장)
		log.info("Retrying {} messages.", chunk.size());
		if (attempt < 5) {
			sendChunk(projectId, chunk, attempt + 1);
		}
	}

	private String toJson(Object o) {
		try {
			return objectMapper.writeValueAsString(o);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

}
