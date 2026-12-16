package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update (PATCH) request DTO for Project.
 * <p>
 * Presence-tracking semantics:
 * - Omitted fields (setter not invoked by Jackson) remain unchanged.
 * - Explicit null on nullable field (githubUrl) clears it to null;
 *   explicit null on techStackIds clears the project's tech stack list.
 * - Explicit null on non-nullable required fields (projectTitle, description, ownerId)
 *   is rejected as 400 Bad Request.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<Long> techStackIds;

    @JsonIgnore
    private boolean projectTitleProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean ownerIdProvided;
    @JsonIgnore
    private boolean techStackIdsProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
        this.techStackIdsProvided = true;
    }

    @JsonIgnore
    public boolean hasProjectTitle() {
        return projectTitleProvided;
    }

    @JsonIgnore
    public boolean hasDescription() {
        return descriptionProvided;
    }

    @JsonIgnore
    public boolean hasGithubUrl() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean hasOwnerId() {
        return ownerIdProvided;
    }

    @JsonIgnore
    public boolean hasTechStackIds() {
        return techStackIdsProvided;
    }
}
