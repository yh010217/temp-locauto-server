package com.locauto.backend.domain.project.application.port.out;

import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.domain.Project;

public interface ProjectLanguageRepository {
	List<Language> getProjectLanguagesByProject(Project project);

	boolean isLanguageExists(Project project, Language language);

	void addLanguage(Project project, Language language);

	void addLanguages(List<Language> languages, Long projectId);
}
