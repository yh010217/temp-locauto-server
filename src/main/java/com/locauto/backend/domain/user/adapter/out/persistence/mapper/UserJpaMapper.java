package com.locauto.backend.domain.user.adapter.out.persistence.mapper;

import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;
import com.locauto.backend.domain.user.domain.User;

public class UserJpaMapper {
	public static User toDomain(UserJpaEntity userJpaEntity){
		return new User(userJpaEntity.getId());
	}
}
