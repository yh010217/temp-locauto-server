package com.locauto.backend.domain.user.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.project.adapter.in.web.project.get.list.ProjectListResponse;
import com.locauto.backend.domain.project.adapter.in.web.project.get.list.ProjectListResponseMapper;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountGenerateResponse;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountKeyGenerateRequest;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountKeyListResponse;
import com.locauto.backend.domain.user.application.dto.model.AccountKeyGenerateResult;
import com.locauto.backend.domain.user.application.port.in.AccountKeyUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/account-keys")
@RequiredArgsConstructor
public class AccountKeyController {
	private final AccountKeyUseCase accountKeyUseCase;

	@PostMapping()
	@Operation(summary = "account key 생성",
		description = "account key를 생성합니다.",
		security = @SecurityRequirement(name = "JWT"))
	public ResponseEntity<AccountGenerateResponse> generateAccountKey(
		@AuthenticationPrincipal String sub,@RequestBody AccountKeyGenerateRequest request) {
		AccountKeyGenerateResult result = accountKeyUseCase.generateAccountKey(request.getKeyName(),sub);
		return ResponseEntity.ok(AccountGenerateResponse.from(result));
	}

	@GetMapping()
	@Operation(summary = "account key 조회",
		description = "account key를 조회합니다.",
		security = @SecurityRequirement(name = "JWT"))
	public ResponseEntity<AccountKeyListResponse> getAccountKeys(
		@AuthenticationPrincipal String sub) {
		AccountKeyListResponse result = accountKeyUseCase.getAccountKeys(sub);
		return ResponseEntity.ok(result);
	}

	@DeleteMapping("/{accountKeyId}")
	@Operation(summary = "account key 삭제",
		description = "account key를 삭제합니다.",
		security = @SecurityRequirement(name = "JWT"))
	public ResponseEntity<Void> deleteAccountKey(
		@AuthenticationPrincipal String sub,
		@PathVariable(name = "accountKeyId") String accountKeyId) {
		accountKeyUseCase.deleteAccountKey(accountKeyId,sub);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "계정 프로젝트 목록", description = "계정 키에 대한 프로젝트 목록을 가져옵니다.",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	@GetMapping("/projects")
	public ResponseEntity<ProjectListResponse> getProjectList(
		@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey) {
		ProjectListResult projectListResult = accountKeyUseCase.getProjectListByAccountKey(accountKey);
		return ResponseEntity.ok(ProjectListResponseMapper.toResponse(projectListResult));
	}
}
