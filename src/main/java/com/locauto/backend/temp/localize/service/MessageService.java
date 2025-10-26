package com.locauto.backend.temp.localize.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locauto.backend.common.exception.LambdaInvokeFailException;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;
import com.locauto.backend.temp.localize.persistence.PendingRepository;
import com.locauto.backend.temp.localize.runner.PollingScheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

// TODO : 나중에 추상화
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

	private final SqsAsyncClient sqs;

	private int maxMessages = 3;
	private int waitSeconds = 10;
	private int visibilitySeconds = 180;
	@Value("${custom.aws.sqs.queue-url}")
	private String queueUrl;

	private final LocalizeStorageService storageService;
	private final LocalizeFunctionService localizeFunction;
	private final ObjectMapper objectMapper;
	private final PendingRepository pendingRepository;
	private final PollingScheduler pollingScheduler;

	public void getMessagesAndTranslate() {
		try {
			List<Message> messages = getQueueMessage();
			if (messages == null || messages.isEmpty())
				return;

			log.debug("Received {} messages", messages.size());

			// 병렬 처리하고 싶으면 여기서 CompletableFuture로 분기 가능
			for (Message m : messages) {
				translateWithFunction(m);
			}
		} catch (Exception e) {
			log.error("SQS poll error", e);
		}
	}

	private void translateWithFunction(Message m) {
		String receiptHandle = m.receiptHandle();

		String jobId;
		Long projectId;
		try {
			// 1) 메시지 파싱
			jobId = parseJobId(m.body());
			projectId = parseProjectId(m.body());
		} catch (JsonProcessingException | NumberFormatException e) {
			// 파싱 오류: 삭제 처리하여 재시도 방지
			log.error("Failed to parse SQS message body. Deleting message to prevent retry. receiptHandle={}",
				receiptHandle, e);
			sqs.deleteMessage(b -> b.queueUrl(queueUrl).receiptHandle(receiptHandle));
			return;
		}
		translateWithFunction(receiptHandle, projectId, jobId);
	}

	private void translateWithFunction(String receiptHandle, Long projectId, String jobId) {
		try {
			// 2) 멱등성 체크(중복 수신 대비): requestId 기반으로 '처리 완료' 여부 확인
			if (pendingRepository.isAlreadyDone(projectId, jobId)) {
				deleteMessage(receiptHandle, projectId, jobId);
				return;
			}

			// 3) S3에서 payload 로드
			TranslateRequestWithId payload = storageService.getRequestData(projectId, jobId);

			// 4) 실제 처리 (번역/로컬라이즈 호출)
			localizeFunction.invokeLocalizeAsync(payload, receiptHandle);

		} catch (LambdaInvokeFailException e) {
			// Lambda 호출 실패: 삭제하지 않음 → Visibility 끝나면 SQS가 재전달 → maxReceiveCount 넘으면 DLQ 자동 이동
			log.error("Failed to invoke Lambda function. Message will be retried by SQS. receiptHandle={}",
				receiptHandle, e);
			// (선택) 지수 백오프 등으로 visibility 연장 가능
		} catch (Exception e) {
			// 알 수 없는 오류: 삭제하지 않음 → Visibility 끝나면 SQS가 재전달 → maxReceiveCount 넘으면 DLQ 자동 이동
			log.error("Unexpected error. Message will be retried by SQS.", e);
		}
	}

	private String parseJobId(String body) throws JsonProcessingException {
		return objectMapper.readTree(body).path("jobId").asText();
	}

	private Long parseProjectId(String body) throws JsonProcessingException, NumberFormatException {
		return Long.parseLong(objectMapper.readTree(body).path("projectId").asText());
	}

	public List<Message> getQueueMessage() throws ExecutionException, InterruptedException {
		ReceiveMessageRequest req = ReceiveMessageRequest.builder()
			.queueUrl(queueUrl)
			.maxNumberOfMessages(maxMessages)
			.waitTimeSeconds(waitSeconds)
			// 재시도 판단용으로 수신 시 속성 포함
			.attributeNames(QueueAttributeName.ALL)
			.messageAttributeNames("All")
			.visibilityTimeout(visibilitySeconds) // 수신과 동시에 초기 visibility 설정
			.build();

		ReceiveMessageResponse resp = sqs.receiveMessage(req).get();
		return resp.messages();
	}

	public void deleteMessage(String receiptHandle, Long projectId, String jobId) {
		sqs.deleteMessage(b -> b.queueUrl(queueUrl).receiptHandle(receiptHandle));
		storageService.deleteRequestData(projectId, jobId);
	}

	public boolean checkQueueDepth() {
		try {
			Map<String, String> attrs = sqs.getQueueAttributes(b -> b.queueUrl(queueUrl)
					.attributeNamesWithStrings("ApproximateNumberOfMessages", "ApproximateNumberOfMessagesNotVisible",
						"ApproximateNumberOfMessagesDelayed"))
				.get()
				.attributesAsStrings();

			int visible = Integer.parseInt(attrs.getOrDefault("ApproximateNumberOfMessages", "0"));
			int notVisible = Integer.parseInt(attrs.getOrDefault("ApproximateNumberOfMessagesNotVisible", "0"));
			int delayed = Integer.parseInt(attrs.getOrDefault("ApproximateNumberOfMessagesDelayed", "0"));

			log.info("SQS Queue Depth - Visible: {}, NotVisible: {}", visible, notVisible);

			return (visible == 0 && notVisible == 0 && delayed == 0);
		} catch (Exception e) {
			log.error("Failed to check SQS queue depth", e);
			return false;
		}
	}

	public void retryTranslationError(String queueReceiptHandle, Long projectId, String jobId) {
		sqs.changeMessageVisibility(b -> b.queueUrl(queueUrl)
			.receiptHandle(queueReceiptHandle)
			.visibilityTimeout(0));
		log.info("Changed message visibility to 0 for retry. projectId={}, jobId={}", projectId, jobId);
		pollingScheduler.runWithSchedulerPaused(() -> translateWithFunction(queueReceiptHandle, projectId, jobId));
	}
}


/*
	private void changeVisibility(String receiptHandle, int seconds) {
		sqs.changeMessageVisibility(b -> b.queueUrl(queueUrl)
			.receiptHandle(receiptHandle)
			.visibilityTimeout(seconds));
	}

	private int backoffSeconds(Message m) {
		// SQS가 제공하는 ApproximateReceiveCount로 지수 백오프
		String countStr = m.attributes().getOrDefault("ApproximateReceiveCount", "1");
		int n = Integer.parseInt(countStr);
		// 30 * 2^(n-1), 상한 15분 예시
		return Math.min(30 * (1 << (n - 1)), 900);
	}*/
/*
	private String getS3Payload(String key) {
		try (var resp = s3.getObject(b -> b.bucket(System.getProperty("custom.s3.bucket", "locauto-localize"))
			.key(key))) {
			return new String(resp.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RetryableException("S3 read failed", e);
		}
	}*/