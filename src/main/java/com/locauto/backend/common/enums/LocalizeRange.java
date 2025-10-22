package com.locauto.backend.common.enums;

public enum LocalizeRange {
	ALL,BLANK_ONLY;

	public static LocalizeRange fromString(String value) {
		try {
			return LocalizeRange.valueOf(value.toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Invalid LocalizeRange value: " + value);
		}
	}
}
