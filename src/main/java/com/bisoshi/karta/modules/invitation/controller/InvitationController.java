package com.bisoshi.karta.modules.invitation.controller;

import java.util.List;
import java.util.UUID;


import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.invitation.dto.CreateInvitationRequest;
import com.bisoshi.karta.modules.invitation.dto.InvitationResponse;
import com.bisoshi.karta.modules.invitation.service.InvitationService;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.ws.rs.*;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.Authenticated;
import org.jboss.resteasy.reactive.RestPath;

@RequiredArgsConstructor
@Tag(name = "Invitation Management", description = "Endpoints for invitation management")
@Path("/api/v1")
@Authenticated
public class InvitationController {

    private final SecurityIdentity authentication;

    private final InvitationService invitationService;

    @GET
    @Path("/invitations")
    @Operation(summary = "Get my invitations", description = "Get invitations for current user")
    public ResponseDto<List<InvitationResponse>> getMyInvitations() {
        List<InvitationResponse> invitations = invitationService.getMyInvitations(authentication);
        return ResponseDto.success("My invitations retrieved successfully", invitations);
    }

    @GET
    @Path("/projects/{projectId}/invitations")
    @Operation(summary = "Get all invitations for a project", description = "Get all invitations for a project")
    public ResponseDto<List<InvitationResponse>> getProjectInvitations(
            @RestPath UUID projectId) {
        List<InvitationResponse> invitations = invitationService.getProjectInvitations(projectId, authentication);
        return ResponseDto.success("Invitations retrieved successfully", invitations);
    }

    @POST
    @Path("/projects/{projectId}/invitations")
    @Operation(summary = "Create invitation to a project", description = "Create invitation to a project")
    public ResponseDto<InvitationResponse> createInvitation(@RestPath UUID projectId,
            @Valid CreateInvitationRequest request) {
        InvitationResponse invitation = invitationService.createInvitation(projectId, request, authentication);
        return ResponseDto.success(AppConstants.INVITATION_CREATED_SUCCESSFULLY, invitation);
    }

    @POST
    @Path("/projects/{projectId}/invitations/{id}/accept")
    @Operation(summary = "Accept invitation", description = "Accept invitation")
    public ResponseDto<InvitationResponse> acceptInvitation(@RestPath UUID projectId,
            @RestPath UUID id) {
        InvitationResponse invitation = invitationService.acceptInvitation(id, authentication);
        return ResponseDto.success(AppConstants.INVITATION_ACCEPTED_SUCCESSFULLY, invitation);
    }

    @POST
    @Path("/projects/{projectId}/invitations/{id}/reject")
    @Operation(summary = "Reject invitation", description = "Reject invitation")
    public ResponseDto<Void> rejectInvitation(@RestPath UUID projectId,
            @RestPath UUID id) {
        invitationService.rejectInvitation(id, authentication);
        return ResponseDto.success("Invitation rejected successfully");
    }
}
