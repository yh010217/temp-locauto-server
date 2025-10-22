package com.locauto.backend.domain.asset.adapter.out.persistence.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.ChangeStatus;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.AssetItemNotFoundException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.AssetItemJpaEntity;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.TranslationJpaEntity;
import com.locauto.backend.domain.asset.adapter.out.persistence.mapper.AssetsJpaMapper;
import com.locauto.backend.domain.asset.application.dto.push.model.PushAggregate;
import com.locauto.backend.domain.asset.application.port.out.AssetsRepository;
import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.change.adapter.out.persistence.entity.ChangeJpaEntity;
import com.locauto.backend.domain.change.adapter.out.persistence.entity.VersionJpaEntity;
import com.locauto.backend.domain.change.adapter.out.persistence.repository.ChangeJpaRepository;
import com.locauto.backend.domain.change.adapter.out.persistence.repository.VersionJpaRepository;
import com.locauto.backend.domain.change.domain.AssetItemChange;
import com.locauto.backend.domain.change.domain.Change;
import com.locauto.backend.domain.change.domain.Version;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectJpaRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssetsRepositoryAdapter implements AssetsRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final AssetItemJpaRepository assetItemJpaRepository;
	private final TranslationJpaRepository translationJpaRepository;
	private final VersionJpaRepository versionJpaRepository;
	private final ChangeJpaRepository changeJpaRepository;

	@Override
	public Optional<Assets> getCurrentAssets(Long projectId) {
		List<AssetItemJpaEntity> items = assetItemJpaRepository.findEnabledByProjectId(projectId);
		if (items.isEmpty()) {
			return Optional.empty();
		}
		List<Long> itemIds = items.stream()
			.map(AssetItemJpaEntity::getId)
			.toList();
		List<TranslationJpaEntity> translations = translationJpaRepository.findByEnabledAssetItemIds(itemIds);

		return Optional.of(AssetsJpaMapper.toDomain(items, translations));
	}

	@Override
	public void saveAssetsWithChange(PushAggregate pushAggregate) {
		long projectId = pushAggregate.getVersion().getProjectId();
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(projectId)
			.orElseThrow(ProjectNotFoundException::new);
		VersionJpaEntity toSaveVersion = saveVersion(pushAggregate.getVersion(), projectJpa);
		projectJpa.setVersionNumber(toSaveVersion.getVersionNumber());
		projectJpaRepository.save(projectJpa);

		Change change = pushAggregate.getChange();

		List<AssetItemJpaEntity> itemsToSave = new ArrayList<>();
		List<TranslationJpaEntity> translationsToSave = new ArrayList<>();
		List<ChangeJpaEntity> changesToSave = new ArrayList<>();

		prepareItemToAdd(change, projectJpa, toSaveVersion, itemsToSave, translationsToSave, changesToSave);

		prepareItemToModify(change, projectJpa, toSaveVersion
			, itemsToSave, translationsToSave, changesToSave);

		prepareItemToDelete(change, toSaveVersion, itemsToSave, changesToSave);

		assetItemJpaRepository.saveAll(itemsToSave);
		translationJpaRepository.saveAll(translationsToSave);
		changeJpaRepository.saveAll(changesToSave);
	}

	@Override
	public Map<String, String> getResourcesByProjectAndLanguage(Project project, Language language) {
		// 이 안에서, translate 되지 않은 asset 에서는 그냥 원본 텍스트를 줌.
		List<AssetItemJpaEntity> items = assetItemJpaRepository.findEnabledByProjectId(project.getProjectId());
		List<Long> itemIds = items.stream()
			.map(AssetItemJpaEntity::getId).toList();
		List<Language> languages = new ArrayList<>();
		languages.add(project.getOriginalLanguage());
		languages.add(language);
		List<TranslationJpaEntity> translations
			= translationJpaRepository.findByAssetItemIds(itemIds,languages);
		Map<Long,Map<Language, String>> translationsByItemIdAndLanguage = translations.stream()
			.collect(Collectors.groupingBy(
				t -> t.getAssetItem().getId(),
				Collectors.toMap(TranslationJpaEntity::getLanguage, TranslationJpaEntity::getTranslated)
			));
		Map<String,String> resources = new HashMap<>();
		for (AssetItemJpaEntity item : items) {
			Map<Language, String> itemTranslations = translationsByItemIdAndLanguage.get(item.getId());
			String translatedText = itemTranslations.get(language);
			if (translatedText == null) {
				translatedText = itemTranslations.get(project.getOriginalLanguage());
			}
			resources.put(item.getLabel(), translatedText);
		}

		return resources;
	}
	private void prepareItemToAdd(Change change, ProjectJpaEntity projectJpa, VersionJpaEntity toSaveVersion
		, List<AssetItemJpaEntity> itemsToSave
		, List<TranslationJpaEntity> translationsToSave
		, List<ChangeJpaEntity> changesToSave
	) {
		for (Map.Entry<String, AssetItem> entry : change.getAddedItems().entrySet()) {
			AssetItem item = entry.getValue();
			AssetItemJpaEntity itemJpa = AssetItemJpaEntity.builder()
				.project(projectJpa).label(item.getLabel())
				.route(item.getRoute()).tag(item.getTag()).enabled(true)
				.build();
			itemsToSave.add(itemJpa);

			translationsToSave.addAll(toTranslationEntities(item.getTranslations(), itemJpa));
			ChangeJpaEntity toAdd = ChangeJpaEntity.builder()
				.label(item.getLabel()).assetItem(itemJpa).previousAssetItem(null)
				.version(toSaveVersion).changeStatus(ChangeStatus.ADDED)
				.build();
			changesToSave.add(toAdd);
		}
	}

	private void prepareItemToModify(
		Change change, ProjectJpaEntity projectJpa, VersionJpaEntity toSaveVersion
		, List<AssetItemJpaEntity> itemsToSave
		, List<TranslationJpaEntity> translationsToSave
		, List<ChangeJpaEntity> changesToSave
	) {
		for (Map.Entry<String, AssetItemChange> entry : change.getModifiedItems().entrySet()) {

			AssetItem oldAssetItem = entry.getValue().getOldItem();
			// push 의 Transactional 로 캐시 접근이 가능하기 때문에 repository 로 findBy 해도 괜찮음
			AssetItemJpaEntity oldAssetItemJpa = assetItemJpaRepository.findById(oldAssetItem.getId())
				.orElseThrow(AssetItemNotFoundException::new);
			oldAssetItemJpa.setEnabled(false);
			itemsToSave.add(oldAssetItemJpa);

			ChangeJpaEntity modifiedOldJpa = ChangeJpaEntity.builder()
				.label(oldAssetItemJpa.getLabel()).assetItem(oldAssetItemJpa)
				.previousAssetItem(null).version(toSaveVersion)
				.changeStatus(ChangeStatus.MODIFIED_OLD)
				.build();
			changesToSave.add(modifiedOldJpa);

			// 수정돼서 저장될 것들 ADDED 로 바꾸기
			AssetItem newAssetItem = entry.getValue().getNewItem();
			AssetItemJpaEntity newItemJpa = AssetItemJpaEntity.builder()
				.project(projectJpa).label(newAssetItem.getLabel())
				.route(newAssetItem.getRoute()).tag(newAssetItem.getTag()).enabled(true)
				.build();
			itemsToSave.add(newItemJpa);

			translationsToSave.addAll(
				toTranslationEntities(newAssetItem.getTranslations(), newItemJpa));

			ChangeJpaEntity changeJpaEntityAdded = ChangeJpaEntity.builder()
				.label(newItemJpa.getLabel()).assetItem(newItemJpa)
				.previousAssetItem(oldAssetItemJpa).version(toSaveVersion)
				.changeStatus(ChangeStatus.MODIFIED_NEW)
				.build();
			changesToSave.add(changeJpaEntityAdded);
		}
	}

	private void prepareItemToDelete(Change change, VersionJpaEntity toSaveVersion
		, List<AssetItemJpaEntity> itemsToSave
		, List<ChangeJpaEntity> changesToSave
	) {
		for (Map.Entry<String, AssetItem> entry : change.getDeletedItems().entrySet()) {
			AssetItem assetItem = entry.getValue();
			// push 의 Transactional 로 캐시 접근이 가능하기 때문에 repository 로 findBy 해도 괜찮음
			AssetItemJpaEntity assetItemJpa = assetItemJpaRepository.findById(assetItem.getId())
				.orElseThrow(AssetItemNotFoundException::new);
			assetItemJpa.setEnabled(false);
			itemsToSave.add(assetItemJpa);

			ChangeJpaEntity modifiedOldJpa = ChangeJpaEntity.builder()
				.label(assetItemJpa.getLabel()).assetItem(assetItemJpa)
				.previousAssetItem(null).version(toSaveVersion)
				.changeStatus(ChangeStatus.DELETED)
				.build();
			changesToSave.add(modifiedOldJpa);
		}
	}

	private VersionJpaEntity saveVersion(Version version, ProjectJpaEntity projectJpa) {
		VersionJpaEntity toSaveVersion = VersionJpaEntity.builder()
			.project(projectJpa)
			.versionNumber(version.getVersionNumber())
			.previousVersionNumber(version.getPreviousVersionNumber())
			.build();
		versionJpaRepository.save(toSaveVersion);
		return toSaveVersion;
	}

	private List<TranslationJpaEntity> toTranslationEntities(Map<Language, String> translations,
		AssetItemJpaEntity itemJpa) {
		return translations.entrySet().stream()
			.map(e -> TranslationJpaEntity.builder()
				.language(e.getKey()).translated(e.getValue())
				.assetItem(itemJpa)
				.build())
			.collect(Collectors.toList());
	}

}
