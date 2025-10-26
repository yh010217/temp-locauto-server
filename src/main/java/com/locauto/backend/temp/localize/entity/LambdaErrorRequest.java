package com.locauto.backend.temp.localize.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class LambdaErrorRequest {
	private String jobId;
	private String queueReceiptHandle;
	private Integer attemptCount;
	private String errorMessage;
}
