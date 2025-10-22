package com.locauto.backend.domain.change.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locauto.backend.domain.change.adapter.out.persistence.entity.ChangeJpaEntity;

public interface ChangeJpaRepository extends JpaRepository<ChangeJpaEntity,Long> {

}
