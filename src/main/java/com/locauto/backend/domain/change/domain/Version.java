package com.locauto.backend.domain.change.domain;

import java.time.LocalDateTime;

public class Version {
	private final int versionNumber;

	private Integer previousVersionNumber;

	private LocalDateTime createdAt;

	private Long projectId;

	public Version(long projectId, int versionNumber, int previousVersionNumber) {
		this.projectId = projectId;
		this.versionNumber = versionNumber;
		this.previousVersionNumber = previousVersionNumber;
	}
	public Version(long projectId, int versionNumber, LocalDateTime createdAt) {
		this.projectId = projectId;
		this.versionNumber = versionNumber;
		this.createdAt = createdAt;
	}


	private Version(int versionNumber, Integer previousVersionNumber) {
		this.versionNumber = versionNumber;
		this.previousVersionNumber = previousVersionNumber;
	}
	public static Version init() {
		return new Version(
			0,
			null // previousVersionId 없음
		);
	}

	public static Version next(Version latestVersion, Version previousVersion) {
		return new Version(
			latestVersion.getProjectId(),
			latestVersion.getVersionNumber() + 1,
			previousVersion.getVersionNumber()
		);
	}

	public int getVersionNumber() {
		return versionNumber;
	}

	public Integer getPreviousVersionNumber() {
		return previousVersionNumber;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public Long getProjectId() {
		return projectId;
	}
}
