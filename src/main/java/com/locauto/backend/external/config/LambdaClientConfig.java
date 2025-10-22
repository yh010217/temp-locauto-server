package com.locauto.backend.external.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaAsyncClient;

@Configuration
public class LambdaClientConfig {
	@Value("${aws.access-key}")
	private String accessKey;

	@Value("${aws.secret-key}")
	private String secretKey;

	@Value("${aws.region}")
	private String region;

	@Bean
	public LambdaAsyncClient lambdaClient() {
		return LambdaAsyncClient.builder()
			.region(Region.of(region))
			.credentialsProvider(
				StaticCredentialsProvider.create(
					AwsBasicCredentials.create(accessKey, secretKey)
				)
			).overrideConfiguration(
				ClientOverrideConfiguration.builder()
					.apiCallTimeout(Duration.ofSeconds(300))
					.apiCallAttemptTimeout(Duration.ofSeconds(300))
					.build()
			).httpClientBuilder(NettyNioAsyncHttpClient.builder()
				.maxConcurrency(30) // 병렬 처리 수 조절
				.connectionTimeout(Duration.ofSeconds(300))
				.readTimeout(Duration.ofSeconds(300))
			)
			.build();
	}
}
