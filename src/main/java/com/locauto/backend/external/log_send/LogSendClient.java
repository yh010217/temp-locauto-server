package com.locauto.backend.external.log_send;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.amazonaws.services.s3.AmazonS3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
/*
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;*/

// 2) 업로더 컴포넌트
@Component
@RequiredArgsConstructor
@Slf4j
public class LogSendClient {

	// @Value("${app.logs.dir}")
	private String logDir = "./logs";

	private String filePrefix = "app-";

	private String bucket="temp-prob-bank-storage";

	private String s3Prefix="locauto-logging";

	// SDK v2 S3Client (리전/크리덴셜은 환경변수 또는 인스턴스 프로파일 권장)
	private final AmazonS3 s3;

	// 매분 20초 (Asia/Seoul 기준) — 현재 시각의 "이전 시간" 파일만 업로드
	@Scheduled(cron = "20 * * * * *", zone = "Asia/Seoul")
	public void shipSnapshotEvery3m() {
		try {
			ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Seoul"));
			ZonedDateTime target = now.minusMinutes(1);
			String hourStr = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm").format(target);

			// logback 예시 패턴: app-YYYY-MM-dd_HH-mm.log
			Path path = Paths.get(logDir, filePrefix + hourStr + ".log");
			log.info("path signature : {}", path);
			if (!Files.exists(path)) {
				log.info("No rolled log to ship: {}", path);
				return;
			}

			// S3 키: logs/myapp/yyyy/MM/dd/HH/app-....
			String key = String.format("%s/%s/%s/%s/%s/%s",
				s3Prefix,
				target.format(DateTimeFormatter.ofPattern("yyyy")),
				target.format(DateTimeFormatter.ofPattern("MM")),
				target.format(DateTimeFormatter.ofPattern("dd")),
				target.format(DateTimeFormatter.ofPattern("HH")),
				path.getFileName().toString()
			);

			log.info("Uploading {} to s3://{}/{}", path, bucket, key);


			s3.putObject(bucket, key,path.toFile());

			// 중복 업로드 방지를 위해 삭제 또는 이동
			Files.deleteIfExists(path);
			log.info("Shipped and removed local file: {}", path);

		} catch (Exception e) {
			log.warn("Failed to ship log to S3", e);
			// 간단한 재시도/백오프나 Dead-letter(다음 회차 재시도) 전략을 추가해도 좋습니다.
		}
	}
}
