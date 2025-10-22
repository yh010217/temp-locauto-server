package com.locauto.backend.domain.asset.application.dto.push.model;

import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.asset.domain.Diff;
import com.locauto.backend.domain.change.domain.Change;
import com.locauto.backend.domain.change.domain.Version;

import lombok.Builder;
import lombok.Getter;

@Getter
public class PushAggregate {
	// private final Assets assets;
	private final Change change;
	private final Version version;

	@Builder
	public PushAggregate(Change change, Version version) {
		this.change = change;
		this.version = version;
	}
	/*
	@Builder
	public PushAggregate(Assets assets, Change change, Version version) {
		this.assets = assets;
		this.change = change;
		this.version = version;
	}*/
}
