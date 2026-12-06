package com.bisoshi.karta.modules.project.controller;

import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.project.dto.CreateIncidentRequest;
import com.bisoshi.karta.modules.project.dto.IncidentResponse;
import com.bisoshi.karta.modules.project.service.IncidentService;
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

@Path("/api/v1/projects/{projectId}/incidents")
@RequiredArgsConstructor
@Tag(name = "Incident Management", description = "Endpoints for project document incidents")
@Authenticated
public class IncidentController {

    private final SecurityIdentity authentication;

    private final IncidentService incidentService;

    @GET
    @Operation(summary = "Get all incidents for a project", description = "Get all incidents for a project")
    public ResponseDto<List<IncidentResponse>> getProjectIncidents(
            @RestPath UUID projectId) {
        List<IncidentResponse> incidents = incidentService.getProjectIncidents(projectId, authentication);
        return ResponseDto.success("Incidents retrieved successfully", incidents);
    }

    @POST
    @Operation(summary = "Register a new incident", description = "Register a new incident for a project document")
    public ResponseDto<IncidentResponse> createIncident(
            @RestPath UUID projectId,
            @Valid CreateIncidentRequest request) {
        request.setProjectId(projectId);
        IncidentResponse incident = incidentService.createIncident(projectId, request, authentication);
        return ResponseDto.success("Incident registered successfully", incident);
    }
}
