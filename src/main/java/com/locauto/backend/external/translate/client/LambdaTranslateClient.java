package com.locauto.backend.external.translate.client;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.util.concurrent.RateLimiter;
import com.locauto.backend.external.translate.dto.TranslateRequestData;
import com.locauto.backend.external.translate.port.TranslateClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaAsyncClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;

@Component
@RequiredArgsConstructor
@Slf4j
public class LambdaTranslateClient implements TranslateClient {
	private final ObjectMapper objectMapper;
	private final LambdaAsyncClient lambdaAsyncClient;
	private final ExecutorService executor = Executors.newFixedThreadPool(5); // 병렬 수 조절

	@Override
	public List<String> translate(List<TranslateRequestData> requestList) {
		Long startTime = System.currentTimeMillis();

		RateLimiter rateLimiter = RateLimiter.create(5); // 3 requests per second

		List<CompletableFuture<String>> futures = requestList.stream()
			.map(req -> {
				Double rate = rateLimiter.acquire(); // RateLimiter를 사용하여 속도 제한
				System.out.println("RateLimiter acquired: " + rate);
				return invokeTranslateColumn(req);
			})
			.toList();

		List<String> response = futures.stream()
			.map(CompletableFuture::join).toList();
		Long endTime = System.currentTimeMillis();
		System.out.println("Lambda Translate Time: " + (endTime - startTime) + "ms");
		return response;
	}

	private CompletableFuture<String> invokeTranslateColumn(TranslateRequestData inputData) {
		try {
			String payload = objectMapper.writeValueAsString(inputData);

			InvokeRequest request = InvokeRequest.builder()
				.functionName("lambda-ts-ai") // or full ARN
				.payload(SdkBytes.fromUtf8String(payload))
				.build();

			return lambdaAsyncClient.invoke(request)
				.thenApplyAsync(response -> {
					String result = response.payload().asUtf8String();
					// log.debug("Lambda response: {}", result);
					System.out.println("Lambda response: " + result);
					return result;
				}, executor)
				.exceptionally(ex -> {
					log.error("Lambda 호출 실패", ex);
					return "번역 실패"; // fallback 값
				});
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
