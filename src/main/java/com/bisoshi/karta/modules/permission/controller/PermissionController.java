package com.bisoshi.karta.modules.permission.controller;

import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.permission.dto.GrantAccessRequest;
import com.bisoshi.karta.modules.permission.dto.ProjectAccessResponse;
import com.bisoshi.karta.modules.permission.dto.UpdateAccessRequest;
import com.bisoshi.karta.modules.permission.dto.UserPermissionsResponse;
import com.bisoshi.karta.modules.permission.service.PermissionService;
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

@Path("/api/v1/projects/{projectId}/access")
@RequiredArgsConstructor
@Tag(name = "Permission Management", description = "Endpoints for project access management")
@Authenticated
public class PermissionController {

    private final SecurityIdentity authentication;
    
    private final PermissionService permissionService;
    
    @GET
    @Operation(summary = "Get all accesses for a project", description = "Get all accesses for a project")
    public ResponseDto<List<ProjectAccessResponse>> getProjectAccesses(@RestPath UUID projectId) {
        List<ProjectAccessResponse> accesses = permissionService.getProjectAccesses(projectId, authentication);
        return ResponseDto.success("Accesses retrieved successfully", accesses);
    }
    
    @GET
    @Path("/users/{userId}")
    @Operation(summary = "Get user access for a project", description = "Get user access for a project")
    public ResponseDto<ProjectAccessResponse> getUserAccess(@RestPath UUID projectId, @RestPath UUID userId) {
        ProjectAccessResponse access = permissionService.getUserAccess(projectId, userId, authentication);
        return ResponseDto.success("Access retrieved successfully", access);
    }
    
    @GET
    @Path("/me")
    @Operation(summary = "Get current user permissions for a project", description = "Get current user permissions for a project")
    public ResponseDto<UserPermissionsResponse> getMyPermissions(@RestPath UUID projectId) {
        UserPermissionsResponse permissions = permissionService.getUserPermissions(projectId, authentication);
        return ResponseDto.success("My permissions retrieved successfully", permissions);
    }
    
    @POST
    @Operation(summary = "Grant access to a project", description = "Grant access to a project")
    public ResponseDto<ProjectAccessResponse> grantAccess(@RestPath UUID projectId, @Valid GrantAccessRequest request) {
        ProjectAccessResponse access = permissionService.grantAccess(projectId, request, authentication);
        return ResponseDto.success(AppConstants.ACCESS_GRANTED_SUCCESSFULLY, access);
    }
    
    @PUT
    @Path("/users/{userId}")
    @Operation(summary = "Update user access for a project", description = "Update user access for a project")
    public ResponseDto<ProjectAccessResponse> updateAccess(@RestPath UUID projectId, @RestPath UUID userId, UpdateAccessRequest request) {
        ProjectAccessResponse access = permissionService.updateAccess(projectId, userId, request, authentication);
        return ResponseDto.success("Access updated successfully", access);
    }
    
    @DELETE
    @Path("/users/{userId}")
    @Operation(summary = "Revoke user access from a project", description = "Revoke user access from a project")
    public ResponseDto<Void> revokeAccess(@RestPath UUID projectId, @RestPath UUID userId) {
        permissionService.revokeAccess(projectId, userId, authentication);
        return ResponseDto.success(AppConstants.ACCESS_REVOKED_SUCCESSFULLY);
    }
}
