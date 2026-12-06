package com.bisoshi.karta.modules.document.controller;

import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.document.dto.DocumentResponse;
import com.bisoshi.karta.modules.document.dto.UpdateDocumentRequest;
import com.bisoshi.karta.modules.document.dto.UploadDocumentRequest;
import com.bisoshi.karta.modules.document.service.DocumentService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;
import java.util.UUID;
import jakarta.ws.rs.*;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.Authenticated;
import org.jboss.resteasy.reactive.RestPath;

@Path("/api/v1/projects/{projectId}/documents")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "Endpoints for document management")
@Authenticated
public class DocumentController {

    private final SecurityIdentity authentication;

    private final DocumentService documentService;

    @GET
    @Operation(summary = "Get all documents for a project", description = "Get all documents for a project")
    public ResponseDto<List<DocumentResponse>> getProjectDocuments(
            @RestPath UUID projectId) {
        List<DocumentResponse> documents = documentService.getProjectDocuments(projectId, authentication);
        return ResponseDto.success("Documents retrieved successfully", documents);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get document by ID", description = "Get document by ID")
    public ResponseDto<DocumentResponse> getDocumentById(@RestPath UUID projectId,
            @RestPath UUID id) {
        DocumentResponse document = documentService.getDocumentById(id, authentication);
        return ResponseDto.success("Document retrieved successfully", document);
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Upload a document to a project", description = "Upload a document to a project")
    public ResponseDto<DocumentResponse> uploadDocument(
            @RestPath UUID projectId,
            @RestForm("file") FileUpload file,
            @RestForm("name") String name,
            @RestForm("priority") String priority,
            @RestForm("description") String description) {

        UploadDocumentRequest request = new UploadDocumentRequest();
        request.setName(name);
        request.setDescription(description);
        if (priority != null) {
            request.setPriority(com.bisoshi.karta.modules.document.model.Priority.valueOf(priority));
        }

        DocumentResponse document = documentService.uploadDocument(projectId, request, file, authentication);
        return ResponseDto.success(AppConstants.DOCUMENT_UPLOADED_SUCCESSFULLY, document);
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update document metadata", description = "Update document metadata")
    public ResponseDto<DocumentResponse> updateDocument(
            @RestPath UUID projectId,
            @RestPath UUID id,
            @Valid UpdateDocumentRequest request) {
        DocumentResponse document = documentService.updateDocument(id, request, authentication);
        return ResponseDto.success(AppConstants.DOCUMENT_UPDATED_SUCCESSFULLY, document);
    }

    @GET
    @Path("/{id}/download")
    @Operation(summary = "Download document", description = "Download document file")
    public Response downloadDocument(@RestPath UUID projectId,
            @RestPath UUID id) {
        byte[] fileContent = documentService.downloadDocument(id, authentication);
        DocumentResponse document = documentService.getDocumentById(id, authentication);
        return Response.ok(fileContent)
                .header("Content-Disposition", "attachment; filename=\"" + document.getName() + "\"")
                .header("Content-Type", document.getMimeType())
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a document", description = "Delete a document")
    public ResponseDto<Void> deleteDocument(@RestPath UUID projectId,
            @RestPath UUID id) {
        documentService.deleteDocument(id, authentication);
        return ResponseDto.success(AppConstants.DOCUMENT_DELETED_SUCCESSFULLY);
    }
}
