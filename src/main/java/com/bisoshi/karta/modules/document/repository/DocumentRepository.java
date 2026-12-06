package com.bisoshi.karta.modules.document.repository;

import com.bisoshi.karta.modules.document.model.Document;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class DocumentRepository implements PanacheRepositoryBase<Document, UUID> {

    public List<Document> findByProjectId(UUID projectId) {
        return list("projectId", projectId);
    }

    public List<Document> findByUploadedBy(UUID uploadedBy) {
        return list("uploadedBy", uploadedBy);
    }

    public Optional<Document> findByIdAndProjectId(UUID id, UUID projectId) {
        return find("id = ?1 and projectId = ?2", id, projectId).firstResultOptional();
    }
}
