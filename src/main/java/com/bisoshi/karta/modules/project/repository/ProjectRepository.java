package com.bisoshi.karta.modules.project.repository;

import com.bisoshi.karta.modules.project.model.Project;
import com.bisoshi.karta.modules.project.model.ProjectStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ProjectRepository implements PanacheRepositoryBase<Project, UUID> {

    public List<Project> findByOwnerId(UUID ownerId) {
        return list("ownerId", ownerId);
    }

    public List<Project> findByStatus(ProjectStatus status) {
        return list("status", status);
    }

    public Optional<Project> findByIdAndOwnerId(UUID id, UUID ownerId) {
        return find("id = ?1 and ownerId = ?2", id, ownerId).firstResultOptional();
    }
}
