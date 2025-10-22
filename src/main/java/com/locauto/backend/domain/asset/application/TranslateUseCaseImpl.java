package com.locauto.backend.domain.asset.application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.enums.LocalizeRange;
import com.locauto.backend.common.exception.AssetItemNotFoundException;
import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.dto.localize.CliLocalizeResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.ProjectInfoToLocalize;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeCommand;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeResult;
import com.locauto.backend.domain.asset.application.model.AssetItemModel;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.asset.application.model.NotTranslatedItems;
import com.locauto.backend.domain.asset.application.model.TranslateFailUnit;
import com.locauto.backend.domain.asset.application.model.TranslateLabelModel;
import com.locauto.backend.domain.asset.application.model.TranslateModel;
import com.locauto.backend.domain.asset.application.model.TranslateResultModel;
import com.locauto.backend.domain.asset.application.model.TranslateSaveUnit;
import com.locauto.backend.domain.asset.application.port.in.TranslateUseCase;
import com.locauto.backend.domain.asset.application.port.out.TableRepository;
import com.locauto.backend.domain.project.adapter.in.web.glossary.repository.GlossaryRepository;
import com.locauto.backend.domain.project.application.ProjectLanguagesChecker;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.application.AccountKeyParser;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;
import com.locauto.backend.external.translate.dto.TranslateRequestData;
import com.locauto.backend.external.translate.port.TranslateClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TranslateUseCaseImpl implements TranslateUseCase {
	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;
	private final ProjectLanguageRepository projectLanguageRepository;
	private final TableRepository tableRepository;
	private final GlossaryRepository glossaryRepository;
	private final ProjectLanguagesChecker projectLanguagesChecker;
	private final TranslateModelMaker translateModelMaker;
	private final TranslateClient translateClient;

	@Override
	@Transactional
	public SelectedLocalizeResult localizeSelectedTable
		(SelectedLocalizeCommand command, Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		List<Language> projectLanguages = projectLanguageRepository.getProjectLanguagesByProject(project);
		List<Language> toProcessLanguages
			= projectLanguagesChecker.getToProcessLanguages(command.getLanguages(), projectLanguages);
		List<AssetItemToTranslateModel> toTranslateModels = getToTranslateModels(command.getRowIds(), project);
		ProjectInfoToLocalize projectInfoToLocalize = getProjectInfoToLocalize(project, toProcessLanguages);
		List<TranslateRequestData> requestList = translateModelMaker
			.createInputDataList(toTranslateModels, command.getSelectedRows(), projectInfoToLocalize);
		TranslateResultModel translateResult
			= translateAndSave(requestList, toTranslateModels, toProcessLanguages, project);
		projectRepository.updateModifiedAtNow(project);
		return convertToSelectedLocalizeResult(translateResult);
	}

	@Override
	@Transactional
	public CliLocalizeResult localizeCli(LocalizeRange range, Long projectId, String accountKey) {
		String accountKeyValue = AccountKeyParser.parseAccountKey(accountKey);
		UserModel userModel = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		Project project = projectRepository.getProjectByIdAndUser(projectId, userModel)
			.orElseThrow(ProjectNotFoundException::new);
		// enable 인 asset item 만 가져오기
		List<AssetItemModel> assetItems = tableRepository.findAllAssetItemsByProject(project);
		List<Language> languages = projectLanguageRepository.getProjectLanguagesByProject(project);
		ProjectInfoToLocalize projectInfoToLocalize = getProjectInfoToLocalize(project, languages);

		List<TranslateRequestData> requestList = new ArrayList<>();
		List<AssetItemToTranslateModel> toTranslateModels = new ArrayList<>(); // 이걸 해야하는진 모르겠지만 기존거 수정 귀찮
		if(range == LocalizeRange.ALL) {
			// asset item 에서 base language 로 source text 만 가져오기
			toTranslateModels = tableRepository.findOriginalAssetItemsByIds(assetItems, project);
			// 번역 요청 데이터 만들기
			requestList = translateModelMaker.createAllLanguageInputDataList(toTranslateModels, projectInfoToLocalize,
				project.getOriginalLanguage());
		}else if(range == LocalizeRange.BLANK_ONLY) {
			NotTranslatedItems notTranslatedAssetItems
				= tableRepository.findNotTranslatedAssetItems(assetItems, languages, project);
			toTranslateModels = notTranslatedAssetItems.getAllItems();
			requestList = translateModelMaker
				.createNotTranslatedInputDataList(notTranslatedAssetItems, projectInfoToLocalize);
		}

		TranslateResultModel translateResult = translateAndSave(requestList, toTranslateModels, languages, project);
		projectRepository.updateModifiedAtNow(project);
		return convertToCliLocalizeResult(translateResult);
	}

	private TranslateResultModel translateAndSave
		(List<TranslateRequestData> requestList,List<AssetItemToTranslateModel> toTranslateModels
			,List<Language> languages, Project project) {
		List<String> translatedList = translateClient.translate(requestList);
		TranslateResultModel translateResult = translateModelMaker
			.convertToTranslatedTextMap(translatedList, toTranslateModels);
		tableRepository.saveSelectedTranslatedText(translateResult.getSuccess()
			, translateResult.getSuccessIds().stream().toList(), languages, project);
		return translateResult;
	}

	private ProjectInfoToLocalize getProjectInfoToLocalize(Project project, List<Language> languages) {
		GlossaryMultiLanguageModel glossaries = glossaryRepository.getLanguageGlossaries(project, languages);
		return ProjectInfoToLocalize.builder()
			.description(project.getDescription()).rules(project.getRules())
			.languages(languages).glossaries(glossaries)
			.build();
	}
	
	// TODO : 이거는 나중에 리팩토링 필요. 그냥 기존거 재활용 하다보니까 그냥 무지성 변수 고치기만 함
	private CliLocalizeResult convertToCliLocalizeResult(TranslateResultModel translateResult) {
		Integer statusCode = translateResult.getStatusCode();
		List<TranslateSaveUnit> success = translateResult.getSuccess();
		List<TranslateFailUnit> fail = translateResult.getFail();

		Map<String, Map<Language, String>> translatedRowsMap = new HashMap<>();
		for (TranslateSaveUnit successUnit : success) {
			String label = successUnit.getLabel();
			if (!translatedRowsMap.containsKey(label)) {
				translatedRowsMap.put(label, new HashMap<>());
			}
			Map<Language, String> translations = translatedRowsMap.get(label);
			translations.put(successUnit.getTargetLanguage(), successUnit.getTranslatedText());
		}
		List<TranslateLabelModel> translatedRows = new ArrayList<>();
		for (Map.Entry<String, Map<Language, String>> entry : translatedRowsMap.entrySet()) {
			String label = entry.getKey();
			Map<Language, String> translations = entry.getValue();
			translatedRows.add(new TranslateLabelModel(label, translations));
		}

		CliLocalizeResult localizeResult = new CliLocalizeResult(statusCode, translatedRows);
		for (TranslateFailUnit failUnit : fail) {
			localizeResult.addFailedRow(failUnit.getLabel(), failUnit.getTargetLanguage(),failUnit.getSourceText());
		}
		return localizeResult;
	}

	// TODO : 코드가 개 삐리해.. ㅋㅋ 기존거 안바꾸고 넣으려다보니 너무 더러워짐..
	private SelectedLocalizeResult convertToSelectedLocalizeResult(TranslateResultModel translateResultModel) {
		Integer statusCode = translateResultModel.getStatusCode();
		List<TranslateSaveUnit> success = translateResultModel.getSuccess();

		Map<Long, Map<Language, String>> translatedRowsMap = new HashMap<>();
		for (TranslateSaveUnit successUnit : success) {
			Long assetId = successUnit.getAssetId();
			if (!translatedRowsMap.containsKey(assetId)) {
				translatedRowsMap.put(assetId, new HashMap<>());
			}
			Map<Language, String> translations = translatedRowsMap.get(assetId);
			translations.put(successUnit.getTargetLanguage(), successUnit.getTranslatedText());
		}
		List<TranslateModel> translatedRows = new ArrayList<>();
		for (Map.Entry<Long, Map<Language, String>> entry : translatedRowsMap.entrySet()) {
			Long assetId = entry.getKey();
			Map<Language, String> translations = entry.getValue();
			translatedRows.add(new TranslateModel(assetId, translations));
		}

		SelectedLocalizeResult localizeResult = new SelectedLocalizeResult(statusCode, translatedRows);
		for (TranslateFailUnit failUnit : translateResultModel.getFail()) {
			localizeResult.addFailedRow(failUnit.getLabel(), failUnit.getTargetLanguage(), failUnit.getSourceText());
		}
		return localizeResult;
	}

	private List<AssetItemToTranslateModel> getToTranslateModels(List<Long> rowIds, Project project) {
		// 텍스트 없이 asset item 이 valid 한지 체크
		List<AssetItemModel> assetItems = tableRepository.findAssetItemsByIdsAndProject(rowIds, project);
		if (assetItems.size() != rowIds.size())
			throw new AssetItemNotFoundException(); // TODO : 잘못된 요청
		if (assetItems.isEmpty())
			throw new AssetItemNotFoundException(); //TODO : 밑에 단계 안거치기 위해 예외 발생
		// 텍스트까지 가져오기
		return tableRepository.findOriginalAssetItemsByIds(assetItems, project);
	}
}
