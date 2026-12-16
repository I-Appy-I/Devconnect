package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds baseline Skill catalog rows on startup when the skills table is empty
 * so Developer and Project skillId relationships can be exercised out of the box.
 */
@Component
public class SkillDataInitializer implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public SkillDataInitializer(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() == 0) {
            skillRepository.saveAll(List.of(
                    new Skill("Java", "Backend"),
                    new Skill("Spring Boot", "Backend"),
                    new Skill("PostgreSQL", "Database"),
                    new Skill("React", "Frontend"),
                    new Skill("TypeScript", "Frontend"),
                    new Skill("Docker", "DevOps"),
                    new Skill("Python", "Backend"),
                    new Skill("Kubernetes", "DevOps")
            ));
        }
    }
}
