package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    List<DeveloperResponseDTO> findAllDevelopers();

    Optional<DeveloperResponseDTO> findDeveloperById(Long developerId);

    List<DeveloperResponseDTO> findDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);
}
