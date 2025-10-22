package com.locauto.backend.domain.change.application.dto;

import com.locauto.backend.domain.change.domain.Version;

import lombok.Builder;

public class VersionPair {
	private final Version latestVersion;
	private final Version currentVersion;

	@Builder
	public VersionPair(Version latestVersion, Version currentVersion) {
		this.latestVersion = latestVersion;
		this.currentVersion = currentVersion;
	}

	public Version getLatestVersion() {
		return latestVersion;
	}

	public Version getCurrentVersion() {
		return currentVersion;
	}
}
