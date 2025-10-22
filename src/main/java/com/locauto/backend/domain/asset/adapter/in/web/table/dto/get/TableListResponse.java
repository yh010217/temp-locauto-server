package com.locauto.backend.domain.asset.adapter.in.web.table.dto.get;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
@Schema(example = "{\n" +
    "    \"count\": 5,\n" +
    "    \"rows\": [\n" +
    "        {\n" +
    "            \"id\": 43,\n" +
    "            \"label\": \"Signup_div_av93s\",\n" +
    "            \"status\": \"Active\",\n" +
    "            \"translations\": {\n" +
    "                \"ko\": \"안녕하세요Signup_div_av93s\",\n" +
    "                \"jp\": \"こんにちはSignup_div_av93s\",\n" +
    "                \"en\": \"hello_hi43\"\n" +
    "            }\n" +
    "        }\n" +
    "    ]\n" +
    "}")

@Getter
@AllArgsConstructor
public class TableListResponse {
	private int count;
	private List<TableListResponseRow> rows;
}
