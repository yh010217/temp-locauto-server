package com.locauto.backend.temp.localize.runner;

import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.locauto.backend.temp.localize.entity.runner.LocalizeRequestedEvent;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocalizeJobRunner {

	private final QueuePublisher sqsPublisher;
	private final PollingScheduler pollingScheduler;

	@Async("localizeExecutor")
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void on(LocalizeRequestedEvent event) {
		List<TranslateRequestWithId> translateRequestWithIds = event.requestList();
		log.info("Localize job started. requestCount={}, projectId={}", translateRequestWithIds.size(), event.projectId());
		sqsPublisher.publishBatch(event.projectId(),translateRequestWithIds);
		pollingScheduler.startPollingIfStopped();
	}

}
/*try {
			log.info("Localize job started. jobId={}", event.jobId());
			worker.run(event.jobId());
			log.info("Localize job finished. jobId={}", event.jobId());
		} catch (Exception e) {
			log.error("Localize job failed. jobId={}", event.jobId(), e);
			// 실패 상태 업데이트가 필요하면 여기에서 처리
		}*/