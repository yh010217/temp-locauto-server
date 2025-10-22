package com.locauto.backend.domain.project.application.port.in;

public interface RuleUseCase {
	void updateRule(String rule, Long projectId,String supaUid);

	String getRules(Long projectId, String supaUid);
}
