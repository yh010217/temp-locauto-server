package com.locauto.backend.domain.project.adapter.in.web.glossary.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.application.model.GlossaryGetModel;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;
import com.locauto.backend.domain.project.application.model.GlossarySimpleModel;
import com.locauto.backend.domain.project.domain.Project;

public interface GlossaryRepository {
	void createGlossary(String glossaryId,String target, Project project);

	List<GlossaryGetModel> getGlossaries(Project project);

	void updateGlossary(Map<Language,String> toUpdateText, GlossarySimpleModel glossaryModel);

	void deleteGlossary(GlossarySimpleModel glossaryModel);

	Optional<GlossarySimpleModel> getGlossaryByIdAndProject(String glossaryId, Project project);

	GlossaryMultiLanguageModel getLanguageGlossaries(Project project, List<Language> languages);
}
