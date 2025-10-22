package com.locauto.backend.domain.project.adapter.in.web.project;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.in.web.project.create.ProjectCreateRequest;
import com.locauto.backend.domain.project.adapter.in.web.project.create.ProjectCreateResponse;
import com.locauto.backend.domain.project.adapter.in.web.project.get.one.ProjectGetResponse;
import com.locauto.backend.domain.project.adapter.in.web.project.get.list.ProjectListResponse;
import com.locauto.backend.domain.project.adapter.in.web.project.get.list.ProjectListResponseMapper;
import com.locauto.backend.domain.project.adapter.in.web.project.update.UpdateProjectNameRequest;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateResult;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.project.application.dto.project.get.one.ProjectGetResult;
import com.locauto.backend.domain.project.application.dto.project.update.ProjectUpdateCommand;
import com.locauto.backend.domain.project.application.port.in.ProjectUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

//TODO : @RequestMapping("/api/projects") 를 붙이는 게 편함
@RestController
@RequiredArgsConstructor
public class ProjectController {
	private final ProjectUseCase projectUseCase;

	@Operation(summary = "프로젝트 리스트 조회", description = "유저의 프로젝트 리스트를 조회합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@GetMapping("/api/projects")
	public ResponseEntity<ProjectListResponse> projectList(@AuthenticationPrincipal String sub) {
		ProjectListResult projectListResult = projectUseCase.getProjectList(sub);
		return ResponseEntity.ok(ProjectListResponseMapper.toResponse(projectListResult));
	}

	@Operation(summary = "프로젝트 생성", description = "프로젝트를 생성합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "201", description = "Successfully created the project")
	})
	@PostMapping("/api/projects")
	public ResponseEntity<ProjectCreateResponse> createProject(@AuthenticationPrincipal String sub,
		@Valid @RequestBody ProjectCreateRequest request) {
		// TODO : request 에 toCommand 메서드 추가 후 간결하게
		ProjectCreateCommand createCommand =
			new ProjectCreateCommand(request.getName()
				, Language.from(request.getBaseLanguage()), request.getDescription());
		ProjectCreateResult result = projectUseCase.createProject(createCommand, sub);

		URI location = URI.create("/api/projects/" + result.getId());
		// TODO : response 에 fromResult 메서드 추가 후 간결하게
		ProjectCreateResponse response = ProjectCreateResponse.builder()
			.id(result.getId())
			.name(result.getName()).createdAt(result.getCreatedAt())
			.build();
		return ResponseEntity.created(location)
			.body(response);
	}


	@Operation(summary = "프로젝트 정보 수정"
		, description = "프로젝트 정보를 수정합니다. 수정할 수 있는 정보는 이름, 설명입니다만.. 현재는 이름만 수정할 수 있습니다. 설명은 추후에 추가할 예정입니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "Successfully updated the project name")
	})
	@PatchMapping("api/projects/{id}")
	public ResponseEntity<Void> updateProjectName(
		@AuthenticationPrincipal String sub
		, @PathVariable Long id
		, @RequestBody UpdateProjectNameRequest request) {
		// TODO : request 에서 name 이외의 필드도 처리해줘야함
		projectUseCase.updateProject(new ProjectUpdateCommand(id, request.getName()), sub);
		return ResponseEntity.noContent().build();
	}


	@Operation(summary = "프로젝트 삭제", description = "프로젝트를 삭제합니다. 현재 SOFT DELETE 만 지원합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "Successfully deleted the project")
	})
	@DeleteMapping("/api/projects/{id}")
	public ResponseEntity<Void> softDeleteProject(
		@AuthenticationPrincipal String sub,
		@PathVariable Long id) {
		projectUseCase.softDelete(id, sub);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "단일 프로젝트 조회", description = "단일 프로젝트를 조회합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@GetMapping("/api/projects/{id}")
	public ResponseEntity<ProjectGetResponse> getProject(
		@AuthenticationPrincipal String sub,
		@PathVariable Long id) {
		ProjectGetResult result = projectUseCase.getProjectById(id, sub);
		// TODO : response 에 fromResult 메서드 추가 후 간결하게
		ProjectGetResponse response = ProjectGetResponse.builder()
			.id(result.getId())
			.name(result.getName())
			.description(result.getDescription())
			.targetLanguages(result.getTargetLanguages().stream().map(Language::getCode).toList())
			.lastUpdatedAt(result.getLastUpdatedAt())
			.credit(result.getCredit())
			.build();
		return ResponseEntity.ok(response);
	}

}

/*
	하드 딜리트가 필요할 때
	@DeleteMapping("/api/projects/{projectKey}/force")
	public ResponseEntity<Void> hardDeleteProject(@PathVariable String projectKey) {
		projectUseCase.hardDelete(projectKey, userKey);
		return ResponseEntity.noContent().build();
	}
 */
