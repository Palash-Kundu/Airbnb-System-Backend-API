package com.ABL.AirBnb.Advice;

import com.ABL.AirBnb.Exceptions.*;
import com.ABL.AirBnb.Utility.ApiError;
import com.ABL.AirBnb.Utility.ApiResponse;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.*;


@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFoundException exception){
        ApiError error = ApiError.builder().status(exception.getStatus())
                                                .message(exception.getMessage())
                                                .build();
        return new ResponseEntity<>(new ApiResponse<>(error),exception.getStatus());

    }
    @ExceptionHandler(ConflictingDataException.class)
    public ResponseEntity<ApiResponse<?>> handleConflictingDataException(ConflictingDataException exception){
        ApiError error = ApiError.builder().status(exception.getStatus())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity(new ApiResponse<>(error),exception.getStatus());
    }
    @ExceptionHandler(StateMismatchException.class)
    public ResponseEntity<ApiResponse<?>> handleStateMismatchException(StateMismatchException exception){
        ApiError error = ApiError.builder().status(exception.getStatus())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(new ApiResponse<>(error),exception.getStatus());

    }
    @ExceptionHandler(EmptyResultSetException.class)
    public ResponseEntity<ApiResponse<?>> handleEmptyResultSetException(EmptyResultSetException exception){
        ApiError error = ApiError.builder().status(exception.getStatus())
                        .message(exception.getMessage())
                        .build();
        return new ResponseEntity<>(new ApiResponse<>(error),exception.getStatus());

    }
    @ExceptionHandler(UnauthorizedDeniedAccessException.class)
    public ResponseEntity<ApiResponse<?>> handleUnathorizedDeniedAccessException(UnauthorizedDeniedAccessException exception){
        ApiError error = ApiError.builder()
                                 .status(exception.getStatus())
                                 .message(exception.getMessage())
                                 .build();
        return new ResponseEntity<>(new ApiResponse<>(error),exception.getStatus());
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException exception){
        ApiError error = ApiError.builder()
                .status(HttpStatus.UNAUTHORIZED)
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(new ApiResponse<>(error),HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<?>> handleJwtException(JwtException exception){
        ApiError error = ApiError.builder()
                .status(HttpStatus.UNAUTHORIZED)
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(new ApiResponse<>(error),HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDeniedException(AccessDeniedException exception){
        ApiError error = ApiError.builder()
                .status(HttpStatus.FORBIDDEN)
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(new ApiResponse<>(error),HttpStatus.FORBIDDEN);
    }


}
