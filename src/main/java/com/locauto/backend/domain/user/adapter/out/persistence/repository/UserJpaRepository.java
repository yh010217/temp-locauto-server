package com.locauto.backend.domain.user.adapter.out.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity,Long> {
	Optional<UserJpaEntity> findBySupaUid(UUID supaUid);

}
