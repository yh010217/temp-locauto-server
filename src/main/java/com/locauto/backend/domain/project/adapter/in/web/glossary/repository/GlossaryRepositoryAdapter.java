package com.locauto.backend.domain.project.adapter.in.web.glossary.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity.GlossaryJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity.GlossaryTextJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectJpaRepository;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectLanguageJpaRepository;
import com.locauto.backend.domain.project.application.model.GlossaryGetModel;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;
import com.locauto.backend.domain.project.application.model.GlossaryOneLanguageModel;
import com.locauto.backend.domain.project.application.model.GlossarySimpleModel;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class GlossaryRepositoryAdapter implements GlossaryRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final ProjectLanguageJpaRepository projectLanguageJpaRepository;
	private final GlossaryJpaRepository glossaryJpaRepository;
	private final GlossaryTextJpaRepository glossaryTextJpaRepository;

	@Override
	public void createGlossary(String glossaryId,String target, Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();

		GlossaryJpaEntity glossaryJpa = GlossaryJpaEntity.builder()
			.id(glossaryId)
			.project(projectJpa).targetText(target)
			.build();
		glossaryJpaRepository.save(glossaryJpa);

		// 호환 언어만 만들어줌
		List<ProjectLanguageJpaEntity> languageJpaEntities
			= projectLanguageJpaRepository.findByProjectId(project.getProjectId());
		List<Language> languageList = languageJpaEntities.stream().map(ProjectLanguageJpaEntity::getLanguage).toList();

		List<GlossaryTextJpaEntity> glossaryTextJpaList = new ArrayList<>();
		for (Language language : languageList) {
			GlossaryTextJpaEntity glossaryTextJpa = GlossaryTextJpaEntity.builder()
				.glossary(glossaryJpa).language(language).glossaryText(target)
				.build();
			glossaryTextJpaList.add(glossaryTextJpa);
		}
		glossaryTextJpaRepository.saveAll(glossaryTextJpaList);

	}

	@Override
	public List<GlossaryGetModel> getGlossaries(Project project) {
		// project 는 이미 있으니까 여기로 올 수 있음
		ProjectJpaEntity projectJpa
			= projectJpaRepository.findById(project.getProjectId()).get();
		List<GlossaryJpaEntity> glossaryJpaList = glossaryJpaRepository.findByProject(projectJpa);
		List<GlossaryTextJpaEntity> glossaryTextJpaList
			= glossaryTextJpaRepository.findByGlossaries(glossaryJpaList);

		Map<String, List<GlossaryTextJpaEntity>> glossaryTextMap = new HashMap<>();
		for (GlossaryTextJpaEntity glossaryTextJpa : glossaryTextJpaList) {
			String glossaryId = glossaryTextJpa.getGlossary().getId();
			if (!glossaryTextMap.containsKey(glossaryId)) {
				glossaryTextMap.put(glossaryId, new ArrayList<>());
			}
			glossaryTextMap.get(glossaryId).add(glossaryTextJpa);
		}

		List<GlossaryGetModel> glossaryGetModels = new ArrayList<>();
		for (GlossaryJpaEntity glossaryJpa : glossaryJpaList) {
			List<GlossaryTextJpaEntity> glossaryTextList = glossaryTextMap.get(glossaryJpa.getId());
			Map<Language, String> glossaryTextLanguageMap = new HashMap<>();
			for (GlossaryTextJpaEntity glossaryTextJpa : glossaryTextList) {
				glossaryTextLanguageMap.put(glossaryTextJpa.getLanguage(), glossaryTextJpa.getGlossaryText());
			}
			GlossaryGetModel glossaryGetModel = GlossaryGetModel.builder()
				.id(glossaryJpa.getId()).target(glossaryJpa.getTargetText()).glossaryTexts(glossaryTextLanguageMap)
				.build();
			glossaryGetModels.add(glossaryGetModel);
		}
		return glossaryGetModels;
	}

	@Override
	public GlossaryMultiLanguageModel getLanguageGlossaries(Project project, List<Language> languages) {
		ProjectJpaEntity projectJpa
			= projectJpaRepository.findById(project.getProjectId()).get();
		List<GlossaryJpaEntity> glossaryJpaList = glossaryJpaRepository.findByProject(projectJpa);
		List<GlossaryTextJpaEntity> glossaryTextJpaList
			= glossaryTextJpaRepository.findByGlossariesAndLanguages(glossaryJpaList, languages);
		Map<Language, GlossaryOneLanguageModel> glossaryMap = new HashMap<>();
		for (GlossaryTextJpaEntity glossaryText : glossaryTextJpaList) {
			Language language = glossaryText.getLanguage();
			String targetText = glossaryText.getGlossary().getTargetText();
			if (!glossaryMap.containsKey(language)) {
				glossaryMap.put(language, new GlossaryOneLanguageModel());
			}
			glossaryMap.get(language).putGlossaryText(targetText, glossaryText.getGlossaryText());
		}
		return new GlossaryMultiLanguageModel(glossaryMap);
	}


	@Override
	public Optional<GlossarySimpleModel> getGlossaryByIdAndProject(String glossaryId, Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		return glossaryJpaRepository.findByIdAndProject(glossaryId, projectJpa)
			.map(glossaryJpa -> new GlossarySimpleModel(glossaryId, glossaryJpa.getTargetText()));
	}

	@Override
	public void updateGlossary(Map<Language,String> toUpdateText, GlossarySimpleModel glossaryModel) {
		GlossaryJpaEntity glossaryJpa = glossaryJpaRepository.findById(glossaryModel.getId()).get();
		List<GlossaryTextJpaEntity> glossaryTextJpaList = glossaryTextJpaRepository.findByGlossary(glossaryJpa);
		// 검색 향상을 위한 Map
		Map<Language, GlossaryTextJpaEntity> glossaryTextMap = new HashMap<>();
		for (GlossaryTextJpaEntity glossaryTextJpa : glossaryTextJpaList) {
			glossaryTextMap.put(glossaryTextJpa.getLanguage(), glossaryTextJpa);
		}
		for (Map.Entry<Language, String> entry : toUpdateText.entrySet()) {
			if (glossaryTextMap.containsKey(entry.getKey())) {
				glossaryTextMap.get(entry.getKey()).setGlossaryText(entry.getValue());
			}
		}
		glossaryTextJpaRepository.saveAll(glossaryTextJpaList);
	}

	@Override
	public void deleteGlossary(GlossarySimpleModel glossaryModel) {
		GlossaryJpaEntity glossaryJpa = glossaryJpaRepository.findById(glossaryModel.getId()).get();
		glossaryJpaRepository.delete(glossaryJpa);
	}
}
