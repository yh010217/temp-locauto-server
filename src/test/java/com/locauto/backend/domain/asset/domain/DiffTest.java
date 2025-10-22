package com.locauto.backend.domain.asset.domain;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class DiffTest {

	private ObjectMapper objectMapper;

	// @BeforeAll
	void setUp() {
		objectMapper = new ObjectMapper();
	}
	private Map<String, Object> loadJson(String path) throws IOException {
		return objectMapper.readValue(new File(path), Map.class);
	}

	// @Test
	void testCompareMaps() throws IOException {
		// 1. JSON 파일을 읽어서 Map으로 변환
		Map<String, Object> oldMap = loadJson("src/test/resources/static/old/test1.json");
		Map<String, Object> newMap = loadJson("src/test/resources/static/new/test1.json");

		// 2. 비교 실행
		// ContentDiff diff = new ContentDiff(oldMap);
		// diff.trackContentDiff(newMap);
/*
		// 3. 예상 결과 검증
		Map<String, Object> modified = (Map<String, Object>) diffResult.get(DiffStatus.MODIFIED);
		assertEquals(26, modified.get("age")); // 나이 변경 확인
		assertEquals("San Francisco", ((Map<String, Object>) modified.get("info")).get("city")); // city 변경 확인

		Map<String, Object> added = (Map<String, Object>) diffResult.get(DiffStatus.ADDED);
		assertTrue(added.isEmpty()); // 추가된 값 없음

		Map<String, Object> deleted = (Map<String, Object>) diffResult.get(DiffStatus.DELETED);
		assertTrue(deleted.isEmpty()); // 삭제된 값 없음
*/
	}

}