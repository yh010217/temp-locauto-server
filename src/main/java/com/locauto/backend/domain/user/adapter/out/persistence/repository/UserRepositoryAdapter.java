package com.locauto.backend.domain.user.adapter.out.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.mapper.UserJpaMapper;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.dto.model.AppUserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;
import com.locauto.backend.domain.user.domain.User;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {
	private final UserJpaRepository userJpaRepository;
	private final AccountKeyJpaRepository accountKeyJpaRepository;

	@Override
	public Optional<User> getUserBySupaUid(String supaUid) {
		Optional<UserJpaEntity> userJpaEntity = userJpaRepository.findBySupaUid(UUID.fromString(supaUid));
		return userJpaEntity.map(UserJpaMapper::toDomain);
	}

	@Override
	public Optional<UserModel> getUserByAccountKey(String accountKeyValue) {

		// Optional<UserJpaEntity> accountJpaEntity = userJpaRepository.findByAccountKey(accountKeyValue);
		Optional<UserJpaEntity> userJpaEntity = accountKeyJpaRepository.findUserByAccountKey(accountKeyValue);
		return userJpaEntity.map(account -> new UserModel(account.getId()));
	}

	@Override
	public boolean isExistByUserId(String userId) {
		return userJpaRepository.findBySupaUid(UUID.fromString(userId)).isPresent();
	}

	@Override
	public void createUser(String userId) {
		UserJpaEntity userJpaEntity = UserJpaEntity.builder()
			.supaUid(UUID.fromString(userId))
			.build();
		userJpaRepository.save(userJpaEntity);
	}

	@Override
	public Optional<AppUserModel> loadAppUserBySupaUid(String supaUid) {
		Optional<UserJpaEntity> userJpaEntity = userJpaRepository.findBySupaUid(UUID.fromString(supaUid));
		return userJpaEntity.map(user -> new AppUserModel(user.getId(),user.getSupaUid().toString()));
	}

}
