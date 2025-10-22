package com.locauto.backend.domain.asset.application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.ProjectInfoToLocalize;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.asset.application.model.NotTranslatedItems;
import com.locauto.backend.domain.asset.application.model.TranslateResultModel;
import com.locauto.backend.domain.asset.application.model.TranslateSaveUnit;
import com.locauto.backend.domain.asset.application.model.TranslateFailUnit;
import com.locauto.backend.external.translate.dto.SourceItem;
import com.locauto.backend.external.translate.dto.TranslateRequestData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranslateModelMaker {

	private final int MAX_BATCH_SIZE = 50;
	private final ObjectMapper objectMapper;

	/**
	 * 선택된 행들을 번역 요청 데이터로 변환합니다.
	 * @param toTranslateModels 번역할 모델 리스트
	 * @param selectedRows 클라이언트에서 선택한 행들
	 * @param projectInfo 프로젝트 정보
	 * @return 번역 요청 데이터 리스트
	 */
	public List<TranslateRequestData> createInputDataList(
		List<AssetItemToTranslateModel> toTranslateModels,
		Map<Language, List<Long>> selectedRows, ProjectInfoToLocalize projectInfo) {

		Map<Language, List<AssetItemToTranslateModel>> toTranslateLanguageMap
			= arrangeToTranslateModelsByLanguages(selectedRows, toTranslateModels, projectInfo.getLanguages());
		return createBatchInputDataList(toTranslateLanguageMap, projectInfo);
	}

	public List<TranslateRequestData> createAllLanguageInputDataList(List<AssetItemToTranslateModel> toTranslateModels
		, ProjectInfoToLocalize projectInfo, Language originalLanguage) {
		Map<Language, List<AssetItemToTranslateModel>> toTranslateLanguageMap = new HashMap<>();
		for (Language language : projectInfo.getLanguages()) {
			if (language.equals(originalLanguage)) {
				continue;
			}
			toTranslateLanguageMap.put(language, toTranslateModels);
		}
		return createBatchInputDataList(toTranslateLanguageMap, projectInfo);
	}

	public List<TranslateRequestData> createNotTranslatedInputDataList
		(NotTranslatedItems notTranslatedAssetItems, ProjectInfoToLocalize projectInfoToLocalize) {
		Map<Language, List<AssetItemToTranslateModel>> toTranslateLanguageMap = new HashMap<>();
		for (Language language : notTranslatedAssetItems.getLanguages()) {
			toTranslateLanguageMap.put(language, notTranslatedAssetItems.getItemsByLanguage(language));
		}
		return createBatchInputDataList(toTranslateLanguageMap, projectInfoToLocalize);
	}

	private List<TranslateRequestData> createBatchInputDataList(
		Map<Language, List<AssetItemToTranslateModel>> toTranslateLanguageMap
		, ProjectInfoToLocalize projectInfo) {
		List<TranslateRequestData> inputDataList = new ArrayList<>();
		for (Language targetLanguage : projectInfo.getLanguages()) {
			List<AssetItemToTranslateModel> oneLanguageItems = toTranslateLanguageMap.get(targetLanguage);
			if (oneLanguageItems == null || oneLanguageItems.isEmpty()) {
				log.debug("No items to translate for language: {}", targetLanguage);
				continue; // 해당 언어에 번역할 항목이 없으면 건너뜀
			}
			// 배치 처리
			for (int i = 0; i < oneLanguageItems.size(); i += MAX_BATCH_SIZE) {
				int endIndex = Math.min(i + MAX_BATCH_SIZE, oneLanguageItems.size());
				List<AssetItemToTranslateModel> batch = oneLanguageItems.subList(i, endIndex);
				inputDataList.add(createInputData(batch, projectInfo, targetLanguage));
			}
		}
		return inputDataList;
	}

	private TranslateRequestData createInputData(
		List<AssetItemToTranslateModel> itemsToTranslate, ProjectInfoToLocalize projectInfo, Language targetLanguage) {

		List<SourceItem> sourceItems = itemsToTranslate.stream()
			.map(assetItemInfo -> SourceItem.builder()
				.label(assetItemInfo.getLabel())
				.tag(assetItemInfo.getTag())
				.sourceText(assetItemInfo.getOriginalText())
				.build())
			.toList();

		TranslateRequestData requestData = TranslateRequestData.builder()
			.brandDescription(projectInfo.getDescription())
			.targetLanguage(targetLanguage.getCode())
			.tone("neutral")
			.sourceItems(sourceItems)
			.build();

		if (projectInfo.isGlossaryAvailable(targetLanguage)) {
			requestData = requestData.toInputDataWithGlossary(projectInfo.getGlossaryText(targetLanguage));
		}
		return requestData;
	}

	private Map<Language, List<AssetItemToTranslateModel>> arrangeToTranslateModelsByLanguages(
		Map<Language, List<Long>> commandSelectedRows
		, List<AssetItemToTranslateModel> toTranslateModels
		, List<Language> targetLanguages) {
		// TODO : 이거도 좀 더럽긴 하네
		Map<Long, AssetItemToTranslateModel> toTranslateModelMap = toTranslateModels.stream()
			.collect(Collectors.toMap(AssetItemToTranslateModel::getId, item -> item));
		Map<Language, List<AssetItemToTranslateModel>> toTranslateClientSelectedMap = new HashMap<>();
		for (Language language : targetLanguages) {
			List<AssetItemToTranslateModel> selectedRows = new ArrayList<>();
			for (Long rowId : commandSelectedRows.get(language)) {
				AssetItemToTranslateModel toTranslateModel = toTranslateModelMap.get(rowId);
				if (toTranslateModel != null) {
					selectedRows.add(toTranslateModel);
				}
			}
			if (!selectedRows.isEmpty()) {
				toTranslateClientSelectedMap.put(language, selectedRows);
			}
		}
		return toTranslateClientSelectedMap;
	}

	/** String -> result 형태 변환 */
	public TranslateResultModel convertToTranslatedTextMap(
		List<String> translatedJsonList, List<AssetItemToTranslateModel> toTranslateModels) {

		TranslateResultModel translateResultModel = new TranslateResultModel();

		Map<String, Long> itemIdMappedByLabel = toTranslateModels.stream()
			.collect(Collectors.toMap(AssetItemToTranslateModel::getLabel, AssetItemToTranslateModel::getId));

		boolean isInternalError = false;
		try {
			for (String responseString : translatedJsonList) {
				log.debug("response string = {}", responseString);
				JsonNode response = objectMapper.readTree(responseString);
				Integer statusCode = response.get("statusCode").asInt();
				if (statusCode == 500) {
					isInternalError = true;
					continue;
				}

				JsonNode body = objectMapper.readTree(response.get("body").asText());
				JsonNode resultTree = body.get("result");
				Language targetLanguage = Language.from(resultTree.get("targetLanguage").asText());

				if (statusCode == 400) {
					translateResultModel.setStatusCode(400);
					JsonNode remainingItems = resultTree.get("remainingItems");
					addFailUnitsFromResultJson(remainingItems, translateResultModel, targetLanguage); // 번역 실패 처리
				}
				// 성공한 번역 처리
				JsonNode localizedItems = resultTree.get("localizedItems");
				addSuccessUnitsFromResultJson(localizedItems, translateResultModel, itemIdMappedByLabel,
					targetLanguage);
			}
		} catch (JsonProcessingException e) {
			log.error("Failed to parse translated string", e);
			throw new RuntimeException("Failed to parse translated string", e);
		}
		// TODO : 예외처리가 좀 이상한듯
		if (isInternalError) {
			translateResultModel.setStatusCode(500);
			// TODO : 내부 실패 처리
			throw new RuntimeException("Internal error occurred during translation");
		}
		return translateResultModel;
	}

	private void addSuccessUnitsFromResultJson(JsonNode localizedItems, TranslateResultModel translateResultModel
		, Map<String, Long> itemIdMappedByLabel, Language targetLanguage) {

		for (JsonNode item : localizedItems) {
			String label = item.get("label").asText();
			Long assetId = itemIdMappedByLabel.get(label);
			String translatedText = item.get("translatedText").asText();
			TranslateSaveUnit saveUnit = TranslateSaveUnit.builder()
				.assetId(assetId).label(label)
				.targetLanguage(targetLanguage).translatedText(translatedText)
				.build();
			translateResultModel.addSuccess(saveUnit);
		}
	}

	private void addFailUnitsFromResultJson
		(JsonNode remainingItems, TranslateResultModel translateResultModel, Language targetLanguage) {

		for (JsonNode item : remainingItems) {
			String label = item.get("label").asText();
			String sourceText = item.get("sourceText").asText();
			TranslateFailUnit failUnit = TranslateFailUnit.builder()
				.label(label).sourceText(sourceText).targetLanguage(targetLanguage)
				.build();
			translateResultModel.addFail(failUnit);
		}
	}
}
