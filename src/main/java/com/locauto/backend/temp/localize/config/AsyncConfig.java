package com.locauto.backend.temp.localize.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {
	@Bean(name = "localizeExecutor")
	public TaskExecutor localizeExecutor() {
		ThreadPoolTaskExecutor t = new ThreadPoolTaskExecutor();
		t.setCorePoolSize(4);
		t.setMaxPoolSize(8);
		t.setQueueCapacity(100);
		t.setThreadNamePrefix("localize-");
		t.initialize();
		return t;
	}
}
