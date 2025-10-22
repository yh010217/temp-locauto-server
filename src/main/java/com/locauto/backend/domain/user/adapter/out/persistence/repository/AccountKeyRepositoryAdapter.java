package com.locauto.backend.domain.user.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.locauto.backend.domain.user.adapter.out.persistence.entity.AccountKeyJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;
import com.locauto.backend.domain.user.application.dto.model.AccountKeyModel;
import com.locauto.backend.domain.user.application.dto.model.AppUserModel;
import com.locauto.backend.domain.user.application.port.out.AccountKeyRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AccountKeyRepositoryAdapter implements AccountKeyRepository {
	private final UserJpaRepository userJpaRepository;
	private final AccountKeyJpaRepository accountKeyJpaRepository;

	@Override
	public AccountKeyModel createAccountKey(String keyName, String accountKey, AppUserModel user) {
		UserJpaEntity userJpaEntity = userJpaRepository.findById(user.getId()).get();//있으니까 넘어옴, 예외처리 불필요
		AccountKeyJpaEntity accountKeyJpa = AccountKeyJpaEntity.builder()
			.accountKey(accountKey)
			.user(userJpaEntity)
			.keyName(keyName)
			.build();
		accountKeyJpaRepository.save(accountKeyJpa);
		return new AccountKeyModel(accountKeyJpa.getId(), accountKeyJpa.getKeyName(), accountKeyJpa.getAccountKey());
	}

	@Override
	public List<AccountKeyModel> getAccountKeysBySupaUid(String supaUid) {
		List<AccountKeyJpaEntity> accountKeyJpaList = accountKeyJpaRepository.findByUserSupaUid(
			UUID.fromString(supaUid));
		return accountKeyJpaList.stream()
			.map(akJpa -> new AccountKeyModel(akJpa.getId(), akJpa.getKeyName(), akJpa.getAccountKey()))
			.toList();
	}

	@Override
	public Optional<AccountKeyModel> getAccountKeyByIdAndSupaUid(String accountKeyId, String supaUid) {
		Optional<AccountKeyJpaEntity> accountKeyJpa
			= accountKeyJpaRepository.findByIdAndUserSupaUid(accountKeyId, UUID.fromString(supaUid));
		return accountKeyJpa.map(akJpa -> new AccountKeyModel(akJpa.getId(), akJpa.getKeyName(), akJpa.getAccountKey()));
	}

	@Override
	public void deleteAccountKey(AccountKeyModel toDeleteAccountKey) {
		AccountKeyJpaEntity toDeleteAccountKeyJpa = accountKeyJpaRepository.findById(toDeleteAccountKey.getId()).get();
		accountKeyJpaRepository.delete(toDeleteAccountKeyJpa);
	}
}
