package com.keshavnest.keshavnest.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.keshavnest.keshavnest.model.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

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
}
