package com.locauto.backend.domain.project.adapter.in.web.glossary;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryCreateRequest;
import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryListResponse;
import com.locauto.backend.domain.project.adapter.in.web.glossary.dto.GlossaryUpdateRequest;
import com.locauto.backend.domain.project.adapter.in.web.glossary.usecase.GlossaryUseCase;
import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/projects/{projectId}/glossaries")
@RequiredArgsConstructor
public class GlossaryController {
	private final GlossaryUseCase glossaryUseCase;

	@Operation(summary = "단어집 조회", description = "프로젝트의 단어집을 조회합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@GetMapping
	public ResponseEntity<GlossaryListResponse> getGlossaries(
		@AuthenticationPrincipal String sub, @PathVariable Long projectId) {
		// TODO : usecase 의 메서드에서 response 를 바로 가져오는 건 이상함 + repository 까지 이러고 있음
		GlossaryListResult results = glossaryUseCase.getGlossaries(projectId, sub);
		return ResponseEntity.ok(GlossaryListResponse.from(results.getGlossaryList()));
	}


	@Operation(summary = "단어집 생성",
		description = "프로젝트의 단어집을 생성합니다. 초기에는 지원 언어에 맞춰 같은 단어로 생성됩니다. 이후에 단어집을 수정할 수 있습니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204")
	})
	@PostMapping
	public ResponseEntity<Void> createGlossary(@AuthenticationPrincipal String sub,
		@PathVariable Long projectId,
		@RequestBody GlossaryCreateRequest request) {
		glossaryUseCase.createGlossary(request.getId() ,request.getTarget(), projectId, sub);

		return ResponseEntity.noContent().build();
	}


	@Operation(summary = "단어집 수정", description = "프로젝트의 단어집을 수정합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204")
	})
	@PutMapping("/{glossaryId}")
	public ResponseEntity<Void> updateGlossary(@AuthenticationPrincipal String sub,
		@PathVariable Long projectId, @PathVariable String glossaryId,
		@RequestBody @Valid GlossaryUpdateRequest request) {
		glossaryUseCase.updateGlossary(request.getGlossary(), projectId, glossaryId, sub);
		return ResponseEntity.noContent().build();
	}


	@Operation(summary = "단어집 삭제", description = "프로젝트의 단어집을 삭제합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204")
	})
	@DeleteMapping("/{glossaryId}")
	public ResponseEntity<Void> deleteGlossary(@AuthenticationPrincipal String sub,
		@PathVariable Long projectId, @PathVariable String glossaryId) {
		glossaryUseCase.deleteGlossary(projectId, glossaryId, sub);
		return ResponseEntity.noContent().build();
	}

}
