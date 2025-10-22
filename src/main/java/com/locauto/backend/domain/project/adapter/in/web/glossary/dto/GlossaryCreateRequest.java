package com.locauto.backend.domain.project.adapter.in.web.glossary.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@NoArgsConstructor
@Getter
public class GlossaryCreateRequest {
	private String id;
	private String target;
}
