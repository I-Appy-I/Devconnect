package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Project single-object and list endpoints.
 * Flattens techStack to sorted skill names and represents owner and members
 * via bounded summary DTOs instead of JPA entities.
 */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private List<String> techStack;
    private DeveloperSummaryDTO owner;
    private int memberCount;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
