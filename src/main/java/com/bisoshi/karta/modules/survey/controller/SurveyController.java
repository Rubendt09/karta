package com.bisoshi.karta.modules.survey.controller;

import java.util.List;
import java.util.UUID;


import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.survey.dto.AdminSurveyAssignmentResponse;
import com.bisoshi.karta.modules.survey.dto.AssignSurveyRequest;
import com.bisoshi.karta.modules.survey.dto.CreateSurveyRequest;
import com.bisoshi.karta.modules.survey.dto.SurveyAssignmentResponse;
import com.bisoshi.karta.modules.survey.dto.SurveyResponse;
import com.bisoshi.karta.modules.survey.dto.SubmitSurveyRequest;
import com.bisoshi.karta.modules.survey.dto.UpdateSurveyRequest;
import com.bisoshi.karta.modules.survey.service.SurveyService;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.ws.rs.*;
import jakarta.annotation.security.RolesAllowed;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.Authenticated;
import org.jboss.resteasy.reactive.RestPath;

@RequiredArgsConstructor
@Tag(name = "Survey Management", description = "Endpoints for survey management")
@Path("/api/v1")
@Authenticated
public class SurveyController {

    private final SecurityIdentity authentication;

    private final SurveyService surveyService;

    // ------------------------------------------------------------------
    // User-facing
    // ------------------------------------------------------------------

    @GET
    @Path("/surveys")
    @Operation(summary = "Get my surveys", description = "Get surveys assigned to the current user")
    public ResponseDto<List<SurveyAssignmentResponse>> getMySurveys() {
        List<SurveyAssignmentResponse> surveys = surveyService.getMySurveys(authentication);
        return ResponseDto.success("My surveys retrieved successfully", surveys);
    }

    @GET
    @Path("/surveys/{assignmentId}")
    @Operation(summary = "Get a survey assignment", description = "Get a single survey assignment with the form to answer")
    public ResponseDto<SurveyAssignmentResponse> getSurveyAssignment(
            @RestPath UUID assignmentId) {
        SurveyAssignmentResponse assignment = surveyService.getSurveyAssignment(assignmentId, authentication);
        return ResponseDto.success("Survey retrieved successfully", assignment);
    }

    @POST
    @Path("/surveys/{assignmentId}/respond")
    @Operation(summary = "Submit survey responses", description = "Submit the responses for a survey assignment")
    public ResponseDto<SurveyAssignmentResponse> submitSurvey(
            @RestPath UUID assignmentId,
            @Valid SubmitSurveyRequest request) {
        SurveyAssignmentResponse assignment = surveyService.submitSurvey(assignmentId, request, authentication);
        return ResponseDto.success(AppConstants.SURVEY_SUBMITTED_SUCCESSFULLY, assignment);
    }

    // ------------------------------------------------------------------
    // Admin
    // ------------------------------------------------------------------

    @GET
    @Path("/admin/surveys")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Get all surveys", description = "Get all surveys (admin only)")
    public ResponseDto<List<SurveyResponse>> getAllSurveys() {
        List<SurveyResponse> surveys = surveyService.getAllSurveys();
        return ResponseDto.success("Surveys retrieved successfully", surveys);
    }

    @GET
    @Path("/admin/surveys/{surveyId}/results")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Get survey results", description = "Get all assignments and responses for a survey (admin only)")
    public ResponseDto<List<AdminSurveyAssignmentResponse>> getSurveyResults(
            @RestPath UUID surveyId) {
        List<AdminSurveyAssignmentResponse> results = surveyService.getSurveyResults(surveyId);
        return ResponseDto.success("Survey results retrieved successfully", results);
    }

    @POST
    @Path("/admin/surveys")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Create a survey", description = "Create a new survey with a form JSON (admin only)")
    public ResponseDto<SurveyResponse> createSurvey(
            @Valid CreateSurveyRequest request) {
        SurveyResponse survey = surveyService.createSurvey(request, authentication);
        return ResponseDto.success(AppConstants.SURVEY_CREATED_SUCCESSFULLY, survey);
    }

    @PUT
    @Path("/admin/surveys/{surveyId}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Update a survey", description = "Update an existing survey and its form JSON (admin only)")
    public ResponseDto<SurveyResponse> updateSurvey(
            @RestPath UUID surveyId,
            @Valid UpdateSurveyRequest request) {
        SurveyResponse survey = surveyService.updateSurvey(surveyId, request, authentication);
        return ResponseDto.success(AppConstants.SURVEY_UPDATED_SUCCESSFULLY, survey);
    }

    @DELETE
    @Path("/admin/surveys/{surveyId}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Delete a survey", description = "Delete an existing survey and all its assignments and responses (admin only)")
    public ResponseDto<Void> deleteSurvey(
            @RestPath UUID surveyId) {
        surveyService.deleteSurvey(surveyId, authentication);
        return ResponseDto.success(AppConstants.SURVEY_DELETED_SUCCESSFULLY, null);
    }

    @POST
    @Path("/admin/surveys/{surveyId}/assign")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Assign survey to all or selected users", description = "Assign a survey to all active users or specific user IDs (admin only)")
    public ResponseDto<Integer> assignSurvey(
            @RestPath UUID surveyId,
            AssignSurveyRequest request) {
        int assigned = surveyService.assignSurvey(surveyId, request, authentication);
        return ResponseDto.success("Survey assigned to " + assigned + " users", assigned);
    }

    @POST
    @Path("/admin/surveys/{surveyId}/assign-all")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Assign survey to all users", description = "Assign a survey to all active users (admin only)")
    public ResponseDto<Integer> assignSurveyToAllUsers(
            @RestPath UUID surveyId) {
        int assigned = surveyService.assignSurveyToAllUsers(surveyId, authentication);
        return ResponseDto.success("Survey assigned to " + assigned + " users", assigned);
    }
}
