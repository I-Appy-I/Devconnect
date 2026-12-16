package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update (PATCH) request DTO for Developer.
 * <p>
 * Presence-tracking semantics:
 * - Omitted fields (setter not invoked by Jackson) remain unchanged.
 * - Explicit null on nullable fields (githubUrl, linkedInUrl, yearsOfExperience) clears them to null;
 *   explicit null on skillIds clears the developer's skill list.
 * - Explicit null on non-nullable required fields (name, email, phoneNumber, bio) is rejected as 400 Bad Request.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;
    private List<Long> skillIds;

    @JsonIgnore
    private boolean nameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean phoneNumberProvided;
    @JsonIgnore
    private boolean bioProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean linkedInUrlProvided;
    @JsonIgnore
    private boolean yearsOfExperienceProvided;
    @JsonIgnore
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    @JsonIgnore
    public boolean hasName() {
        return nameProvided;
    }

    @JsonIgnore
    public boolean hasEmail() {
        return emailProvided;
    }

    @JsonIgnore
    public boolean hasPhoneNumber() {
        return phoneNumberProvided;
    }

    @JsonIgnore
    public boolean hasBio() {
        return bioProvided;
    }

    @JsonIgnore
    public boolean hasGithubUrl() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean hasLinkedInUrl() {
        return linkedInUrlProvided;
    }

    @JsonIgnore
    public boolean hasYearsOfExperience() {
        return yearsOfExperienceProvided;
    }

    @JsonIgnore
    public boolean hasSkillIds() {
        return skillIdsProvided;
    }
}
