package com.locauto.backend.temp.localize.runner;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import com.locauto.backend.temp.localize.service.MessageService;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PollingScheduler {

	private final MessageService messageService;
	private final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

	// volatile: 다른 스레드에서 가시성 보장
	private volatile ScheduledFuture<?> future;

	private final AtomicInteger inFlight = new AtomicInteger(0);

	// 빠른 주기 (평상시)
	private Duration fastInterval = Duration.ofSeconds(5);
	private Duration pauseDuration = Duration.ofMinutes(1);
	private final int DRAIN_CONFIRM_TIMES = 3;

	// 재시작 중복 방지용(선택)
	private final AtomicBoolean restarting = new AtomicBoolean(false);

	@PostConstruct
	public void init() {
		scheduler.setPoolSize(2);                 // 폴링 + 제어 작업 동시 처리 여유
		scheduler.setThreadNamePrefix("sqs-poll-");
		scheduler.initialize();
	}

	/**
	 * 평상시 폴링 시작 (고정 주기)
	 */
	public synchronized void startPollingIfStopped() {
		if (future != null && !future.isCancelled())
			return; // 이미 실행 중
		future = scheduler.scheduleAtFixedRate(this::poll, fastInterval);
	}

	/*
	 * 1분 휴식 후 자동 재시작 (일반화된 pause 메서드)
	 */
	/*
	public synchronized void pauseFor(Duration duration) {
		if (!restarting.compareAndSet(false, true)) {
			// 이미 pause 예약 중이면 무시
			log.debug("Pause already scheduled. Skip.");
			return;
		}
		cancelIfRunning();
		Instant resumeAt = Instant.now().plus(duration);
		scheduler.schedule(this::startPollingIfStopped, resumeAt);
		log.warn("SQS polling paused for {} (resume at: {})", duration, resumeAt);
	}
*/
	/**
	 * 완전 정지 (재시작 예약 없음)
	 */
	public void stopIfDrained() {
		// 네트워크 호출을 synchronized 블록 밖에서
		scheduler.execute(() -> {
			int confirms = 0;
			while (confirms < DRAIN_CONFIRM_TIMES) {
				if (drainCheck()) {
					confirms++;
					sleep(200); // 짧은 안정화 대기
				} else {
					return;
				}
			}
			// 정말 비었음 → 안전하게 stop
			synchronized (this) {
				stopInternal();
			}
		});
	}

	private void stopInternal() {
		if (future != null && !future.isCancelled()) {
			future.cancel(true);
			future = null;
		}
	}

	private void cancelIfRunning() {
		if (future != null && !future.isCancelled()) {
			future.cancel(true); // true: 인터럽트 시도
			future = null;
		}
	}

	/**
	 * 실제 폴링 로직
	 */
	private void poll() {
		log.info("Polling SQS at {}", Instant.now());
		inFlight.incrementAndGet();
		messageService.getMessagesAndTranslate();
	}

	private boolean drainCheck() {
		boolean isCleanDepth = messageService.checkQueueDepth();
		return isCleanDepth && inFlight.get() == 0;
	}

	private static void sleep(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException ignored) {
			log.debug("Sleep interrupted");
		}
	}

	public void decrementInFlight() {
		inFlight.decrementAndGet();
	}

	public synchronized void runWithSchedulerPaused(Runnable externalTask) {
		boolean wasRunning = (future != null && !future.isCancelled());

		if (wasRunning) {
			stopInternal();
			log.info("Polling temporarily paused for external task...");
		}

		scheduler.schedule(() -> {
			try {
				log.info("Pause complete. Running external task...");
				externalTask.run();
				log.info("External task completed.");
			} catch (Exception e) {
				log.error("Error during external task", e);
			} finally {
				log.info("Resuming polling after external task...");
				startPollingIfStopped();
			}
		}, Instant.now().plus(pauseDuration));
	}

}
