package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            SkillResolver skillResolver
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> findProjectById(Long id) {
        return projectRepository.findById(id)
                .map(projectMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = developerRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner developer not found with id: " + dto.getOwnerId()
                ));

        String title = dto.getProjectTitle().trim();
        String githubUrl = normalizeNullableUrl(dto.getGithubUrl());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(title, owner.getDeveloperId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with title: " + title
            );
        }
        if (githubUrl != null && projectRepository.existsByGithubUrlIgnoreCase(githubUrl)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with this GitHub URL already exists"
            );
        }

        List<Skill> resolvedTechStack = skillResolver.resolveSkillsByIds(dto.getTechStackIds());
        Project project = projectMapper.toNewEntity(dto, owner, resolvedTechStack);
        project.setProjectTitle(title);
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(githubUrl);
        project.addMembers(List.of(new ProjectMember(owner, project, ProjectMemberRole.OWNER)));

        Project savedProject = projectRepository.saveAndFlush(project);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + id
                ));

        Developer owner = developerRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner developer not found with id: " + dto.getOwnerId()
                ));

        String title = dto.getProjectTitle().trim();
        String githubUrl = normalizeNullableUrl(dto.getGithubUrl());
        ensureNoProjectConflict(id, title, owner.getDeveloperId(), githubUrl);

        List<Skill> resolvedTechStack = skillResolver.resolveSkillsByIds(dto.getTechStackIds());
        projectMapper.applyFullUpdate(existing, dto, owner, resolvedTechStack);
        existing.setProjectTitle(title);
        existing.setDescription(dto.getDescription().trim());
        existing.setGithubUrl(githubUrl);
        syncOwnerMember(existing, owner);

        Project savedProject = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + id
                ));

        Developer targetOwner = existing.getOwner();
        if (dto.hasOwnerId()) {
            if (dto.getOwnerId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId cannot be null");
            }
            targetOwner = developerRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Owner developer not found with id: " + dto.getOwnerId()
                    ));
        }

        String targetTitle = existing.getProjectTitle();
        if (dto.hasProjectTitle()) {
            targetTitle = requireNonBlank(dto.getProjectTitle(), "projectTitle");
        }

        String targetGithubUrl = existing.getGithubUrl();
        if (dto.hasGithubUrl()) {
            targetGithubUrl = normalizeNullableUrl(dto.getGithubUrl());
        }

        ensureNoProjectConflict(id, targetTitle, targetOwner.getDeveloperId(), targetGithubUrl);

        if (dto.hasProjectTitle()) {
            existing.setProjectTitle(targetTitle);
        }
        if (dto.hasDescription()) {
            existing.setDescription(requireNonBlank(dto.getDescription(), "description"));
        }
        if (dto.hasGithubUrl()) {
            existing.setGithubUrl(targetGithubUrl);
        }
        if (dto.hasOwnerId()) {
            existing.setOwner(targetOwner);
            syncOwnerMember(existing, targetOwner);
        }
        if (dto.hasTechStackIds()) {
            List<Skill> resolvedTechStack = skillResolver.resolveSkillsByIds(dto.getTechStackIds());
            projectMapper.replaceTechStack(existing, resolvedTechStack);
        }

        Project savedProject = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    private void ensureNoProjectConflict(Long projectId, String title, Long ownerId, String githubUrl) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(title, ownerId, projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has another project with title: " + title
            );
        }
        if (githubUrl != null && projectRepository.existsByGithubUrlIgnoreCaseAndProjectIdNot(githubUrl, projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another project already uses this GitHub URL"
            );
        }
    }

    private void syncOwnerMember(Project project, Developer newOwner) {
        if (project.getMembers() == null) {
            project.addMembers(List.of(new ProjectMember(newOwner, project, ProjectMemberRole.OWNER)));
            return;
        }
        boolean foundNewOwner = false;
        for (ProjectMember member : project.getMembers()) {
            if (member.getDeveloper().getDeveloperId().equals(newOwner.getDeveloperId())) {
                member.setRole(ProjectMemberRole.OWNER);
                foundNewOwner = true;
            } else if (member.getRole() == ProjectMemberRole.OWNER) {
                member.setRole(ProjectMemberRole.CONTRIBUTOR);
            }
        }
        if (!foundNewOwner) {
            project.addMembers(List.of(new ProjectMember(newOwner, project, ProjectMemberRole.OWNER)));
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    private String normalizeNullableUrl(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findProjectsBySkill(skill.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByDeveloperId(Long id) {
        return projectRepository.findProjectsByDeveloperId(id);
    }

    @Override
    @Transactional
    public Project createProject(Project project) {
        return projectRepository.saveAndFlush(project);
    }

    @Override
    @Transactional
    public Project replaceProject(Long id, Project project) {
        return projectRepository.findById(id).map(existing -> {
            existing.setProjectTitle(project.getProjectTitle());
            existing.setDescription(project.getDescription());
            existing.setGithubUrl(project.getGithubUrl());
            return projectRepository.saveAndFlush(existing);
        }).orElse(null);
    }

    @Override
    @Transactional
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        return projectRepository.findById(id).map(existing -> {
            if (updatedValues.containsKey("projectTitle") && updatedValues.get("projectTitle") instanceof String title) {
                existing.setProjectTitle(title);
            }
            if (updatedValues.containsKey("description") && updatedValues.get("description") instanceof String desc) {
                existing.setDescription(desc);
            }
            if (updatedValues.containsKey("githubUrl")) {
                Object url = updatedValues.get("githubUrl");
                existing.setGithubUrl(url instanceof String s ? s : null);
            }
            return projectRepository.saveAndFlush(existing);
        }).orElse(null);
    }
}
