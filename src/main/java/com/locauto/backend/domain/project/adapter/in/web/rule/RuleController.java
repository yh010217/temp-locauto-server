package com.locauto.backend.domain.project.adapter.in.web.rule;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.project.adapter.in.web.rule.get.RuleGetResponse;
import com.locauto.backend.domain.project.adapter.in.web.rule.put.RuleUpdateRequest;
import com.locauto.backend.domain.project.adapter.in.web.rule.put.RuleUpdateResponse;
import com.locauto.backend.domain.project.application.port.in.RuleUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class RuleController {
	private final RuleUseCase ruleUseCase;

	@Operation(summary = "프로젝트 번역 규칙 수정", description = "프로젝트 번역 규칙을 수정합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "Successfully updated the project rules")
	})
	@PutMapping("api/projects/{projectId}/rules")
	public ResponseEntity<Void> updateRules(
		@AuthenticationPrincipal String sub,
		@PathVariable Long projectId, @RequestBody @Valid RuleUpdateRequest request) {

		ruleUseCase.updateRule(request.getRules(), projectId, sub);
		// TODO : 예외 ControllerAdvice 에서 AOP 처리 하기
		return ResponseEntity.noContent().build();
	}
	@Operation(summary = "프로젝트 번역 규칙 조회", description = "프로젝트 번역 규칙을 조회합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@GetMapping("api/projects/{projectId}/rules")
	public ResponseEntity<RuleGetResponse> getRules(
		@AuthenticationPrincipal String sub,@PathVariable Long projectId) {
		String rules = ruleUseCase.getRules(projectId,sub);
		// TODO : 예외 ControllerAdvice 에서 AOP 처리 하기
		return ResponseEntity.ok(new RuleGetResponse(rules));
	}

}
