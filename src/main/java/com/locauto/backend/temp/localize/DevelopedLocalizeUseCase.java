package com.locauto.backend.temp.localize;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.enums.LocalizeRange;
import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.TranslateModelMaker;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.ProjectInfoToLocalize;
import com.locauto.backend.domain.asset.application.model.AssetItemModel;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.asset.application.model.NotTranslatedItems;
import com.locauto.backend.domain.asset.application.port.out.TableRepository;
import com.locauto.backend.domain.project.adapter.in.web.glossary.repository.GlossaryRepository;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.application.AccountKeyParser;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;
import com.locauto.backend.external.translate.dto.TranslateRequestData;
import com.locauto.backend.temp.localize.entity.runner.LocalizeRequestedEvent;
import com.locauto.backend.temp.localize.entity.LambdaFlushRequest;
import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;
import com.locauto.backend.temp.localize.persistence.PendingRepository;
import com.locauto.backend.temp.localize.runner.PollingScheduler;
import com.locauto.backend.temp.localize.service.MessageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class DevelopedLocalizeUseCase {

	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;

	private final ProjectLanguageRepository projectLanguageRepository;
	private final TableRepository tableRepository;
	private final GlossaryRepository glossaryRepository;
	private final PendingRepository pendingRepository;
	private final MessageService messageService;
	private final TranslateModelMaker translateModelMaker;
	private final ApplicationEventPublisher events;
	private final PollingScheduler pollingScheduler;

	@Transactional
	public boolean localize(LocalizeRange range, Long projectId, String accountKey) {
		if (!checkLocalizable(projectId, accountKey)) {
			return false;
		}

		Project project = projectRepository.getProjectByIdNoSecure(projectId)
			.orElseThrow(ProjectNotFoundException::new);

		// 청크 만들고 워커 넘기기
		List<Language> languages = projectLanguageRepository.getProjectLanguagesByProject(project);
		ProjectInfoToLocalize projectInfoToLocalize = getProjectInfoToLocalize(project, languages);
		List<TranslateRequestWithId> requestList = makeRequestList(project, projectInfoToLocalize, languages, range);
		pendingRepository.setPendingRequests(project, requestList.stream()
			.map(TranslateRequestWithId::getJobId)
			.collect(Collectors.toList()));

		events.publishEvent(new LocalizeRequestedEvent(requestList,projectId));
		return true;
	}

	private boolean checkLocalizable(Long projectId, String accountKey) {
		String accountKeyValue = AccountKeyParser.parseAccountKey(accountKey);
		UserModel userModel = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		projectRepository.getProjectByIdAndUser(projectId, userModel)
			.orElseThrow(ProjectNotFoundException::new); // 프로젝트 존재 여부 확인, 예외 발생용 (로깅으로만..)
		boolean existPendingRequests = pendingRepository.isExistingPendingRequests(projectId);
		if (existPendingRequests) {
			log.info("Localization request denied due to existing pending requests. projectId={}", projectId);
			return false;
		}
		return true;
	}

	private ProjectInfoToLocalize getProjectInfoToLocalize(Project project, List<Language> languages) {
		GlossaryMultiLanguageModel glossaries = glossaryRepository.getLanguageGlossaries(project, languages);
		return ProjectInfoToLocalize.builder()
			.description(project.getDescription()).rules(project.getRules())
			.languages(languages).glossaries(glossaries)
			.build();
	}

	private List<TranslateRequestWithId> makeRequestList
		(Project project, ProjectInfoToLocalize projectInfoToLocalize, List<Language> languages,
			LocalizeRange range) {

		List<AssetItemModel> assetItems = tableRepository.findAllAssetItemsByProject(project);
		List<TranslateRequestData> requestListWithoutId = new ArrayList<>();
		if (range == LocalizeRange.ALL) {
			// asset item 에서 base language 로 source text 만 가져오기
			List<AssetItemToTranslateModel> toTranslateModels = tableRepository.findOriginalAssetItemsByIds(assetItems,
				project);
			// 번역 요청 데이터 만들기
			requestListWithoutId = translateModelMaker.createAllLanguageInputDataList(toTranslateModels,
				projectInfoToLocalize,
				project.getOriginalLanguage());
		} else if (range == LocalizeRange.BLANK_ONLY) {
			NotTranslatedItems notTranslatedAssetItems
				= tableRepository.findNotTranslatedAssetItems(assetItems, languages, project);
			requestListWithoutId = translateModelMaker
				.createNotTranslatedInputDataList(notTranslatedAssetItems, projectInfoToLocalize);
		}
		return requestListWithoutId.stream()
			.map(req -> TranslateRequestWithId.fromData(req))
			.collect(Collectors.toList());
	}

	@Transactional
	public void flushPendingTranslations(Long projectId, LambdaFlushRequest request) {
		Project project = projectRepository.getProjectByIdNoSecure(projectId)
			.orElseThrow(ProjectNotFoundException::new);

		if(!pendingRepository.validatePendingRequest(request.getJobId(), project)){
			log.warn("No matching pending translation request found for jobId={} in projectId={}",
				request.getJobId(), projectId);
			return;
		}

		tableRepository
			.saveTranslatedRequest(request.getLocalizedItems(), Language.from(request.getTargetLanguage()), project);

		// job id 통해 Pending 완료 처리
		pendingRepository.completeTranslateRequest(request.getJobId(), request.isSuccess());

		pollingScheduler.decrementInFlight();

		// project 수정일 갱신
		projectRepository.updateModifiedAtNow(project);

		messageService.deleteMessage(request.getQueueReceiptHandle(),projectId, request.getJobId());

	}

	@Transactional
	public void handleTranslationError(Long projectId, Integer attemptCount,LambdaFlushRequest request) {
		Project project = projectRepository.getProjectByIdNoSecure(projectId)
			.orElseThrow(ProjectNotFoundException::new);

		if(!pendingRepository.validatePendingRequest(request.getJobId(), project)){
			log.warn("No matching pending translation request found for jobId={} in projectId={}",
				request.getJobId(), projectId);
			return;
		}

		if(attemptCount >= 3){
			// 최대 재시도 초과: 실패로 처리
			pendingRepository.failTranslateRequest(request.getJobId());
			pollingScheduler.decrementInFlight();
			log.info("Translation request failed after maximum retries. Marked as failed. jobId={}, projectId={}",
				request.getJobId(), projectId);
			return;
		}

		messageService.retryTranslationError(request.getQueueReceiptHandle(),projectId, request.getJobId());
	}
}
