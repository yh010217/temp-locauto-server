package com.locauto.backend.domain.asset.adapter.in.web.push;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.asset.adapter.in.web.push.dto.request.PushRequest;
import com.locauto.backend.domain.asset.adapter.in.web.push.dto.response.PushResponse;
import com.locauto.backend.domain.asset.adapter.in.web.push.mapper.PushRequestMapper;
import com.locauto.backend.domain.asset.adapter.in.web.push.mapper.PushResponseMapper;
import com.locauto.backend.domain.asset.application.dto.push.result.PushResult;
import com.locauto.backend.domain.asset.application.port.in.PushUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PushController {
	private final PushUseCase pushUseCase;

	@Operation(summary = "CLI PUSH", description = "CLI PUSH API",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	@PostMapping("/api/push")
	public ResponseEntity<PushResponse> push(@Valid @RequestBody PushRequest request,
		@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey){
		PushResult result = pushUseCase.push(PushRequestMapper.toPushCommand(request,accountKey));
		// TODO : 예외 ControllerAdvice 에서 AOP 처리 하기
		return ResponseEntity.ok(PushResponseMapper.toPushResponse(result));
	}

}
