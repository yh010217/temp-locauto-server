package com.locauto.backend.domain.asset.adapter.in.web.pull.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Schema(example = "{\n" +
	"    \"meta\": {\n" +
	"        \"original_language\": \"en\"\n" +
	"    },\n" +
	"    \"Signup_div_1HXwC\": {\n" +
	"        \"label\": \"Signup_div_1HXwC\",\n" +
	"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
	"        \"tag\": \"input[@placeholder]\",\n" +
	"        \"en\": \"name\"\n" +
	"    },\n" +
	"    \"Signup_div_SdK9K\": {\n" +
	"        \"label\": \"Signup_div_SdK9K\",\n" +
	"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
	"        \"tag\": \"input[@placeholder]\",\n" +
	"        \"en\": \"email@email.com\"\n" +
	"    },\n" +
	"    \"Signup_div_4LJ4z\": {\n" +
	"        \"label\": \"Signup_div_4LJ4z\",\n" +
	"        \"route\": \"C:/ScienceMatch/src/routes/Signup.tsx:120\",\n" +
	"        \"tag\": \"div\",\n" +
	"        \"en\": \"전화번호\"\n" +
	"    },\n" +
	"    \"Signup_div_FMVvu\": {\n" +
	"        \"label\": \"Signup_div_FMVvu\",\n" +
	"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
	"        \"tag\": \"div\",\n" +
	"        \"en\": \"한글, 영문 2~10자리\"\n" +
	"    },\n" +
	"    \"Signup_div_av93s\": {\n" +
	"        \"label\": \"Signup_div_av93s\",\n" +
	"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
	"        \"tag\": \"div\",\n" +
	"        \"en\": \"Match\"\n" +
	"    }\n" +
	"}")
public class PullResponse{
	@Getter
	private MetaDataResponse meta;

	@JsonAnyGetter
	private Map<String, AssetItemResponse> assetItems;

	public PullResponse(MetaDataResponse meta, Map<String, AssetItemResponse> assetItems) {
		this.meta = meta;
		this.assetItems = assetItems;
	}
}
