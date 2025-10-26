package com.locauto.backend.temp.localize.entity.translate;

import java.util.List;
import java.util.UUID;

import com.locauto.backend.external.translate.dto.SourceItem;
import com.locauto.backend.external.translate.dto.TranslateRequestData;

import lombok.Getter;
import lombok.Setter;

public class TranslateRequestWithId extends TranslateRequestData {
	@Getter
	@Setter
	private String jobId;

	@Getter
	@Setter
	private Long projectId;

	@Getter
	@Setter
	private String queueReceiptHandle;

	@Getter
	@Setter
	private Integer attemptCount = 0;

	public TranslateRequestWithId(String brandDescription, String targetLanguage, String tone,
		List<SourceItem> sourceItems) {
		super(brandDescription, targetLanguage, tone, sourceItems);
		this.jobId = UUID.randomUUID().toString();
	}

	public static TranslateRequestWithId fromData(TranslateRequestData requestData) {
		return new TranslateRequestWithId(
			requestData.getBrandDescription(),
			requestData.getTargetLanguage(),
			requestData.getTone(),
			requestData.getSourceItems()
		);
	}

}
