package com.locauto.backend.common.enums;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum Language {
	KO("ko", "kr", "korean"),
	EN("en", "english"),
	JP("jp", "ja", "japanese"),

	ZH_CN("zh-CN", "zh_cn", "zh-cn", "zhcn", "chinese", "simplified chinese"),
	ES("es", "spanish"),
	FR("fr", "french"),
	DE("de", "german"),
	PT_BR("pt-BR", "pt_br", "pt-br", "ptbr", "portuguese", "brazilian portuguese", "portuguese (brazil)"),
	VI("vi", "vietnamese"),
	ID("id", "indonesian"),
	IT("it", "italian"),
	RU("ru", "russian"),
	TH("th", "thai");


	private final Set<String> aliases;
	private final String code;
	public String getCode() {
		return code;
	}

	Language(String... aliases) {
		this.code = aliases[0].toLowerCase();
		this.aliases = Arrays.stream(aliases)
			.map(String::toLowerCase)
			.collect(Collectors.toSet());
	}

	public static Language from(String input) {
		String normalized = input.toLowerCase();
		for (Language lang : values()) {
			if (lang.aliases.contains(normalized)) {
				return lang;
			}
		}
		throw new IllegalArgumentException("Unknown language: " + input);
	}

	public static boolean isPresent(String input) {
		String normalized = input.toLowerCase();
		return Arrays.stream(values())
			.anyMatch(lang -> lang.aliases.contains(normalized));
	}
}
