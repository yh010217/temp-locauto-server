package com.locauto.backend.domain.project.adapter.in.web.project.create;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.validator.laguage.ValidLanguage;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateCommand;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Setter
public class ProjectCliCreateRequest {

	@NotBlank
	private String name;

	@Schema(allowableValues = {"ko", "en", "jp", "zh-CN", "es", "fr", "de", "pt-BR", "vi", "id", "it", "ru", "th"})
	private String baseLanguage;

	private List<String> targetLanguages;

	private String description;

	public ProjectCliCreateCommand toCommand() {
		if(baseLanguage == null || baseLanguage.isBlank() ) {
			baseLanguage = "en"; // 기본값 설정
		}
		Language baseLanguageToCommand = Language.from(baseLanguage);


		List<Language> targetLanguagesToCommand;
		if( targetLanguages == null ) {
			Set<Language> targetLanguagesSet = new HashSet<>();
			targetLanguagesSet.add(baseLanguageToCommand);
			targetLanguagesSet.add(Language.EN);
			targetLanguagesSet.add(Language.KO);
			targetLanguagesSet.add(Language.JP);
			targetLanguagesToCommand = new ArrayList<>(targetLanguagesSet);
		}else{
			targetLanguagesToCommand = targetLanguages.stream()
				.map(Language::from)
				.toList();
			targetLanguagesToCommand = new ArrayList<>(targetLanguagesToCommand);
		}
		return new ProjectCliCreateCommand(name, baseLanguageToCommand, description, targetLanguagesToCommand);
	}
}
