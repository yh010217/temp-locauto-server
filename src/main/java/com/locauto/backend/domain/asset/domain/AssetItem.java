package com.locauto.backend.domain.asset.domain;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.NotYetImplementException;

public class AssetItem {
	private Long id;
	private String label;
	private String route;
	private String tag;
	private Map<Language, String> translations;

	boolean enabled = true;

	public AssetItem(Long id, String label, String route, String tag, Map<Language, String> translations) {
		this.id = id;
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.translations = translations;
	}

	public AssetItem(String label, String route, String tag, Map<Language, String> translations) {
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.translations = translations;
	}

	public String getTranslation(String language) {
		return translations.get(Language.from(language));
	}

	/** language 에 맞는 translation 데이터를 업데이트할 수 있다. 해당 language 가 없었다면 새로 생성한다 */
	public void updateTranslation(String language, String translation) {
		translations.put(Language.from(language), translation);
	}

	public boolean isEnable(){
		return enabled;
	}
	public void disable() {
		this.enabled = false;
	}
	public void enable() {
		this.enabled = true;
	}
	public void updateDiff(AssetItem diffItem) {
		throw new NotYetImplementException();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public String getRoute() {
		return route;
	}

	public String getTag() {
		return tag;
	}

	public Map<Language, String> getTranslations() {
		return Collections.unmodifiableMap(translations);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		AssetItem assetItem = (AssetItem)o;
		return Objects.equals(label, assetItem.label) && Objects.equals(route, assetItem.route)
			&& Objects.equals(tag, assetItem.tag) && Objects.equals(translations,
			assetItem.translations);
	}

	@Override
	public int hashCode() {
		return Objects.hash(label, route, tag, translations);
	}
}
