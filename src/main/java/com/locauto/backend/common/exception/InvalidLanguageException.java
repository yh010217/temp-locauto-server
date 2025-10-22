package com.locauto.backend.common.exception;

import com.locauto.backend.common.enums.Language;

public class InvalidLanguageException extends RuntimeException {
	public InvalidLanguageException(String message) {
		super(message);
	}
	public static InvalidLanguageException invalidCode(String invalidLanguageCode) {
		return new InvalidLanguageException("Invalid language code: " + invalidLanguageCode);
	}
	public static InvalidLanguageException notInProject(Language language, Long projectId) {
		return new InvalidLanguageException("Language " + language.getCode() + " is not in project " + projectId);
	}
	public static InvalidLanguageException notInProject(Language language) {
		return new InvalidLanguageException("Language " + language.getCode() + " is not in project");
	}
	public static InvalidLanguageException alreadyExists(Language language, Long projectId) {
		return new InvalidLanguageException("Language " + language.getCode() + " is already in project " + projectId);
	}
}
