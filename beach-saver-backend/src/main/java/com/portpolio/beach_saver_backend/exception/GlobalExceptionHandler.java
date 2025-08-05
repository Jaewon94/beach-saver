package com.portpolio.beach_saver_backend.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

/** 전역 예외 처리 핸들러 - 일관된 오류 응답 구조 제공 - 사용자 친화적인 오류 메시지 - 보안을 위한 민감정보 제외 - 개발/운영 환경별 상세도 조절 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  /** Bean Validation 예외 처리 - @Valid 어노테이션으로 검증 실패한 경우 - 필드별 오류 메시지를 상세히 제공 */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationExceptions(
      MethodArgumentNotValidException ex, WebRequest request) {

    log.warn("Validation error occurred: {}", ex.getMessage());

    Map<String, String> fieldErrors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            (error) -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              fieldErrors.put(fieldName, errorMessage);
            });

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Failed")
            .message("입력 데이터 검증에 실패했습니다.")
            .path(request.getDescription(false).replace("uri=", ""))
            .fieldErrors(fieldErrors)
            .build();

    return ResponseEntity.badRequest().body(errorResponse);
  }

  /** IllegalArgumentException 예외 처리 - 비즈니스 로직에서 발생하는 잘못된 인수 오류 - 사용자 입력 오류나 데이터 무결성 위반 */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
      IllegalArgumentException ex, WebRequest request) {

    log.warn("Illegal argument exception: {}", ex.getMessage());

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Bad Request")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

    return ResponseEntity.badRequest().body(errorResponse);
  }

  /** IllegalStateException 예외 처리 - 잘못된 상태에서 수행된 작업 - 비즈니스 규칙 위반 (예: 탈퇴한 사용자 활성화 시도) */
  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ErrorResponse> handleIllegalStateException(
      IllegalStateException ex, WebRequest request) {

    log.warn("Illegal state exception: {}", ex.getMessage());

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Bad Request")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

    return ResponseEntity.badRequest().body(errorResponse);
  }

  /** 모든 기타 예외 처리 - 예상하지 못한 서버 내부 오류 - 보안을 위해 상세 정보는 로그에만 기록 */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {

    log.error("Unexpected error occurred", ex);

    ErrorResponse errorResponse =
        ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("Internal Server Error")
            .message("서버 내부 오류가 발생했습니다. 관리자에게 문의해주세요.")
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }

  /** 표준화된 오류 응답 구조 */
  public static class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> fieldErrors;

    // 기본 생성자
    public ErrorResponse() {}

    // Builder 패턴을 위한 생성자
    private ErrorResponse(Builder builder) {
      this.timestamp = builder.timestamp;
      this.status = builder.status;
      this.error = builder.error;
      this.message = builder.message;
      this.path = builder.path;
      this.fieldErrors = builder.fieldErrors;
    }

    // Getter 메서드들
    public LocalDateTime getTimestamp() {
      return timestamp;
    }

    public int getStatus() {
      return status;
    }

    public String getError() {
      return error;
    }

    public String getMessage() {
      return message;
    }

    public String getPath() {
      return path;
    }

    public Map<String, String> getFieldErrors() {
      return fieldErrors;
    }

    // Setter 메서드들
    public void setTimestamp(LocalDateTime timestamp) {
      this.timestamp = timestamp;
    }

    public void setStatus(int status) {
      this.status = status;
    }

    public void setError(String error) {
      this.error = error;
    }

    public void setMessage(String message) {
      this.message = message;
    }

    public void setPath(String path) {
      this.path = path;
    }

    public void setFieldErrors(Map<String, String> fieldErrors) {
      this.fieldErrors = fieldErrors;
    }

    // Builder 패턴
    public static Builder builder() {
      return new Builder();
    }

    public static class Builder {
      private LocalDateTime timestamp;
      private int status;
      private String error;
      private String message;
      private String path;
      private Map<String, String> fieldErrors;

      public Builder timestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
      }

      public Builder status(int status) {
        this.status = status;
        return this;
      }

      public Builder error(String error) {
        this.error = error;
        return this;
      }

      public Builder message(String message) {
        this.message = message;
        return this;
      }

      public Builder path(String path) {
        this.path = path;
        return this;
      }

      public Builder fieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
        return this;
      }

      public ErrorResponse build() {
        return new ErrorResponse(this);
      }
    }
  }
}
