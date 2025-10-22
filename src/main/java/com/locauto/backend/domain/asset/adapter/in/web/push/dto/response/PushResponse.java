package com.locauto.backend.domain.asset.adapter.in.web.push.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;


@Getter
public class PushResponse {
	private Integer addedCount;
	private Integer modifiedCount;
	private Integer deletedCount;
	// private Integer newVersionNumber;

	// public PushResponse(int addedCount, int modifiedCount, int deletedCount, int newVersionNumber) {
	@Builder
	public PushResponse(int addedCount, int modifiedCount, int deletedCount) {
		this.addedCount = addedCount;
		this.modifiedCount = modifiedCount;
		this.deletedCount = deletedCount;
		// this.newVersionNumber = newVersionNumber;
	}
}
