package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.column;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(example = "{\n" +
    "    \"language\": \"jp\",\n" +
    "    \"translated\": {\n" +
    "        \"38\": \"こんにちは\",\n" +
    "        \"39\": \"世上\"\n" +
    "    }\n" +
    "}")

@Getter
@AllArgsConstructor
@Builder
public class ColumnLocalizeResponse {
	private String language;
	private Map<Long,String> translated;
}
