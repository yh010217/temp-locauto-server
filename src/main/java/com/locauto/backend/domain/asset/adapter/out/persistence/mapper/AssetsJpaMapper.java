package com.locauto.backend.domain.asset.adapter.out.persistence.mapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.AssetItemJpaEntity;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.TranslationJpaEntity;
import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Assets;

public class AssetsJpaMapper {
	public static Assets toDomain(List<AssetItemJpaEntity> assetItemJpaList,
		List<TranslationJpaEntity> translationJpaList) {

		Map<Long, List<TranslationJpaEntity>> translationMap = translationJpaList.stream()
			.collect(Collectors.groupingBy(t -> t.getAssetItem().getId()));

		Map<String, AssetItem> assetItemMap = assetItemJpaList.stream()
			.collect(Collectors.toMap(
				AssetItemJpaEntity::getLabel, // label을 key(route)로 사용
				item -> {
					List<TranslationJpaEntity> tList = translationMap.getOrDefault(item.getId(), List.of());

					Map<Language, String> langMap = tList.stream()
						.collect(Collectors.toMap(
							TranslationJpaEntity::getLanguage,
							TranslationJpaEntity::getTranslated
						));

					return new AssetItem(
						item.getId(),
						item.getLabel(),
						item.getRoute(), // route로 따로 지정할 필드 없으면 label 사용
						item.getTag(),
						langMap
					); // true 면 enable 따로 안넣었었음
				}
			));
		return new Assets(assetItemMap);

	}
}
