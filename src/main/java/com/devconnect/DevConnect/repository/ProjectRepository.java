package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    boolean existsByGithubUrlIgnoreCase(String githubUrl);

    boolean existsByGithubUrlIgnoreCaseAndProjectIdNot(String githubUrl, Long projectId);

    List<Project> findByOwner_DeveloperId(Long developerId);

    /**
     * Custom JPQL query for skill-based project search.
     * Uses DISTINCT to prevent duplicate Project rows when joining techStack.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * Custom JPQL query retrieving all projects associated with a developer
     * either as project owner or as an enrolled project member.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
