package com.locauto.backend.domain.project.adapter.in.web.rule.put;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
public class RuleUpdateRequest {
	@Setter
	@NotNull
	private String rules;
}
