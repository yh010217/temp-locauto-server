package com.locauto.backend.external.log_send;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DummyLogTask {

	@Scheduled(cron = "0 * * * * *", zone = "Asia/Seoul") // 매분 0초
	public void writeDummyLog() {
		log.info("Heartbeat: log rotation trigger at {}", LocalDateTime.now());
	}
}
