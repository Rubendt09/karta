package com.bisoshi.karta.modules.auth.controller;

import com.bisoshi.karta.common.constants.AppConstants;
import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.auth.dto.RegisterRequest;
import com.bisoshi.karta.modules.auth.dto.UserResponse;
import com.bisoshi.karta.modules.auth.service.UserService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import jakarta.ws.rs.*;
import jakarta.annotation.security.RolesAllowed;
import org.jboss.resteasy.reactive.RestPath;

@Path("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for user management (Admin only)")

@RolesAllowed("ADMIN")
public class UserController {

    private final UserService userService;

    @GET
    @Operation(summary = "Get all users", description = "Get all users")
    public ResponseDto<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseDto.success("Users retrieved successfully", users);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID", description = "Get user by ID")
    public ResponseDto<UserResponse> getUserById(@RestPath UUID id) {
        UserResponse user = userService.getUserById(id);
        return ResponseDto.success("User retrieved successfully", user);
    }

    @POST
    @Operation(summary = "Create new user", description = "Create new user")
    public ResponseDto<UserResponse> createUser(@Valid RegisterRequest request) {
        UserResponse user = userService.createUser(request);
        return ResponseDto.success(AppConstants.USER_CREATED_SUCCESSFULLY, user);
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update user", description = "Update user")
    public ResponseDto<UserResponse> updateUser(@RestPath UUID id,
            @Valid RegisterRequest request) {
        UserResponse user = userService.updateUser(id, request);
        return ResponseDto.success(AppConstants.USER_UPDATED_SUCCESSFULLY, user);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete user (deactivate)", description = "Delete user (deactivate)")
    public ResponseDto<Void> deleteUser(@RestPath UUID id) {
        userService.deleteUser(id);
        return ResponseDto.success(AppConstants.USER_DELETED_SUCCESSFULLY);
    }

    @PUT
    @Path("/{id}/reactivate")
    @Operation(summary = "Reactivate user", description = "Reactivate a deactivated user")
    public ResponseDto<UserResponse> reactivateUser(@RestPath UUID id) {
        UserResponse user = userService.reactivateUser(id);
        return ResponseDto.success(AppConstants.USER_REACTIVATED_SUCCESSFULLY, user);
    }
}
