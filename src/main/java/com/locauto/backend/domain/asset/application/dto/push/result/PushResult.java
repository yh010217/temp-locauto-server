package com.locauto.backend.domain.asset.application.dto.push.result;

import lombok.Builder;
import lombok.Getter;

@Getter
public class PushResult {
	private int addedCount;

	private int modifiedCount;
	private int deletedCount;
	// private int newVersionNumber;
	// public PushResult(int addedCount, int modifiedCount, int deletedCount, int newVersionNumber) {
	@Builder
	public PushResult(int addedCount, int modifiedCount, int deletedCount) {
		this.addedCount = addedCount;
		this.modifiedCount = modifiedCount;
		this.deletedCount = deletedCount;
	}
}
