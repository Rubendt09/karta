package com.bisoshi.karta.modules.project.controller;

import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.project.dto.CreateProjectRequest;
import com.bisoshi.karta.modules.project.dto.ProjectResponse;
import com.bisoshi.karta.modules.project.dto.UpdateProjectRequest;
import com.bisoshi.karta.modules.project.model.ProjectStatus;
import com.bisoshi.karta.modules.project.service.ProjectService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import jakarta.ws.rs.*;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.Authenticated;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;

@Path("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Endpoints for project management")
@Authenticated
public class ProjectController {

    private final SecurityIdentity authentication;
    
    private final ProjectService projectService;
    
    @GET
    @Operation(summary = "Get all projects", description = "Get all projects")
    public ResponseDto<List<ProjectResponse>> getAllProjects() {
        List<ProjectResponse> projects = projectService.getAllProjects(authentication);
        return ResponseDto.success("Projects retrieved successfully", projects);
    }
    
    @GET
    @Path("/{id}")
    @Operation(summary = "Get project by ID", description = "Get project by ID")
    public ResponseDto<ProjectResponse> getProjectById(@RestPath UUID id) {
        ProjectResponse project = projectService.getProjectById(id, authentication);
        return ResponseDto.success("Project retrieved successfully", project);
    }
    
    @POST
    @Operation(summary = "Create new project", description = "Create new project")
    public ResponseDto<ProjectResponse> createProject(@Valid CreateProjectRequest request) {
        ProjectResponse project = projectService.createProject(request, authentication);
        return ResponseDto.success(AppConstants.PROJECT_CREATED_SUCCESSFULLY, project);
    }
    
    @PUT
    @Path("/{id}")
    @Operation(summary = "Update project", description = "Update project")
    public ResponseDto<ProjectResponse> updateProject(@RestPath UUID id, @Valid UpdateProjectRequest request) {
        ProjectResponse project = projectService.updateProject(id, request, authentication);
        return ResponseDto.success(AppConstants.PROJECT_UPDATED_SUCCESSFULLY, project);
    }
    
    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete project", description = "Delete project")
    public ResponseDto<Void> deleteProject(@RestPath UUID id) {
        projectService.deleteProject(id, authentication);
        return ResponseDto.success(AppConstants.PROJECT_DELETED_SUCCESSFULLY);
    }
    
    @PATCH
    @Path("/{id}/status")
    @Operation(summary = "Update project status", description = "Update project status")
    public ResponseDto<ProjectResponse> updateProjectStatus(@RestPath UUID id, @RestQuery ProjectStatus status) {
        ProjectResponse project = projectService.updateProjectStatus(id, status, authentication);
        return ResponseDto.success("Project status updated successfully", project);
    }
}
