package com.locauto.backend.domain.asset.adapter.in.web.push.dto.request;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(example = "{\n" +
		"    \"projectId\": 3,\n" +
		"    \"meta\": {\n" +
		"        \"original_language\": \"en\"\n" +
		"    },\n" +
		"    \"Signup_div_av93s\": {\n" +
		"        \"en\": \"Match\",\n" +
		"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
		"        \"tag\": \"div\"\n" +
		"    },\n" +
		"    \"Signup_div_1HXwC\": {\n" +
		"        \"en\": \"name\",\n" +
		"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
		"        \"tag\": \"input[@placeholder]\"\n" +
		"    },\n" +
		"    \"Signup_div_FMVvu\": {\n" +
		"        \"en\": \"한글, 영문 2~10자리\",\n" +
		"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
		"        \"tag\": \"div\"\n" +
		"    },\n" +
		"    \"Signup_div_SdK9K\": {\n" +
		"        \"en\": \"email@email.com\",\n" +
		"        \"route\": \"C:/ScienceMatch/src/routes/Signup.jsx:120\",\n" +
		"        \"tag\": \"input[@placeholder]\"\n" +
		"    },\n" +
		"    \"Signup_div_4LJ4z\": {\n" +
		"        \"en\": \"전화번호\",\n" +
		"        \"route\": \"C:/ScienceMatch/src/routes/Signup.tsx:120\",\n" +
		"        \"tag\": \"div\"\n" +
		"    }\n" +
		"}")
/** push request 에 대한 dto */
@NoArgsConstructor
public class PushRequest {
	

	@Getter
	@Setter
	@NotNull
	private Long projectId;
	@Getter
	@Setter
	private MetaDataRequest meta;
	@Getter
	@Valid
	private Map<String, @Valid AssetItemRequest> assetItems = new HashMap<>(); // label1 : { }, label2: { } 같은 동적 키 감당할 수있는 객체 담은 필드

	@JsonAnySetter
	public void put(String key, AssetItemRequest value) {
		if (!"meta".equals(key) && !"projectId".equals(key)) { // meta 는 이미 들어가 있었겠지
			assetItems.put(key, value);
		}
	}

}
