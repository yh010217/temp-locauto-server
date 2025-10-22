package com.locauto.backend.common.validator.laguage;

import com.locauto.backend.common.enums.Language;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LanguageValidator implements ConstraintValidator<ValidLanguage,String> {

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null) return false;
		return Language.isPresent(value);
	}
}
