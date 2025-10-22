package com.locauto.backend.common.validator.laguage;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.*;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ FIELD, METHOD, PARAMETER, ANNOTATION_TYPE })
@Retention(RUNTIME)
@Constraint(validatedBy = LanguageValidator.class)
@Documented
public @interface ValidLanguage {

	String message() default "Invalid Language Code";

	Class<?>[] groups() default {}; // ✅ 필수
	Class<? extends Payload>[] payload() default {}; // ✅ 필수
}
