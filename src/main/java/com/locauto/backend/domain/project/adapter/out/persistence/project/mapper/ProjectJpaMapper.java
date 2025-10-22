package com.locauto.backend.domain.project.adapter.out.persistence.project.mapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;
import com.locauto.backend.domain.project.domain.MetaData;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.adapter.out.persistence.mapper.UserJpaMapper;
import com.locauto.backend.domain.user.domain.User;

public class ProjectJpaMapper {

	public static Project toDomainWithoutUser(ProjectJpaEntity projectJpa){
		MetaData metaData = new MetaData(projectJpa.getOriginalLanguage(), projectJpa.getVersionNumber());
		return new Project.Builder()
			.projectId(projectJpa.getId())
			.meta(metaData)
			.rules(projectJpa.getRules()) // 여기서 tranlsations 까지는 필요 없음
			.description(projectJpa.getDescription())
			.credit(projectJpa.getCredit())
			.name(projectJpa.getName())
			.lastUpdatedAt(projectJpa.getLastModifiedAt())
			.build();
	}

	public static List<Project> toDomainWithLanguage
		(List<ProjectJpaEntity> projectJpaList, List<ProjectLanguageJpaEntity> projectLanguageJpaList) {

		Map<Long, List<Language>> languageMap = projectLanguageJpaList.stream()
			.collect(Collectors.groupingBy(
				langJpa -> langJpa.getProject().getId(),
				Collectors.mapping(ProjectLanguageJpaEntity::getLanguage, Collectors.toList())
			));

		return projectJpaList.stream()
			.map(projectJpa -> {
				MetaData meta = new MetaData(projectJpa.getOriginalLanguage(), projectJpa.getVersionNumber());
				List<Language> languages = languageMap.getOrDefault(projectJpa.getId(), List.of());
				return new Project.Builder()
					.projectId(projectJpa.getId())
					.meta(meta)
					.name(projectJpa.getName())
					.rules(projectJpa.getRules())
					.projectLanguages(languages)
					.lastUpdatedAt(projectJpa.getLastModifiedAt())
					.build();
			})
			.toList();
	}
}

/*

toDomainWithLanguage 는 다음과 같았음
		List<Project> projectList = new ArrayList<>();
		Map<ProjectJpaEntity, List<ProjectLanguageJpaEntity>> projectLanguageJpaListMap = new HashMap<>();

		for (ProjectLanguageJpaEntity projectLanguageJpa : projectLanguageJpaList) {
			ProjectJpaEntity projectJpaKey = projectLanguageJpa.getProject();
			if (!projectLanguageJpaListMap.containsKey(projectJpaKey)) {
				projectLanguageJpaListMap.put(projectJpaKey, new ArrayList<>());
			}
			projectLanguageJpaListMap.get(projectJpaKey).add(projectLanguageJpa);
		}

		for (ProjectJpaEntity projectJpaEntity : projectJpaList) {
			MetaData metaData = new MetaData(projectJpaEntity.getOriginalLanguage(),
				projectJpaEntity.getVersionNumber());
			List<Language> languageList = projectLanguageJpaListMap.get(projectJpaEntity).stream()
				.map(ProjectLanguageJpaEntity::getLanguage).toList();
			projectList.add(new Project.Builder()
				.projectId(projectJpaEntity.getId()).meta(metaData)
				.rules(projectJpaEntity.getRules()).projectLanguages(languageList)
				.build());
		}
		return projectList;
 */
