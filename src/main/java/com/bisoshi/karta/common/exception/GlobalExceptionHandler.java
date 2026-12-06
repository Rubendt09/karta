package com.bisoshi.karta.common.exception;

import com.bisoshi.karta.common.dto.ResponseDto;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        logger.error("Resource not found: {}", ex.getMessage());
        return RestResponse.status(Response.Status.NOT_FOUND, ResponseDto.error(ex.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleBadCredentialsException(BadCredentialsException ex) {
        logger.error("Bad credentials: {}", ex.getMessage());
        return RestResponse.status(Response.Status.UNAUTHORIZED, ResponseDto.error("Invalid credentials"));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleInvalidTokenException(InvalidTokenException ex) {
        logger.error("Invalid token: {}", ex.getMessage());
        return RestResponse.status(Response.Status.UNAUTHORIZED, ResponseDto.error("Token inválido o expirado"));
    }

    @ServerExceptionMapper({UnauthorizedException.class, AuthenticationFailedException.class})
    public RestResponse<ResponseDto<Void>> handleUnauthenticated(RuntimeException ex) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, ResponseDto.error("No autenticado"));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleAccessDeniedException(ForbiddenException ex) {
        logger.error("Access denied: {}", ex.getMessage());
        return RestResponse.status(Response.Status.FORBIDDEN, ResponseDto.error("Access denied"));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.error("Bad request: {}", ex.getMessage());
        return RestResponse.status(Response.Status.BAD_REQUEST, ResponseDto.error(ex.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleValidationExceptions(ConstraintViolationException ex) {
        logger.error("Validation failed: {}", ex.getMessage());
        return RestResponse.status(Response.Status.BAD_REQUEST, ResponseDto.error("Validation failed"));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleWebApplicationException(WebApplicationException ex) {
        return RestResponse.status(ex.getResponse().getStatusInfo().toEnum(), ResponseDto.error(ex.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<ResponseDto<Void>> handleGlobalException(Exception ex, UriInfo uriInfo) {
        logger.error("Unexpected error at {}: {}", uriInfo.getPath(), ex.getMessage(), ex);
        return RestResponse.status(Response.Status.INTERNAL_SERVER_ERROR,
                ResponseDto.error("An unexpected error occurred: " + ex.getMessage()));
    }
}
