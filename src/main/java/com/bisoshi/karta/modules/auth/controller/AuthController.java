package com.bisoshi.karta.modules.auth.controller;


import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.auth.dto.ChangePasswordRequest;
import com.bisoshi.karta.modules.auth.dto.ForgotPasswordRequest;
import com.bisoshi.karta.modules.auth.dto.LoginRequest;
import com.bisoshi.karta.modules.auth.dto.LoginResponse;
import com.bisoshi.karta.modules.auth.dto.RefreshTokenRequest;
import com.bisoshi.karta.modules.auth.dto.RegisterInvitedRequest;
import com.bisoshi.karta.modules.auth.dto.ResetPasswordRequest;
import com.bisoshi.karta.modules.auth.dto.UpdateProfileRequest;
import com.bisoshi.karta.modules.auth.dto.UserResponse;
import com.bisoshi.karta.modules.auth.dto.VerifyResetCodeRequest;
import com.bisoshi.karta.modules.auth.service.AuthService;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.ws.rs.*;
import jakarta.annotation.security.PermitAll;
import io.quarkus.security.Authenticated;

@Path("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for authentication and user registration")
@Authenticated
public class AuthController {

    private final AuthService authService;

    @POST
    @Path("/login")
    @PermitAll
    @Operation(summary = "Login user", description = "Login user with email and password")
    public ResponseDto<LoginResponse> login(@Valid LoginRequest request) {
        LoginResponse response = authService.login(request);

        return ResponseDto.success("Login successful", response);
    }

    @POST
    @Path("/refresh")
    @PermitAll
    @Operation(summary = "Refresh access token", description = "Issues a new access token using a valid refresh token")
    public ResponseDto<LoginResponse> refresh(@Valid RefreshTokenRequest request) {
        LoginResponse response = authService.refresh(request.getRefreshToken());

        return ResponseDto.success("Token refreshed", response);
    }

    @POST
    @Path("/logout")
    @Operation(summary = "Logout user", description = "Records the logout event for the authenticated user")
    public ResponseDto<Void> logout() {
        authService.logout();

        return ResponseDto.success("Logout successful");
    }

    @POST
    @Path("/register-invited")
    @PermitAll
    @Operation(summary = "Register invited user withadmin temporary password", description = "Register invited user with temporary password")
    public ResponseDto<UserResponse> registerInvited(
            @Valid RegisterInvitedRequest request) {
        UserResponse response = authService.registerInvitedUser(request);
        return ResponseDto.success("Invited user registered successfully", response);
    }

    @GET
    @Path("/me")
    @Operation(summary = "Get current user", description = "Get the authenticated user profile")
    public ResponseDto<UserResponse> getCurrentUser() {
        UserResponse response = authService.getCurrentUser();
        return ResponseDto.success("User profile retrieved successfully", response);
    }

    @PUT
    @Path("/me")
    @Operation(summary = "Update current user", description = "Update the authenticated user profile")
    public ResponseDto<UserResponse> updateCurrentUser(
            @Valid UpdateProfileRequest request) {
        UserResponse response = authService.updateCurrentUser(request);
        return ResponseDto.success(AppConstants.PROFILE_UPDATED_SUCCESSFULLY, response);
    }

    @PUT
    @Path("/change-password")
    @Operation(summary = "Change password", description = "Change the authenticated user's password")
    public ResponseDto<Void> changePassword(
            @Valid ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseDto.success(AppConstants.PASSWORD_CHANGED_SUCCESSFULLY);
    }

    @POST
    @Path("/forgot-password")
    @PermitAll
    @Operation(summary = "Request password recovery code", description = "Generate a random recovery code and print it to the application console")
    public ResponseDto<Void> forgotPassword(
            @Valid ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseDto.success(AppConstants.PASSWORD_RESET_CODE_SENT);
    }

    @POST
    @Path("/verify-reset-code")
    @PermitAll
    @Operation(summary = "Verify password recovery code", description = "Verify that the recovery code for the given email is valid and not expired")
    public ResponseDto<Void> verifyResetCode(
            @Valid VerifyResetCodeRequest request) {
        authService.verifyResetCode(request);
        return ResponseDto.success(AppConstants.PASSWORD_RESET_CODE_VERIFIED);
    }

    @POST
    @Path("/reset-password")
    @PermitAll
    @Operation(summary = "Reset password with recovery code", description = "Reset user password using the recovery code printed to console")
    public ResponseDto<Void> resetPassword(
            @Valid ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseDto.success(AppConstants.PASSWORD_RESET_SUCCESSFULLY);
    }
}
