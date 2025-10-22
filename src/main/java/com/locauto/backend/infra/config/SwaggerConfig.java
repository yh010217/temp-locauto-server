package com.locauto.backend.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;

@SecurityScheme(
	name = "JWT",
	type = SecuritySchemeType.HTTP,
	scheme = "Bearer",
	bearerFormat = "JWT",
	description = "JWT 인증을 위한 Bearer Token을 사용합니다. \n이 입력에는 Bearer 텍스트를 적지 않아도 됩니다"
)

@SecurityScheme(
	name = "AccountKeyAuth",
	type = SecuritySchemeType.APIKEY,
	in = SecuritySchemeIn.HEADER,
	paramName = "Account-Key",
	description = "계정 키를 입력합니다. \n계정 키는 cli_uuid 형태입니다. 기본 cli_ prefix 는 없습니다."
)
@Configuration
public class SwaggerConfig {
	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI();
	}
}
