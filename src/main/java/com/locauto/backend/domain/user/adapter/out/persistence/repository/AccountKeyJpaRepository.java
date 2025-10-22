package com.locauto.backend.domain.user.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.locauto.backend.domain.user.adapter.out.persistence.entity.AccountKeyJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;

public interface AccountKeyJpaRepository extends JpaRepository<AccountKeyJpaEntity, String> {

	@Query("SELECT ak FROM AccountKeyJpaEntity ak WHERE ak.user.supaUid = :supaUid")
	List<AccountKeyJpaEntity> findByUserSupaUid(UUID supaUid);

	@Query("SELECT ak FROM AccountKeyJpaEntity ak WHERE ak.id = :accountKeyId AND ak.user.supaUid = :supaUid")
	Optional<AccountKeyJpaEntity> findByIdAndUserSupaUid(String accountKeyId, UUID supaUid);

	@Query("""
 	SELECT au 
	FROM AccountKeyJpaEntity ak JOIN ak.user au 
	WHERE ak.accountKey = :accountKeyValue
	""")
	Optional<UserJpaEntity> findUserByAccountKey(String accountKeyValue);
}
