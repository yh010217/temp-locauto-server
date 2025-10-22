package com.locauto.backend.domain.project.application;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.InvalidLanguageException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectLanguagesChecker {

	/** null 이거나 비어있을 때는 전체를 반환해줘야하니 validate 만 하는 건 안되고반환은 List로 */
	public List<Language> getToProcessLanguages(List<Language> commandLanguages, List<Language> projectLanguages) {
		if (commandLanguages == null || commandLanguages.isEmpty()) {
			return projectLanguages;
		}
		Set<Language> projectLanguageSet = new HashSet<>(projectLanguages);
		for (Language language : commandLanguages) {
			if (!projectLanguageSet.contains(language)) {
				throw InvalidLanguageException.notInProject(language);
			}
		}
		return commandLanguages;
	}
}
