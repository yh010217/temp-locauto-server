package com.locauto.backend.domain.user.adapter.out.persistence.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "app_user")
@Getter
@NoArgsConstructor
public class UserJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "supa_uid")
	private UUID supaUid;
	@Column(name = "tracking_id", length = 64, unique = true)
	private String trackingId;

	@Builder
	public UserJpaEntity(UUID supaUid, String trackingId) {
		this.supaUid = supaUid;
		this.trackingId = trackingId;
	}
}
