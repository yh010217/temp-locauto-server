package com.locauto.backend.domain.asset.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.AssetItemNotFoundException;
import com.locauto.backend.common.exception.InvalidLanguageException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListResult;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListCommand;
import com.locauto.backend.domain.asset.application.dto.table.update.RowUpdateCommand;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListResultUnit;
import com.locauto.backend.domain.asset.application.model.AssetItemModel;
import com.locauto.backend.domain.asset.application.model.AssetWithTranslationModel;
import com.locauto.backend.domain.asset.application.model.RowUpdateModel;
import com.locauto.backend.domain.asset.application.port.in.TableUseCase;
import com.locauto.backend.domain.asset.application.port.out.TableRepository;
import com.locauto.backend.domain.project.application.ProjectLanguagesChecker;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TableUseCaseImpl implements TableUseCase {
	private final ProjectRepository projectRepository;
	private final TableRepository tableRepository;
	private final ProjectLanguageRepository projectLanguageRepository;
	private final ProjectLanguagesChecker projectLanguagesChecker;

	@Override
	@Transactional(readOnly = true)
	public TableListResult getTables(TableListCommand tableCommand, Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		// TODO : command 를 repo까지 보내는 건 비추
		int count = tableRepository.getTableCount(tableCommand.getCondition(), project);
		List<Language> projectLanguages = projectLanguageRepository.getProjectLanguagesByProject(project);
		List<Language> toProcessLanguages
			= projectLanguagesChecker.getToProcessLanguages(tableCommand.getLanguages(), projectLanguages);
		List<AssetWithTranslationModel> assetItemsWithTranslations
			= tableRepository.getAssetItemsWithTranslations(tableCommand, project, toProcessLanguages);

		return new TableListResult(
			count,
			assetItemsWithTranslations.stream().map(TableListResultUnit::fromTranslationModel).toList()
		);

	}

	@Override
	@Transactional
	public void updateTableRow(RowUpdateCommand updateCommand, Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		AssetItemModel assetItem = tableRepository.findAssetItemById(updateCommand.getRowId(), project)
			.orElseThrow(AssetItemNotFoundException::new);
		tableRepository.updateTableRow(assetItem, RowUpdateModel.fromCommand(updateCommand));
		projectRepository.updateModifiedAtNow(project);
	}

	@Override
	@Transactional
	public void addTableColumn(Long projectId, String supaUid, Language language) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		boolean isLanguageExists = projectLanguageRepository.isLanguageExists(project, language);
		if (isLanguageExists) {
			throw InvalidLanguageException.alreadyExists(language, project.getProjectId());
		} else {
			projectLanguageRepository.addLanguage(project, language);
		}
		projectRepository.updateModifiedAtNow(project);
	}
}
