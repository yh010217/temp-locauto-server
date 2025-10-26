package com.locauto.backend.domain.asset.adapter.out.persistence.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListCommand;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.AssetItemJpaEntity;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.TranslationJpaEntity;
import com.locauto.backend.domain.asset.application.dto.table.get.TablePagingCondition;
import com.locauto.backend.domain.asset.application.model.AssetItemModel;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.asset.application.model.AssetWithTranslationModel;
import com.locauto.backend.domain.asset.application.model.NotTranslatedItems;
import com.locauto.backend.domain.asset.application.model.RowUpdateModel;
import com.locauto.backend.domain.asset.application.model.TranslateSaveUnit;
import com.locauto.backend.domain.asset.application.port.out.TableRepository;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectJpaRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.temp.localize.entity.function.LocalizedItem;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TableRepositoryAdapter implements TableRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final AssetItemJpaRepository assetItemJpaRepository;
	private final TranslationJpaRepository translationJpaRepository;

	public List<AssetWithTranslationModel> getAssetItemsWithTranslations
		(TableListCommand tableCommand, Project project, List<Language> languages) {
		// TODO : 여기서 controller 단 DTO 끌고 오는 거 비추
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();

		List<AssetItemJpaEntity> assetItems = getAssetItemsByCondition(tableCommand.getCondition(), projectJpa);

		List<Long> assetItemIdList = assetItems.stream().map(AssetItemJpaEntity::getId).toList();

		List<TranslationJpaEntity> translationJpaEntityList
			= translationJpaRepository.findByAssetItemIds(assetItemIdList, languages);

		Map<Long, List<LanguageTranslation>> translationMap = getTranslationsMappedByAssetId(translationJpaEntityList);

		return assetItems.stream()
			.map(asset -> {
				Map<Language, String> translations = getTranslationsMappedByLanguage(translationMap.get(asset.getId()));

				return AssetWithTranslationModel.builder()
					.id(asset.getId()).enabled(asset.isEnabled())
					.label(asset.getLabel()).route(asset.getRoute()).tag(asset.getTag())
					.translations(translations)
					.build();
			}).toList();
	}

	@Override
	public void updateTableRow(AssetItemModel assetItem, RowUpdateModel rowUpdateModel) {
		AssetItemJpaEntity assetItemJpa = assetItemJpaRepository.findById(assetItem.getId()).get();

		Set<Language> languages = rowUpdateModel.getTranslations().keySet();
		List<TranslationJpaEntity> translationJpaEntities
			= translationJpaRepository.findByAssetItemId(assetItem.getId(), languages);
		Map<Language, TranslationJpaEntity> languageTranslationJpaMap
			= translationJpaEntities.stream()
			.collect(Collectors.toMap(
				TranslationJpaEntity::getLanguage, Function.identity()
			));

		List<TranslationJpaEntity> newTranslations = new ArrayList<>();
		for (Language language : languages) {
			TranslationJpaEntity originalTranslation = languageTranslationJpaMap.get(language);
			if (originalTranslation != null) {
				originalTranslation.setEnabled(false);
			}
			TranslationJpaEntity newTranslation = TranslationJpaEntity.builder()
				.assetItem(assetItemJpa).language(language)
				.translated(rowUpdateModel.getTranslations().get(language))
				.build();
			newTranslations.add(newTranslation);
		}
		translationJpaRepository.saveAll(translationJpaEntities); // 기존 번역 비활성화 (더티한것만 진행될 것임)
		translationJpaRepository.saveAll(newTranslations);
	}

	private Map<Language, String> getTranslationsMappedByLanguage(List<LanguageTranslation> translationList) {
		Map<Language, String> translationMap = new HashMap<>();
		if (translationList == null) {
			return translationMap;
		}
		for (LanguageTranslation translation : translationList) {
			translationMap.put(translation.getLanguage(), translation.getTranslated());
		}
		return translationMap;
	}

	private Map<Long, List<LanguageTranslation>> getTranslationsMappedByAssetId
		(List<TranslationJpaEntity> translationJpaEntities) {

		Map<Long, List<LanguageTranslation>> translationMap = new HashMap<>();
		for (TranslationJpaEntity translation : translationJpaEntities) {
			if (!translationMap.containsKey(translation.getAssetItem().getId())) {
				translationMap.put(translation.getAssetItem().getId(), new ArrayList<>());
			}
			translationMap.get(translation.getAssetItem().getId())
				.add(new LanguageTranslation(translation.getLanguage(), translation.getTranslated()));
		}
		return translationMap;
	}

	private List<AssetItemJpaEntity> getAssetItemsByCondition(TablePagingCondition condition,
		ProjectJpaEntity projectJpa) {

		Pageable pageRequest = PageRequest.of(condition.getPage() - 1, condition.getSize(),
			Sort.by(Sort.Direction.fromString(condition.getDirection()), "label"));
		if (condition.getStatus() == AssetItemStatus.ALL) {
			return assetItemJpaRepository.findPageByProjectId(projectJpa.getId(), pageRequest);
		} else {
			boolean enabled = condition.getStatus() == AssetItemStatus.ACTIVE;
			return assetItemJpaRepository
				.findPageByProjectIdAndCondition(projectJpa.getId(), enabled, pageRequest);
		}
	}

	@Override
	public int getTableCount(TablePagingCondition condition, Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		if (condition.getStatus() == AssetItemStatus.ALL) {
			return assetItemJpaRepository.getCountAll(projectJpa);
		} else {
			// 기본은 Active 였음
			boolean enabled = condition.getStatus() == AssetItemStatus.ACTIVE;
			return assetItemJpaRepository.getCountByCondition(projectJpa, enabled);
		}
	}

	@Override
	public void saveTranslatedRequest(List<LocalizedItem> localizedItems, Language language, Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		List<String> labels = localizedItems.stream()
			.map(LocalizedItem::getLabel)
			.toList();
		List<AssetItemJpaEntity> assetItems = assetItemJpaRepository
			.findEnableAllByLabelsAndProject(labels, projectJpa);
		List<Long> assetItemIds = assetItems.stream()
			.map(AssetItemJpaEntity::getId)
			.toList();

		Map<String, AssetItemJpaEntity> labelAssetItemMap = assetItems.stream()
			.collect(Collectors.toMap(AssetItemJpaEntity::getLabel, Function.identity()));
		Map<String, LocalizedItem> labelLocalizedItemMap = localizedItems.stream()
			.collect(Collectors.toMap(LocalizedItem::getLabel, Function.identity()));
		List<TranslationJpaEntity> translationJpaEntities
			= translationJpaRepository.findByAssetItemIdsAndLanguage(assetItemIds, language);
		List<TranslationJpaEntity> newTranslations = new ArrayList<>();
		for(TranslationJpaEntity existingTranslation : translationJpaEntities) {
			existingTranslation.setEnabled(false);
			AssetItemJpaEntity assetItemJpa = existingTranslation.getAssetItem();
			LocalizedItem localizedItem = labelLocalizedItemMap.get(assetItemJpa.getLabel());
			TranslationJpaEntity newTranslation = TranslationJpaEntity.builder()
				.assetItem(assetItemJpa).language(language)
				.translated(localizedItem.getTranslatedText())
				.build();
			newTranslations.add(newTranslation);
		}
		translationJpaRepository.saveAll(translationJpaEntities);
		translationJpaRepository.saveAll(newTranslations);
	}

	@Override
	public void saveSelectedTranslatedText
		(List<TranslateSaveUnit> translatedTextList, List<Long> rowIds, List<Language> languages, Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		assetItemJpaRepository.findEnableAllByIdsAndProject(rowIds, projectJpa); // 캐싱하려고 그럼
		List<TranslationJpaEntity> translationJpaEntities
			= translationJpaRepository.findByAssetItemIds(rowIds, languages);
		// 좀 드럽긴 한데, 일단 이렇게 해놓고 나중에 리팩토링
		Map<Long,Map<Language, TranslationJpaEntity>> existTranslationsMappedByRowId
			= translationJpaEntities.stream()
			.collect(Collectors.groupingBy(
				t -> t.getAssetItem().getId(),
				Collectors.toMap(
					TranslationJpaEntity::getLanguage,
					Function.identity()
				)
			));
		List<TranslationJpaEntity> newTranslations = new ArrayList<>();
		for (TranslateSaveUnit saveUnit : translatedTextList) {
			Language language = saveUnit.getTargetLanguage();
			AssetItemJpaEntity assetItemJpa = assetItemJpaRepository.findById(saveUnit.getAssetId()).get();// 아마 캐싱됨

			setOldToDisabled(existTranslationsMappedByRowId, saveUnit, language);

			TranslationJpaEntity newTranslation = TranslationJpaEntity.builder()
				.assetItem(assetItemJpa).language(language)
				.translated(saveUnit.getTranslatedText())
				.build();
			newTranslations.add(newTranslation);
		}
		// 기존 번역 비활성화 및 새 엔티티 저장. 아마 트랜잭션으로 처리 되겠지만...?
		translationJpaRepository.saveAll(translationJpaEntities);
		translationJpaRepository.saveAll(newTranslations);
	}


	private void setOldToDisabled(Map<Long, Map<Language, TranslationJpaEntity>> existTranslationsMappedByRowId
		, TranslateSaveUnit saveUnit, Language language) {

		Map<Language, TranslationJpaEntity> languageTranslationJpaMap
			= existTranslationsMappedByRowId.get(saveUnit.getAssetId());
		if (languageTranslationJpaMap != null) {
			TranslationJpaEntity originalTranslation = languageTranslationJpaMap.get(language);
			if (originalTranslation != null) {
				originalTranslation.setEnabled(false);
			}
		}
	}

	public Optional<AssetItemModel> findAssetItemById(Long rowId, Project project) {
		return assetItemJpaRepository.findEnableItemByIdAndProjectId(rowId, project.getProjectId())
			.map(assetItem -> AssetItemModel.builder()
				.id(assetItem.getId())
				.projectId(project.getProjectId())
				.label(assetItem.getLabel())
				.route(assetItem.getRoute())
				.tag(assetItem.getTag())
				.build());
	}

	public List<AssetItemModel> findAssetItemsByIdsAndProject(List<Long> rowIds, Project project) {
		List<AssetItemJpaEntity> assetItems
			= assetItemJpaRepository.findEnableAllByIdsAndProjectId(rowIds, project.getProjectId());
		return assetItems.stream()
			.map(assetItem -> AssetItemModel.builder()
				.id(assetItem.getId())
				.projectId(project.getProjectId())
				.label(assetItem.getLabel()).route(assetItem.getRoute()).tag(assetItem.getTag())
				.build())
			.collect(Collectors.toList());
	}

	@Override
	public List<AssetItemModel> findAllAssetItemsByProject(Project project) {
		List<AssetItemJpaEntity> assetItems = assetItemJpaRepository.findEnabledByProjectId(project.getProjectId());
		return assetItems.stream()
			.map(assetItem -> AssetItemModel.builder()
				.id(assetItem.getId())
				.projectId(project.getProjectId())
				.label(assetItem.getLabel()).route(assetItem.getRoute()).tag(assetItem.getTag())
				.build())
			.collect(Collectors.toList());
	}

	public List<AssetItemToTranslateModel> findOriginalAssetItemsByIds(List<AssetItemModel> assetItems,
		Project project) {
		List<Long> rowIds = assetItems.stream()
			.map(AssetItemModel::getId)
			.toList();

		List<TranslationJpaEntity> originalTexts
			= translationJpaRepository.findByAssetItemIdsAndLanguage(rowIds, project.getOriginalLanguage());

		Map<Long, TranslationJpaEntity> originalTextsMappedByAssetId = originalTexts.stream()
			.collect(Collectors.toMap(text -> text.getAssetItem().getId(), text -> text));

		return assetItems.stream()
			.map(assetItem -> AssetItemToTranslateModel.builder()
				.id(assetItem.getId())
				.label(assetItem.getLabel()).rules(project.getRules()).tag(assetItem.getTag())
				.originalText(originalTextsMappedByAssetId.get(assetItem.getId()).getTranslated())
				.build())
			.toList();
	}

	/**
	 * 번역이 안된 asset item 을 찾는 메소드
	 * */
	@Override
	public NotTranslatedItems findNotTranslatedAssetItems
	(List<AssetItemModel> assetItems, List<Language> languages, Project project) {
		// TODO : 이거 리팩토링 필요함. 너무 더러워

		NotTranslatedItems notTranslatedItems = new NotTranslatedItems();
		List<Long> rowIds = assetItems.stream()
			.map(AssetItemModel::getId)
			.toList();
		// 원본 텍스트 가져오기
		List<TranslationJpaEntity> originalTexts
			= translationJpaRepository.findByAssetItemIdsAndLanguage(rowIds, project.getOriginalLanguage());
		Map<Long, TranslationJpaEntity> originalTextsMap
			= originalTexts.stream().collect(Collectors.toMap(text -> text.getAssetItem().getId(), text -> text));

		List<TranslationJpaEntity> translationJpaEntities
			= translationJpaRepository.findByAssetItemIds(rowIds, languages);
		Map<Long, Set<Language>> translationMap = translationJpaEntities.stream()
			.collect(Collectors.groupingBy(
				t -> t.getAssetItem().getId(),
				Collectors.mapping(TranslationJpaEntity::getLanguage, Collectors.toSet())
			));
		for(AssetItemModel assetItem : assetItems) {
			// 번역이 안된 언어를 찾기 위해서
			Set<Language> translatedLanguages = translationMap.get(assetItem.getId());
			// languages - translatedLanguages
			Set<Language> notTranslatedLanguages = languages.stream()
				.filter(language -> translatedLanguages == null || !translatedLanguages.contains(language))
				.collect(Collectors.toSet());
			if (!notTranslatedLanguages.isEmpty()) {
				AssetItemToTranslateModel assetItemWithOriginalText = AssetItemToTranslateModel.builder()
					.id(assetItem.getId())
					.label(assetItem.getLabel()).rules(project.getRules()).tag(assetItem.getTag())
					.originalText(originalTextsMap.get(assetItem.getId()).getTranslated()) // 원본 텍스트는 빈 문자열로 설정
					.build();
				for(Language language : notTranslatedLanguages) {
					notTranslatedItems.addItem(language, assetItemWithOriginalText);
				}
			}
		}
		return notTranslatedItems;
	}
	private static class LanguageTranslation {
		@Getter
		private final Language language;
		@Getter
		private final String translated;

		public LanguageTranslation(Language language, String translated) {
			this.language = language;
			this.translated = translated;
		}
	}

}
