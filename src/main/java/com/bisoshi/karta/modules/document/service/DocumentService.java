package com.bisoshi.karta.modules.document.service;

import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.exception.ResourceNotFoundException;
import com.bisoshi.karta.modules.audit.dto.ActivityLogRequest;
import com.bisoshi.karta.modules.audit.service.ActivityLogService;
import com.bisoshi.karta.modules.auth.model.Role;
import com.bisoshi.karta.modules.auth.model.User;
import com.bisoshi.karta.modules.auth.repository.UserRepository;
import com.bisoshi.karta.modules.document.dto.DocumentResponse;
import com.bisoshi.karta.modules.document.dto.UpdateDocumentRequest;
import com.bisoshi.karta.modules.document.dto.UploadDocumentRequest;
import com.bisoshi.karta.modules.document.model.Document;
import com.bisoshi.karta.modules.document.model.Priority;
import com.bisoshi.karta.modules.document.repository.DocumentRepository;
import com.bisoshi.karta.modules.permission.model.ProjectAccess;
import com.bisoshi.karta.modules.permission.repository.ProjectAccessRepository;
import com.bisoshi.karta.modules.project.model.Project;
import com.bisoshi.karta.modules.project.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@Transactional
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final ProjectAccessRepository projectAccessRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    @ConfigProperty(name = "file.upload-dir")
    private String uploadDir;

    public List<DocumentResponse> getProjectDocuments(UUID projectId, SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Project project = projectRepository.findByIdOptional(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(projectId, userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanView()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        return documentRepository.findByProjectId(projectId).stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("null")
    public DocumentResponse getDocumentById(UUID id, SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Document document = documentRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.DOCUMENT_NOT_FOUND));

        Project project = projectRepository.findByIdOptional(document.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(document.getProjectId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanView()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        return mapToDocumentResponse(document);
    }

    public DocumentResponse uploadDocument(UUID projectId, UploadDocumentRequest request, FileUpload file,
            SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Project project = projectRepository.findByIdOptional(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(projectId, userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanEdit()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        try {
            String fileName = UUID.randomUUID() + "_" + file.fileName();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.createDirectories(filePath.getParent());
            Files.copy(file.uploadedFile(), filePath);

            Document document = new Document();
            document.setProjectId(projectId);
            document.setName(request.getName());
            document.setDescription(request.getDescription());
            document.setFilePathStorage(filePath.toString());
            document.setFileSize(file.size());
            document.setMimeType(file.contentType());
            document.setUploadedBy(userId);
            document.setPriority(request.getPriority() != null ? request.getPriority() : Priority.MEDIA);

            documentRepository.persist(document);

            activityLogService.log(ActivityLogRequest.builder()
                    .userId(userId)
                    .userEmail(authentication.getPrincipal().getName())
                    .action("CREATE")
                    .module("DOCUMENT")
                    .entityId(document.getId())
                    .entityName(document.getName())
                    .description("Subió el documento '" + document.getName() + "' al proyecto '" + project.getName() + "'")
                    .build());

            return mapToDocumentResponse(document);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @SuppressWarnings("null")
    public DocumentResponse updateDocument(UUID id, UpdateDocumentRequest request,
            SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Document document = documentRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.DOCUMENT_NOT_FOUND));

        Project project = projectRepository.findByIdOptional(document.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(document.getProjectId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanEdit()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        document.setName(request.getName());
        if (request.getPriority() != null) {
            document.setPriority(request.getPriority());
        }
        if (request.getDescription() != null) {
            document.setDescription(request.getDescription());
        }

        documentRepository.persist(document);

        activityLogService.log(ActivityLogRequest.builder()
                .userId(userId)
                .userEmail(authentication.getPrincipal().getName())
                .action("UPDATE")
                .module("DOCUMENT")
                .entityId(document.getId())
                .entityName(document.getName())
                .description("Editó el documento '" + document.getName() + "' en el proyecto '" + project.getName() + "'")
                .build());

        return mapToDocumentResponse(document);
    }

    @SuppressWarnings("null")
    public void deleteDocument(UUID id, SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Document document = documentRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.DOCUMENT_NOT_FOUND));

        Project project = projectRepository.findByIdOptional(document.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(document.getProjectId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanDelete()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        try {
            Path filePath = Paths.get(document.getFilePathStorage());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file", e);
        }

        activityLogService.log(ActivityLogRequest.builder()
                .userId(userId)
                .userEmail(authentication.getPrincipal().getName())
                .action("DELETE")
                .module("DOCUMENT")
                .entityId(document.getId())
                .entityName(document.getName())
                .description("Eliminó el documento '" + document.getName() + "' del proyecto '" + project.getName() + "'")
                .build());

        documentRepository.delete(document);
    }

    @SuppressWarnings("null")
    public byte[] downloadDocument(UUID id, SecurityIdentity authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        Role role = getRoleFromAuthentication(authentication);

        Document document = documentRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.DOCUMENT_NOT_FOUND));

        Project project = projectRepository.findByIdOptional(document.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND));

        if (role != Role.ADMIN && !project.getOwnerId().equals(userId)) {
            ProjectAccess access = projectAccessRepository.findByProjectIdAndUserId(document.getProjectId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(AppConstants.PROJECT_ACCESS_DENIED));

            if (!access.getCanView()) {
                throw new IllegalArgumentException(AppConstants.INSUFFICIENT_PERMISSIONS);
            }
        }

        try {
            Path filePath = Paths.get(document.getFilePathStorage());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file", e);
        }
    }

    private UUID getUserIdFromAuthentication(SecurityIdentity authentication) {
        String email = authentication.getPrincipal().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.USER_NOT_FOUND));
        return user.getId();
    }

    private Role getRoleFromAuthentication(SecurityIdentity authentication) {
        return authentication.getRoles().stream()
                .findFirst()
                .map(Role::valueOf)
                .orElse(Role.INVITADO);
    }

    private DocumentResponse mapToDocumentResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getProjectId(),
                document.getName(),
                document.getDescription(),
                document.getFileSize(),
                document.getMimeType(),
                document.getUploadedBy(),
                document.getCreatedAt(),
                document.getPriority());
    }
}
