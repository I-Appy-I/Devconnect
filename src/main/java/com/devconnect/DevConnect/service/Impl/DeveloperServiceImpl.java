package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            SkillResolver skillResolver
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> findAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> findDeveloperById(Long developerId) {
        return developerRepository.findById(developerId)
                .map(developerMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> findDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        String email = dto.getEmail().trim();
        String phone = dto.getPhoneNumber().trim();

        if (developerRepository.existsByEmailIgnoreCaseOrPhoneNumber(email, phone)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with the same email or phone number already exists"
            );
        }

        List<Skill> resolvedSkills = skillResolver.resolveSkillsByIds(dto.getSkillIds());
        Developer newDeveloper = developerMapper.toNewEntity(dto, resolvedSkills);
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phone);

        Developer savedDeveloper = developerRepository.saveAndFlush(newDeveloper);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId
                ));

        String email = dto.getEmail().trim();
        String phone = dto.getPhoneNumber().trim();
        ensureNoDeveloperConflict(developerId, email, phone);

        List<Skill> resolvedSkills = skillResolver.resolveSkillsByIds(dto.getSkillIds());
        developerMapper.applyFullUpdate(existing, dto, resolvedSkills);
        existing.setEmail(email);
        existing.setPhoneNumber(phone);

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId
                ));

        if (dto.hasName()) {
            existing.setName(requireNonBlank(dto.getName(), "name"));
        }
        if (dto.hasEmail()) {
            String email = requireNonBlank(dto.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer");
            }
            existing.setEmail(email);
        }
        if (dto.hasPhoneNumber()) {
            String phone = requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use by another developer");
            }
            existing.setPhoneNumber(phone);
        }
        if (dto.hasBio()) {
            existing.setBio(requireNonBlank(dto.getBio(), "bio"));
        }
        if (dto.hasGithubUrl()) {
            existing.setGitHubURL(dto.getGithubUrl());
        }
        if (dto.hasLinkedInUrl()) {
            existing.setLinkedInURL(dto.getLinkedInUrl());
        }
        if (dto.hasYearsOfExperience()) {
            Double yoe = dto.getYearsOfExperience();
            if (yoe != null && (yoe < 0 || yoe > 60)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Years of experience must be between 0 and 60");
            }
            existing.setYearsOfExperience(yoe);
        }
        if (dto.hasSkillIds()) {
            List<Skill> resolvedSkills = skillResolver.resolveSkillsByIds(dto.getSkillIds());
            developerMapper.replaceSkills(existing, resolvedSkills);
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    private void ensureNoDeveloperConflict(Long developerId, String email, String phone) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses this email or phone number"
            );
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Developer> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Developer> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim());
    }
}
