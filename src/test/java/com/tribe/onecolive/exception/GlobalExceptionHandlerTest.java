package com.tribe.onecolive.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tribe.onecolive.model.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

class GlobalExceptionHandlerTest {

  @Test
  void oversizedUploadReturnsPayloadTooLarge() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();

    ResponseEntity<ErrorResponse> response =
        handler.handleMaxUploadSizeExceededException(
            new MaxUploadSizeExceededException(1_048_576L), null);

    assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
    assertEquals("FILE_TOO_LARGE", response.getBody().getErrorCode());
  }

  @Test
  void missingFilePartReturnsBadRequest() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();

    ResponseEntity<ErrorResponse> response =
        handler.handleMissingServletRequestPartException(
            new MissingServletRequestPartException("file"), null);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("MISSING_FILE_PART", response.getBody().getErrorCode());
  }

  @Test
  void malformedMultipartRequestReturnsBadRequest() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();

    ResponseEntity<ErrorResponse> response =
        handler.handleMultipartException(new MultipartException("Invalid multipart request"), null);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("INVALID_MULTIPART_REQUEST", response.getBody().getErrorCode());
  }
}
