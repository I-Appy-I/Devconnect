package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles mapping between Developer JPA entities and Developer DTOs.
 */
@Component
public class DeveloperMapper {

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());

        if (developer.getSkills() != null) {
            response.setSkills(
                    developer.getSkills().stream()
                            .map(Skill::getName)
                            .sorted()
                            .toList()
            );
        } else {
            response.setSkills(List.of());
        }

        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperSummaryDTO toSummaryDTO(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail()
        );
    }

    public Developer toNewEntity(CreateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        replaceSkills(developer, resolvedSkills);
        return developer;
    }

    public void applyFullUpdate(Developer existing, UpdateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setBio(dto.getBio());
        existing.setGitHubURL(dto.getGithubUrl());
        existing.setLinkedInURL(dto.getLinkedInUrl());
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        replaceSkills(existing, resolvedSkills);
    }

    public void replaceSkills(Developer developer, List<Skill> resolvedSkills) {
        List<Skill> safeSkills = resolvedSkills == null ? List.of() : resolvedSkills;
        if (developer.getSkills() == null) {
            developer.addSkills(new ArrayList<>(safeSkills));
        } else {
            developer.getSkills().clear();
            developer.getSkills().addAll(safeSkills);
        }
    }
}
