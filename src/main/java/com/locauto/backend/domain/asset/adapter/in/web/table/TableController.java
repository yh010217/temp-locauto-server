package com.locauto.backend.domain.asset.adapter.in.web.table;

import java.util.List;
import java.util.Map;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.language_add.ColumnAddRequest;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.get.TableListResponse;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.get.TableListResponseRow;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeRequest;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeResponse;
import com.locauto.backend.domain.asset.adapter.in.web.table.mapper.localize.SelectedLocalizeResponseMapper;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeCommand;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeResult;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.get.TablePagingQuery;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListCommand;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.update.TableRowRequest;
import com.locauto.backend.domain.asset.application.dto.table.update.RowUpdateCommand;
import com.locauto.backend.domain.asset.application.port.in.TableUseCase;
import com.locauto.backend.domain.asset.application.port.in.TranslateUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/projects/{projectId}/tables")
@RequiredArgsConstructor
public class TableController {

	private final TableUseCase tableUseCase;
	private final TranslateUseCase translateUseCase;


	@Operation(summary = "번역 테이블 조회", description = "프로젝트의 번역 테이블을 조회합니다. 현재 DESC,ASC는 구현이 안됐습니다..",
		security = @SecurityRequirement(name = "JWT"))
	@GetMapping
	public ResponseEntity<TableListResponse> getTables(
		@AuthenticationPrincipal String sub, @PathVariable Long projectId,
		@ParameterObject @ModelAttribute TablePagingQuery pagingQuery) {

		TableListCommand tableListCommand = TableListCommand.fromQuery(pagingQuery);
		TableListResult tables = tableUseCase.getTables(tableListCommand, projectId, sub);
		List<TableListResponseRow> responseRows = tables.getRows().stream()
			.map(row -> TableListResponseRow.builder()
				.id(row.getId()).label(row.getLabel()).route(row.getRoute())
				.translations(row.getTranslations()).status(row.getStatus())
				.build()).toList();
		return ResponseEntity.ok(new TableListResponse(tables.getCount(), responseRows));
	}

	@Operation(summary = "테이블 ROW 직접 수정", description = "번역 테이블의 ROW 를 직접 수정합니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		 @ApiResponse(responseCode = "204", description = "update table row"),
	})
	@PutMapping("/rows/{rowId}")
	public ResponseEntity<Void> updateTableRow(
		@AuthenticationPrincipal String sub,
		@PathVariable Long projectId, @PathVariable Long rowId,
		@RequestBody TableRowRequest tableRowRequest) {
		//TODO : 왜이리 지저분하게 validate 를 하게 되는 거 같지
		Map<Language, String> normalizedTranslations = tableRowRequest.getNormalizedTranslations();
		RowUpdateCommand updateCommand = RowUpdateCommand.builder().
			rowId(rowId)
			.translations(normalizedTranslations)
			.build();
		tableUseCase.updateTableRow(updateCommand, projectId, sub);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "테이블 COLUMN (LANGUAGE) 추가"
		, description = "번역 테이블의 COLUMN 을 추가합니다.\n"
		+ "현재는 언어 추가만 하고, 내부 데이터를 채우지는 않습니다. 필요하다면 같은 데이터로 내부 데이터를 추가하겠습니다.",
		security = @SecurityRequirement(name = "JWT"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "add language column"),
	})
	@PostMapping("/columns")
	public ResponseEntity<Void> addTableColumn(
		@AuthenticationPrincipal String sub,
		@PathVariable Long projectId,
		@RequestBody ColumnAddRequest request) {
		tableUseCase.addTableColumn(projectId, sub, request.getLanguage());
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "localize", description = "해당하는 언어로 localize 합니다",
		security = @SecurityRequirement(name = "JWT"))
	@PostMapping("/localize")
	public ResponseEntity<SelectedLocalizeResponse> localizeTable(
		@AuthenticationPrincipal String sub,
		@PathVariable Long projectId,
		@RequestBody SelectedLocalizeRequest request) {
		Map<Language, List<Long>> selected = request.getSelected();
		SelectedLocalizeResult
			result = translateUseCase.localizeSelectedTable(new SelectedLocalizeCommand(selected), projectId, sub);
		// TODO : 일부만 안됐을 때 돌려줄 statusCode 를 어떻게 할지 고민
		return ResponseEntity.ok(SelectedLocalizeResponseMapper.fromResult(result));
	}

}
