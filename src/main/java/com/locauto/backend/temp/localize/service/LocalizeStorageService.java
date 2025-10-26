package com.locauto.backend.temp.localize.service;

import java.io.ByteArrayInputStream;

import org.springframework.stereotype.Service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locauto.backend.external.translate.dto.TranslateRequestData;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalizeStorageService {

	private String fileSuffix = ".json";

	private String bucket = "temp-prob-bank-storage";

	private String s3Prefix = "locauto-localize";
	private final ObjectMapper objectMapper;
	private final AmazonS3 s3;

	public void storeLocalizeRequest(TranslateRequestData requestData, Long projectId, String jobId) throws
		JsonProcessingException {
		TranslateRequestWithId requestWithJob = TranslateRequestWithId.fromData(requestData);
		requestWithJob.setJobId(jobId);
		requestWithJob.setProjectId(projectId);
		byte[] jsonBytes = objectMapper
			.writerWithDefaultPrettyPrinter()
			.writeValueAsBytes(requestWithJob);

		String key = String.format("%s/%s/%s%s",
			s3Prefix,
			projectId,
			jobId,
			fileSuffix
		);

		log.info("Uploading {} to s3://{}/{}", jobId, bucket, key);
		ObjectMetadata metadata = new ObjectMetadata();

		metadata.setContentType("application/json; charset=utf-8");
		metadata.setContentLength(jsonBytes.length);

		s3.putObject(bucket, key, new ByteArrayInputStream(jsonBytes), metadata);

	}
	public TranslateRequestWithId getRequestData(Long projectId, String jobId){
		String key = String.format("%s/%s/%s%s",
			s3Prefix,
			projectId,
			jobId,
			fileSuffix
		);
		var s3Object = s3.getObject(bucket, key);
		try (var inputStream = s3Object.getObjectContent()) {
			return objectMapper.readValue(inputStream, TranslateRequestWithId.class);
		} catch (Exception e) {
			log.error("Error retrieving request data from S3 for projectId: {}, jobId: {}", projectId, jobId, e);
			throw new RuntimeException("Failed to retrieve request data from S3", e);
		}
	}

	public void deleteRequestData(Long projectId, String jobId) {
		String key = String.format("%s/%s/%s%s",
			s3Prefix,
			projectId,
			jobId,
			fileSuffix
		);
		s3.deleteObject(bucket, key);
		log.info("Deleted request data from S3 for projectId: {}, jobId: {}", projectId, jobId);
	}
}
