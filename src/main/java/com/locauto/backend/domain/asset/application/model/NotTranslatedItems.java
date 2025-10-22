package com.locauto.backend.domain.asset.application.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.locauto.backend.common.enums.Language;

import lombok.Getter;

@Getter
public class NotTranslatedItems {
	private Map<Language, List<AssetItemToTranslateModel>> notTranslatedItems = new HashMap<>();

	public void addItem(Language language, AssetItemToTranslateModel item) {
		if (!notTranslatedItems.containsKey(language)) {
			notTranslatedItems.put(language, new ArrayList<>());
		}
		notTranslatedItems.get(language).add(item);
	}

	public Set<Language> getLanguages() {
		return notTranslatedItems.keySet();
	}

	public List<AssetItemToTranslateModel> getItemsByLanguage(Language language) {
		return notTranslatedItems.get(language);
	}

	public List<AssetItemToTranslateModel> getAllItems() {
		Set<AssetItemToTranslateModel> allItemSet = new HashSet<>();
		for (List<AssetItemToTranslateModel> items : notTranslatedItems.values()) {
			allItemSet.addAll(items);
		}
		return new ArrayList<>(allItemSet);
	}
}
