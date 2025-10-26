package com.locauto.backend.temp.localize.entity;

import java.util.List;

import com.locauto.backend.temp.localize.entity.function.LocalizedItem;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class LambdaFlushRequest {
	private boolean success;
	private String jobId;
	private String targetLanguage;
	private List<LocalizedItem> localizedItems;
	private String queueReceiptHandle;
}
