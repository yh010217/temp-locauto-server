package com.locauto.backend.domain.user.adapter.out.persistence.entity;

//-- 1. 새 테이블 생성
// CREATE TABLE account_key (
//   id TEXT PRIMARY KEY,  -- 기존 tracking_id
//   account_key TEXT NOT NULL,
//   app_user_id INTEGER NOT NULL,
//   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
//   CONSTRAINT fk_app_user FOREIGN KEY (app_user_id) REFERENCES app_user(id) ON DELETE CASCADE
// );

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account_key")
@Getter
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
public class AccountKeyJpaEntity {
	@Id
	private String id;

	@Column(name = "account_key", nullable = false)
	private String accountKey;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "app_user_id", nullable = false)
	private UserJpaEntity user;

	@Column(name = "key_name")
	private String keyName;
	@CreatedDate
	private LocalDateTime createdAt;

	@PrePersist
	public void assignId() {
		this.id = UUID.randomUUID().toString();
	}

	@Builder
	public AccountKeyJpaEntity(String keyName, String accountKey, UserJpaEntity user) {
		this.keyName = keyName;
		this.accountKey = accountKey;
		this.user = user;
	}
}
