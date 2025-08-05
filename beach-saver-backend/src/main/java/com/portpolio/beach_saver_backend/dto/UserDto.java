package com.portpolio.beach_saver_backend.dto;

import com.portpolio.beach_saver_backend.domain.User;
import com.portpolio.beach_saver_backend.domain.enums.UserRole;
import com.portpolio.beach_saver_backend.domain.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 사용자 관련 DTO 클래스들 */
public class UserDto {

  /** 사용자 생성 요청 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class CreateRequest {
    @NotBlank(message = "시스템 ID는 필수입니다")
    @Size(min = 3, max = 50, message = "시스템 ID는 3-50자 사이여야 합니다")
    private String systemId;

    @Size(max = 50, message = "닉네임은 50자 이하여야 합니다")
    private String nickname;

    @Pattern(regexp = "^01[016789]\\d{8}$", message = "올바른 휴대폰 번호 형식이 아닙니다")
    private String phone;

    @NotBlank(message = "비밀번호는 필수입니다")
    @Size(min = 8, max = 100, message = "비밀번호는 8-100자 사이여야 합니다")
    private String password;

    @NotNull(message = "역할은 필수입니다")
    private UserRole role;

    private Long organizationId;

    /** DTO를 Entity로 변환 */
    public User toEntity() {
      return User.builder()
          .systemId(systemId)
          .nickname(nickname)
          .phone(phone)
          .password(password)
          .role(role)
          .status(UserStatus.ACTIVE)
          .build();
    }
  }

  /** 사용자 수정 요청 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class UpdateRequest {
    @Size(max = 50, message = "닉네임은 50자 이하여야 합니다")
    private String nickname;

    @Pattern(regexp = "^01[016789]\\d{8}$", message = "올바른 휴대폰 번호 형식이 아닙니다")
    private String phone;

    @Size(min = 8, max = 100, message = "비밀번호는 8-100자 사이여야 합니다")
    private String password;

    private UserRole role;

    private Long organizationId;

    /** DTO를 Entity로 변환 */
    public User toEntity() {
      return User.builder().nickname(nickname).phone(phone).password(password).role(role).build();
    }
  }

  /** 사용자 응답 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class Response {
    private Long id;
    private String systemId;
    private String nickname;
    private String phone;
    private UserRole role;
    private String roleName;
    private UserStatus status;
    private String statusName;
    private Long organizationId;
    private String organizationName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    /** Entity를 DTO로 변환 */
    public static Response from(User user) {
      return Response.builder()
          .id(user.getId())
          .systemId(user.getSystemId())
          .nickname(user.getNickname())
          .phone(user.getPhone())
          .role(user.getRole())
          .roleName(user.getRole().getDescription())
          .status(user.getStatus())
          .statusName(user.getStatus().getDescription())
          .organizationId(user.getOrganization() != null ? user.getOrganization().getId() : null)
          .organizationName(
              user.getOrganization() != null ? user.getOrganization().getName() : null)
          .createdAt(user.getCreatedAt())
          .updatedAt(user.getUpdatedAt())
          .deletedAt(user.getDeletedAt())
          .build();
    }
  }

  /** 사용자 검색 요청 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class SearchRequest {
    private String keyword; // nickname 또는 systemId로 검색
    private String role; // 역할 필터
    private String status; // 상태 필터

    @Builder.Default private int page = 0; // 페이지 번호 (0부터 시작)

    @Builder.Default private int size = 20; // 페이지 크기

    @Builder.Default private String sort = "createdAt"; // 정렬 필드

    @Builder.Default private String direction = "desc"; // 정렬 방향 (asc, desc)
  }

  /** 사용자 목록 응답 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class ListResponse {
    private java.util.List<Response> users;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int size;
    private boolean first;
    private boolean last;

    /** Page<User>를 ListResponse로 변환 */
    public static ListResponse from(org.springframework.data.domain.Page<User> userPage) {
      return ListResponse.builder()
          .users(userPage.getContent().stream().map(Response::from).toList())
          .currentPage(userPage.getNumber())
          .totalPages(userPage.getTotalPages())
          .totalElements(userPage.getTotalElements())
          .size(userPage.getSize())
          .first(userPage.isFirst())
          .last(userPage.isLast())
          .build();
    }
  }

  /** 비밀번호 변경 요청 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class ChangePasswordRequest {
    @NotBlank(message = "현재 비밀번호는 필수입니다")
    private String currentPassword;

    @NotBlank(message = "새 비밀번호는 필수입니다")
    @Size(min = 8, max = 100, message = "새 비밀번호는 8-100자 사이여야 합니다")
    private String newPassword;

    @NotBlank(message = "비밀번호 확인은 필수입니다")
    private String confirmPassword;
  }

  /** 사용자 상태 변경 응답 DTO */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class StatusChangeResponse {
    private Long userId;
    private UserStatus previousStatus;
    private UserStatus currentStatus;
    private LocalDateTime changedAt;
    private String message;

    public static StatusChangeResponse from(User user, UserStatus previousStatus, String message) {
      return StatusChangeResponse.builder()
          .userId(user.getId())
          .previousStatus(previousStatus)
          .currentStatus(user.getStatus())
          .changedAt(LocalDateTime.now())
          .message(message)
          .build();
    }
  }
}
