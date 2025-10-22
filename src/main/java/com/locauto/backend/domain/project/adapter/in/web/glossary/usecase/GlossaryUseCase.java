package com.locauto.backend.domain.project.adapter.in.web.glossary.usecase;

import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryCreateRequest;
import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryListResponse;
import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryUpdateRequest;
import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResult;

public interface GlossaryUseCase {
	void createGlossary(String glossaryId,String target, Long projectId, String supaUid);

	GlossaryListResult getGlossaries(Long projectId, String supaUid);

	void updateGlossary(Map<Language,String> toUpdateText, Long projectId, String glossaryId, String supaUid);

	void deleteGlossary(Long projectId, String glossaryId, String supaUid);
}
