package com.bisoshi.karta.modules.project.repository;

import com.bisoshi.karta.modules.project.model.Incident;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class IncidentRepository implements PanacheRepositoryBase<Incident, UUID> {

    public List<Incident> findByProjectIdOrderByReportedAtDesc(UUID projectId) {
        return list("projectId", Sort.descending("reportedAt"), projectId);
    }
}
