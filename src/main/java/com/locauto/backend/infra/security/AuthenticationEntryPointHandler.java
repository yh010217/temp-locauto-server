package com.locauto.backend.infra.security;

import java.io.IOException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthenticationEntryPointHandler implements AuthenticationEntryPoint {

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException authException) throws IOException, ServletException {

		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType("application/json");
		
		String errorMessage;

		// TODO : 현재는 약식, 나중에 ROLE 기능 추가시 Provider, Filter 도 조정하면서 다시 구현
		if (authException instanceof BadCredentialsException ||
			authException instanceof InsufficientAuthenticationException) {
			errorMessage = "Invalid Token";
		} else {
			errorMessage = "Authentication failed.";
		}
		
		response.getWriter().write("{\"message\": \"" + errorMessage + "\"}");
	}
}
