package com.locauto.backend.domain.project.adapter.in.web.project;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.project.adapter.in.web.project.create.ProjectCliCreateRequest;
import com.locauto.backend.domain.project.adapter.in.web.project.create.ProjectCliCreateResponse;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateResult;
import com.locauto.backend.domain.project.application.port.in.ProjectUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cli/projects")
@RequiredArgsConstructor
public class ProjectCliController {

	private final ProjectUseCase projectUseCase;

	@Operation(summary = "프로젝트 생성", description = "프로젝트를 생성합니다.",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Successfully created the project")
	})
	@PostMapping()
	public ResponseEntity<ProjectCliCreateResponse> createProject(
		@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey,
		@Valid @RequestBody ProjectCliCreateRequest request) {
		// TODO : request 에 toCommand 메서드 추가 후 간결하게
		ProjectCliCreateCommand createCommand = request.toCommand();
		ProjectCliCreateResult result = projectUseCase.createProjectByCli(createCommand, accountKey);

		// TODO : response 에 fromResult 메서드 추가 후 간결하게
		ProjectCliCreateResponse response = ProjectCliCreateResponse.builder()
			.id(result.getId())
			.baseLanguage(result.getStrBaseLanguage())
			.targetLanguages(result.getStrLanguages())
			.name(result.getName()).createdAt(result.getCreatedAt())
			.build();
		return ResponseEntity.ok(response);
	}
}
