package com.locauto.backend.domain.change.adapter.out.persistence.mapper;

import com.locauto.backend.domain.change.adapter.out.persistence.entity.VersionJpaEntity;
import com.locauto.backend.domain.change.domain.Version;

public class VersionJpaMapper {
	public static Version toDomain(VersionJpaEntity versionJpa) {
		int previousVersionNumber = 0;
		if(versionJpa.getPreviousVersionNumber() != null){
			previousVersionNumber = versionJpa.getVersionNumber();
		}

		return new Version(versionJpa.getProject().getId(), versionJpa.getVersionNumber(), previousVersionNumber);
	}

	// 이거는 project 변화 탐지 용이어서 previous 없어도 됨
	public static Version toDomainWithLastUpdated(VersionJpaEntity versionJpa) {
		// 현재 버전의 created at 이 마지막 변화겠지
		return new Version(versionJpa.getProject().getId(), versionJpa.getVersionNumber(), versionJpa.getCreatedAt());
	}
}
