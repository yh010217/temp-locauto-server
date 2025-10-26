package com.locauto.backend.temp.localize.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locauto.backend.common.exception.LambdaInvokeFailException;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaAsyncClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.LambdaException;
import software.amazon.awssdk.services.lambda.model.LogType;

@Component
@RequiredArgsConstructor
@Slf4j
public class LocalizeFunctionService {

	@Value("${custom.aws.lambda.function-name}")
	private String functionName;
	private final ObjectMapper objectMapper;
	private final LambdaAsyncClient lambdaAsyncClient;

	public void invokeLocalizeAsync(TranslateRequestWithId payload, String receiptHandle) {
		try {
			payload.setQueueReceiptHandle(receiptHandle);
			byte[] body = objectMapper.writeValueAsBytes(payload);
			InvokeRequest request = InvokeRequest.builder()
				.functionName(functionName)
				.invocationType(InvocationType.EVENT) // **핵심: 비동기 트리거**
				.logType(LogType.NONE)
				.payload(SdkBytes.fromByteArray(body))
				.build();

			// 비동기 호출: future는 "요청 전송" 성공 여부만 알려주고, 함수 실행 완료는 기다리지 않음
			lambdaAsyncClient.invoke(request)
				.whenComplete((resp, ex) -> {
					if (ex != null) {
						log.warn("Lambda invoke failed: {}", ex);
						throw new LambdaInvokeFailException();
					}
					// InvocationType.EVENT의 경우 statusCode 202이면 정상 트리거
					log.debug("Lambda invoked (async). statusCode={}", resp.statusCode());
				});

		} catch (JsonProcessingException e) {
			log.warn("Failed to serialize payload for Lambda invoke", e);
		}
	}
}
