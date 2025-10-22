package com.locauto.backend.domain.project.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.common.exception.UserNotFoundException;
import com.locauto.backend.domain.project.application.dto.project.create.CreatedProject;
import com.locauto.backend.domain.project.application.dto.project.create.NewProject;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateResult;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateResult;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResultMapper;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.project.application.dto.project.get.one.ProjectGetResult;
import com.locauto.backend.domain.project.application.dto.project.update.ProjectUpdateCommand;
import com.locauto.backend.domain.project.application.port.in.ProjectUseCase;
import com.locauto.backend.domain.project.application.port.out.NewProjectRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.application.AccountKeyParser;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;
import com.locauto.backend.domain.user.domain.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectUseCaseImpl implements ProjectUseCase {
	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;
	private final NewProjectRepository newProjectRepository;
	private final ProjectLanguageRepository projectLanguageRepository;

	@Override
	@Transactional(readOnly = true)
	public ProjectListResult getProjectList(String supaUid) {
		List<Project> projectList = projectRepository.loadProjectsListByUserSupaUid(supaUid);
		log.info("Fetched {} projects for user {}", projectList.size(), supaUid);
		return ProjectListResultMapper.toProjectResult(projectList);
	}

	@Override
	@Transactional
	public ProjectCreateResult createProject(ProjectCreateCommand command, String supaUid) {
		User user = userRepository.getUserBySupaUid(supaUid).orElseThrow(() -> new UserNotFoundException(supaUid));
		NewProject newProject = NewProject.builder()
			.name(command.getName()).baseLanguage(command.getBaseLanguage())
			.description(command.getDescription())
			.build();
		CreatedProject createdProject = newProjectRepository.createNewProject(newProject, user);
		return ProjectCreateResult.builder()
			.id(createdProject.getId())
			.name(command.getName()).createdAt(createdProject.getCreatedAt())
			.build();
	}

	@Override
	@Transactional
	public ProjectCliCreateResult createProjectByCli(ProjectCliCreateCommand command, String accountKey) {

		String accountKeyValue = AccountKeyParser.parseAccountKey(accountKey);
		UserModel userModel = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		User user = new User(userModel.getId()); // TODO : 이게 맞나? ㅋㅋㅋㅋ
		NewProject newProject = NewProject.builder()
			.name(command.getName()).baseLanguage(command.getBaseLanguage())
			.description(command.getDescription())
			.build();
		CreatedProject createdProject = newProjectRepository.createNewProject(newProject, user);
		List<Language> targetLanguages = command.getTargetLanguages();
		targetLanguages.remove(command.getBaseLanguage()); // 이미 넣어 놨었어가지고, 에러날듯
		projectLanguageRepository.addLanguages(targetLanguages, createdProject.getId());
		targetLanguages.add(command.getBaseLanguage()); // base language 다시 넣어서 return 해야함
		return ProjectCliCreateResult.builder()
			.baseLanguage(command.getBaseLanguage())
			.languages(command.getTargetLanguages())
			.id(createdProject.getId())
			.name(command.getName()).createdAt(createdProject.getCreatedAt())
			.build();
	}

	@Override
	@Transactional
	public void updateProject(ProjectUpdateCommand command, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(command.getId(), supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		updateProject(project, command);
		projectRepository.updateProject(project);
	}

	@Override
	@Transactional
	public void softDelete(Long id, String supaUid) {
		// 안가져와도 delete 는 할 수 있겠지만, supaUid 로 project 의 소유권이 있는 user 가 delete 하는지 확인해야함
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(id, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		projectRepository.deleteProject(project);
	}

	@Override
	@Transactional(readOnly = true)
	public ProjectGetResult getProjectById(Long id, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(id, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		List<Language> supportLanguages = projectLanguageRepository
			.getProjectLanguagesByProject(project);
		return ProjectGetResult.builder()
			.id(project.getProjectId())
			.name(project.getName())
			.targetLanguages(supportLanguages)
			.lastUpdatedAt(project.getLastUpdatedAt())
			.credit(project.getCredit())
			.description(project.getDescription())
			.build();
	}

	private void updateProject(Project project, ProjectUpdateCommand command) {
		if (command.getName() != null) {
			project.setName(command.getName());
		}
	}
}
