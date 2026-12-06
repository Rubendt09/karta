package com.bisoshi.karta.modules.permission.repository;

import com.bisoshi.karta.modules.permission.model.ProjectAccess;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ProjectAccessRepository implements PanacheRepositoryBase<ProjectAccess, UUID> {

    public List<ProjectAccess> findByProjectId(UUID projectId) {
        return list("projectId", projectId);
    }

    public List<ProjectAccess> findByUserId(UUID userId) {
        return list("userId", userId);
    }

    public Optional<ProjectAccess> findByProjectIdAndUserId(UUID projectId, UUID userId) {
        return find("projectId = ?1 and userId = ?2", projectId, userId).firstResultOptional();
    }

    public void deleteByProjectIdAndUserId(UUID projectId, UUID userId) {
        delete("projectId = ?1 and userId = ?2", projectId, userId);
    }
}
