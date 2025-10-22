package com.locauto.backend.domain.user.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.user.adapter.in.web.dto.AccountGenerateResponse;
import com.locauto.backend.domain.user.application.port.in.UserUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
	private final UserUseCase userUseCase;

	@PostMapping
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "successfully created the user"),
	})
	@Operation(summary = "user 생성",
		description = "user 를 생성합니다.",
		security = @SecurityRequirement(name = "JWT"))
	public ResponseEntity<AccountGenerateResponse> createUser(
		@AuthenticationPrincipal String sub) {
		userUseCase.createUser(sub);
		return ResponseEntity.noContent().build();
	}
}
