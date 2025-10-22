package com.locauto.backend.external.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
/*
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;*/

@Configuration
public class LoggingStorageConfig {

	@Value("${custom.aws.log.access-key}")
	private String accessKey;

	@Value("${custom.aws.log.secret-key}")
	private String secretKey;
/*
	@Bean
	public S3Client s3Client() {
		AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

		return S3Client.builder()
			.region(Region.of("kr-standard"))
			.endpointOverride(URI.create("https://kr.object.ncloudstorage.com"))
			.credentialsProvider(StaticCredentialsProvider.create(credentials))
			.serviceConfiguration(S3Configuration.builder()
				.pathStyleAccessEnabled(true) // Naver Cloud Object Storage는 path-style 필요
				.build())
			.build();

	}*/

	private String endPoint= "https://kr.object.ncloudstorage.com";
	private String regionName="kr-standard";

	@Bean
	public AmazonS3 amazonS3() {
		return AmazonS3ClientBuilder.standard()
			.withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(endPoint, regionName))
			.withCredentials(new AWSStaticCredentialsProvider(new BasicAWSCredentials(accessKey, secretKey)))
			.build();
	}
}