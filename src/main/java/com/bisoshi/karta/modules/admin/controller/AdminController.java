package com.bisoshi.karta.modules.admin.controller;

import com.bisoshi.karta.common.dto.ResponseDto;
import com.bisoshi.karta.modules.admin.dto.DashboardMetrics;
import com.bisoshi.karta.modules.admin.dto.ProjectSummary;
import com.bisoshi.karta.modules.admin.service.AdminService;
import com.bisoshi.karta.modules.audit.dto.ActivityLogFilter;
import com.bisoshi.karta.modules.audit.dto.ActivityLogResponse;
import com.bisoshi.karta.modules.audit.service.ActivityLogService;
import com.bisoshi.karta.modules.auth.dto.UserResponse;
import com.bisoshi.karta.modules.auth.service.UserService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import jakarta.ws.rs.*;
import jakarta.annotation.security.RolesAllowed;
import org.jboss.resteasy.reactive.RestQuery;

@Path("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Endpoints for admin dashboard (Admin only)")
@RolesAllowed("ADMIN")
public class AdminController {
    
    private final AdminService adminService;
    private final UserService userService;
    private final ActivityLogService activityLogService;
    
    @GET
    @Path("/dashboard")
    @Operation(summary = "Get dashboard metrics", description = "Retrieve dashboard metrics for admin")
    public ResponseDto<DashboardMetrics> getDashboardMetrics() {
        DashboardMetrics metrics = adminService.getDashboardMetrics();
        return ResponseDto.success("Dashboard metrics retrieved successfully", metrics);
    }
    
    @GET
    @Path("/activity")
    @Operation(summary = "Get activity logs", description = "Retrieve activity logs for admin with optional filters")
    public ResponseDto<List<ActivityLogResponse>> getActivityLogs(
            @RestQuery UUID userId,
            @RestQuery String module,
            @RestQuery String action,
            @RestQuery LocalDateTime startDate,
            @RestQuery LocalDateTime endDate) {
        
        ActivityLogFilter filter = new ActivityLogFilter();
        filter.setUserId(userId);
        filter.setModule(module);
        filter.setAction(action);
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        
        List<ActivityLogResponse> logs = activityLogService.getActivityLogs(filter);
        return ResponseDto.success("Activity logs retrieved successfully", logs);
    }
    
    @GET
    @Path("/projects/summary")
    @Operation(summary = "Get project summary", description = "Retrieve project summary for admin")
    public ResponseDto<List<ProjectSummary>> getProjectSummary() {
        List<ProjectSummary> summary = adminService.getProjectSummary();
        return ResponseDto.success("Project summary retrieved successfully", summary);
    }
    
    @GET
    @Path("/users")
    @Operation(summary = "Get all users", description = "Get all users (admin only)")
    public ResponseDto<List<UserResponse>> getUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseDto.success("Users retrieved successfully", users);
    }
}
