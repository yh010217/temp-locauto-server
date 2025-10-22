package com.locauto.backend.domain.asset.adapter.in.web.pull;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.asset.adapter.in.web.pull.dto.PullResponse;
import com.locauto.backend.domain.asset.adapter.in.web.pull.mapper.PullResponseMapper;
import com.locauto.backend.domain.asset.application.dto.pull.result.PullResult;
import com.locauto.backend.domain.asset.application.port.in.PullUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PullController {
	private final PullUseCase pullUseCase;

	@Operation(summary = "CLI PULL", description = "CLI PULL API",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	@GetMapping("/api/pull/{projectId}")
	public ResponseEntity<PullResponse> pull(@PathVariable Long projectId
		,@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey) {
		PullResult result = pullUseCase.pull(projectId,accountKey);
		return ResponseEntity.ok(PullResponseMapper.toResponse(result));
	}
}
