package com.tribe.onecolive.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tribe.onecolive.model.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleUserNotFoundException(
      UserNotFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Resource not found", ex.getMessage(), "USER_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(UserAlreadyExistsException.class)
  public ResponseEntity<ErrorResponse> handleUserAlreadyExistsException(
      UserAlreadyExistsException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "User already exists",
            ex.getMessage(),
            "USER_ALREADY_EXISTS",
            HttpStatus.CONFLICT.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
  }

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<ErrorResponse> handleInvalidCredentialsException(
      InvalidCredentialsException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid credentials",
            "The email or password you entered is incorrect.",
            "INVALID_CREDENTIALS",
            HttpStatus.UNAUTHORIZED.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
  public ResponseEntity<ErrorResponse> handleBadCredentialsException(
      org.springframework.security.authentication.BadCredentialsException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid credentials",
            "The email or password you entered is incorrect.",
            "BAD_CREDENTIALS",
            HttpStatus.UNAUTHORIZED.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(AuthenticationException.class)
public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
    // Log the actual exception for debugging purposes
    log.error("Authentication failed during API call", ex);

    // Construct standardized error response with 401 Unauthorized status
    ErrorResponse errorResponse = new ErrorResponse(
            "Authentication Failed", 
            ex.getMessage() != null ? ex.getMessage() : "Invalid credentials or token provided.", 
            "AUTHENTICATION_FAILED", 
            HttpStatus.UNAUTHORIZED.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
}

  @ExceptionHandler(NoHandlerFoundException.class)
  public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
      NoHandlerFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Resource not found",
            "The requested resource could not be found.",
            "ENDPOINT_NOT_FOUND",
            HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  // Validation error handling
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationExceptions(
      MethodArgumentNotValidException ex, WebRequest request) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            (error) -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });

    String errorMessage =
        errors.entrySet().stream()
            .map(entry -> entry.getKey() + ": " + entry.getValue())
            .collect(Collectors.joining(", "));

    ErrorResponse errorResponse =
        new ErrorResponse(
            "Validation failed", errorMessage, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolationException(
      ConstraintViolationException ex, WebRequest request) {
    String errorMessage =
        ex.getConstraintViolations().stream()
            .map(ConstraintViolation::getMessage)
            .collect(Collectors.joining(", "));

    ErrorResponse errorResponse =
        new ErrorResponse(
            "Validation failed",
            errorMessage,
            "CONSTRAINT_VIOLATION",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
      HttpMessageNotReadableException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid request format",
            "The server response could not be processed.",
            "INVALID_REQUEST_FORMAT",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
      MissingServletRequestParameterException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Missing required parameter",
            "Required parameter '" + ex.getParameterName() + "' is missing",
            "MISSING_PARAMETER",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(
      MaxUploadSizeExceededException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "File too large",
            "The uploaded file exceeds the maximum permitted size.",
            "FILE_TOO_LARGE",
            HttpStatus.PAYLOAD_TOO_LARGE.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.PAYLOAD_TOO_LARGE);
  }

  @ExceptionHandler(MissingServletRequestPartException.class)
  public ResponseEntity<ErrorResponse> handleMissingServletRequestPartException(
      MissingServletRequestPartException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Missing uploaded file",
            "The required file part is missing from the multipart request.",
            "MISSING_FILE_PART",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MultipartException.class)
  public ResponseEntity<ErrorResponse> handleMultipartException(
      MultipartException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid multipart request",
            "The uploaded file could not be processed. Check the multipart request format.",
            "INVALID_MULTIPART_REQUEST",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
      MethodArgumentTypeMismatchException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid parameter type",
            "Parameter '"
                + ex.getName()
                + "' should be of type "
                + ex.getRequiredType().getSimpleName(),
            "INVALID_PARAMETER_TYPE",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
      HttpRequestMethodNotSupportedException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Method not allowed",
            "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint",
            "METHOD_NOT_ALLOWED",
            HttpStatus.METHOD_NOT_ALLOWED.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDeniedException(
      AccessDeniedException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Access forbidden",
            "You do not have permission to perform this action.",
            "ACCESS_DENIED",
            HttpStatus.FORBIDDEN.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
      IllegalArgumentException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid argument",
            ex.getMessage(),
            "INVALID_ARGUMENT",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ErrorResponse> handleRuntimeException(
      RuntimeException ex, WebRequest request) {
    // Check if the exception message indicates authentication failure
    if (ex.getMessage() != null && ex.getMessage().contains("User not authenticated")) {
      ErrorResponse errorResponse =
          new ErrorResponse(
              "Session expired",
              "Your session has expired. Please log in again.",
              "TOKEN_EXPIRED",
              HttpStatus.UNAUTHORIZED.value());
      return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    ErrorResponse errorResponse =
        new ErrorResponse(
            "An unexpected error occurred",
            ex.getMessage() != null ? ex.getMessage() : "Unknown error",
            "INTERNAL_SERVER_ERROR",
            HttpStatus.INTERNAL_SERVER_ERROR.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
  }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
    // Log the actual exception for debugging
    ex.printStackTrace();

    ErrorResponse errorResponse =
        new ErrorResponse(
            "An unexpected error occurred",
            ex.getMessage() != null ? ex.getMessage() : "Unknown error",
            "INTERNAL_SERVER_ERROR",
            HttpStatus.INTERNAL_SERVER_ERROR.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(PostNotFoundException.class)
  public ResponseEntity<ErrorResponse> handlePostNotFoundException(
      PostNotFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Resource not found", ex.getMessage(), "POST_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(InvalidPostDataException.class)
  public ResponseEntity<ErrorResponse> handleInvalidPostDataException(
      InvalidPostDataException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Invalid post data",
            ex.getMessage(),
            "INVALID_POST_DATA",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(NewUserNotAllowedException.class)
  public ResponseEntity<ErrorResponse> handleNewUserNotAllowedException(
      NewUserNotAllowedException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "New user registration not allowed",
            ex.getMessage(),
            "NEW_USER_NOT_ALLOWED",
            HttpStatus.FORBIDDEN.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler(MaxLimitException.class)
  public ResponseEntity<ErrorResponse> handleMaximumLimitException(
      MaxLimitException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Maximum limit exceeded",
            ex.getMessage(),
            "MAXIMUM_LIMIT_EXCEEDED",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(PaymentException.class)
  public ResponseEntity<ErrorResponse> handlePaymentException(
      PaymentException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Payment processing failed",
            ex.getMessage(),
            "PAYMENT_ERROR",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
      ResourceNotFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Resource not found",
            ex.getMessage(),
            "RESOURCE_NOT_FOUND",
            HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(RoomOccupancyException.class)
  public ResponseEntity<ErrorResponse> handleRoomOccupancyException(
      RoomOccupancyException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Room occupancy error",
            ex.getMessage(),
            "ROOM_OCCUPANCY_ERROR",
            HttpStatus.CONFLICT.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
  }

  @ExceptionHandler(RoomNotAvailableException.class)
  public ResponseEntity<ErrorResponse> handleRoomNotAvailableException(
      RoomNotAvailableException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Room not available",
            ex.getMessage(),
            "ROOM_NOT_AVAILABLE",
            HttpStatus.CONFLICT.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
  }

  @ExceptionHandler(PropertyValidationException.class)
  public ResponseEntity<ErrorResponse> handlePropertyValidationException(
      PropertyValidationException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Property validation error",
            ex.getMessage(),
            "PROPERTY_VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(TenantValidationException.class)
  public ResponseEntity<ErrorResponse> handleTenantValidationException(
      TenantValidationException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Tenant validation error",
            ex.getMessage(),
            "TENANT_VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(RoomValidationException.class)
  public ResponseEntity<ErrorResponse> handleRoomValidationException(
      RoomValidationException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Room validation error",
            ex.getMessage(),
            "ROOM_VALIDATION_ERROR",
            HttpStatus.BAD_REQUEST.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ChatNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleChatNotFoundException(
      ChatNotFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Chat not found", ex.getMessage(), "CHAT_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(TicketNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleTicketNotFoundException(
      TicketNotFoundException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Ticket not found", ex.getMessage(), "TICKET_NOT_FOUND", HttpStatus.NOT_FOUND.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(UnauthorizedChatAccessException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorizedChatAccessException(
      UnauthorizedChatAccessException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Unauthorized access",
            ex.getMessage(),
            "UNAUTHORIZED_CHAT_ACCESS",
            HttpStatus.FORBIDDEN.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler(ChatDisabledException.class)
  public ResponseEntity<ErrorResponse> handleChatDisabledException(
      ChatDisabledException ex, WebRequest request) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            "Chat disabled", ex.getMessage(), "CHAT_DISABLED", HttpStatus.FORBIDDEN.value());
    return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
  }
}
