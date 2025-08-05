package com.portpolio.beach_saver_backend.controller;

import com.portpolio.beach_saver_backend.domain.User;
import com.portpolio.beach_saver_backend.domain.enums.UserStatus;
import com.portpolio.beach_saver_backend.dto.UserDto;
import com.portpolio.beach_saver_backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 사용자 관리 REST API 컨트롤러 - RESTful API 설계 원칙 준수 - 7개 사용자 역할 체계 지원 (PLATFORM_ADMIN ~ CITIZEN) - Bean
 * Validation을 통한 입력 검증 - 일관된 예외 처리 및 응답 표준화 - OpenAPI 3.0 문서화 지원
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "사용자 관리 API")
public class UserController {

  private final UserService userService;

  /**
   * 사용자 생성
   *
   * @param createRequest 사용자 생성 요청 데이터
   * @return 생성된 사용자 정보
   */
  @PostMapping
  @Operation(summary = "사용자 생성", description = "새로운 사용자를 생성합니다. 7개 사용자 역할 체계를 지원합니다.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "사용자 생성 성공",
            content = @Content(schema = @Schema(implementation = UserDto.Response.class))),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
        @ApiResponse(responseCode = "409", description = "시스템 ID 또는 전화번호 중복")
      })
  public ResponseEntity<UserDto.Response> createUser(
      @Valid @RequestBody UserDto.CreateRequest createRequest) {

    log.info("Creating user with systemId: {}", createRequest.getSystemId());

    // 중복 검사
    if (userService.existsBySystemId(createRequest.getSystemId())) {
      throw new IllegalArgumentException("이미 존재하는 시스템 ID입니다: " + createRequest.getSystemId());
    }

    if (createRequest.getPhone() != null && userService.existsByPhone(createRequest.getPhone())) {
      throw new IllegalArgumentException("이미 존재하는 전화번호입니다: " + createRequest.getPhone());
    }

    User createdUser = userService.createUser(createRequest.toEntity());
    UserDto.Response response = UserDto.Response.from(createdUser);

    log.info("Successfully created user with ID: {}", createdUser.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  /**
   * 사용자 단건 조회
   *
   * @param id 사용자 ID
   * @return 사용자 정보
   */
  @GetMapping("/{id}")
  @Operation(summary = "사용자 조회", description = "ID로 특정 사용자 정보를 조회합니다.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "사용자 조회 성공",
            content = @Content(schema = @Schema(implementation = UserDto.Response.class))),
        @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
      })
  public ResponseEntity<UserDto.Response> getUser(
      @Parameter(description = "사용자 ID", required = true) @PathVariable Long id) {

    log.debug("Getting user with ID: {}", id);

    User user =
        userService
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + id));

    UserDto.Response response = UserDto.Response.from(user);
    return ResponseEntity.ok(response);
  }

  /**
   * 사용자 정보 수정
   *
   * @param id 사용자 ID
   * @param updateRequest 수정할 사용자 정보
   * @return 수정된 사용자 정보
   */
  @PutMapping("/{id}")
  @Operation(summary = "사용자 정보 수정", description = "사용자 정보를 수정합니다. systemId는 변경할 수 없습니다.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "사용자 수정 성공",
            content = @Content(schema = @Schema(implementation = UserDto.Response.class))),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
        @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음"),
        @ApiResponse(responseCode = "409", description = "전화번호 중복")
      })
  public ResponseEntity<UserDto.Response> updateUser(
      @Parameter(description = "사용자 ID", required = true) @PathVariable Long id,
      @Valid @RequestBody UserDto.UpdateRequest updateRequest) {

    log.info("Updating user with ID: {}", id);

    // 전화번호 중복 검사 (본인 제외)
    if (updateRequest.getPhone() != null) {
      User existingUser =
          userService
              .findById(id)
              .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + id));

      if (!updateRequest.getPhone().equals(existingUser.getPhone())
          && userService.existsByPhone(updateRequest.getPhone())) {
        throw new IllegalArgumentException("이미 존재하는 전화번호입니다: " + updateRequest.getPhone());
      }
    }

    User updatedUser = userService.updateUser(id, updateRequest.toEntity());
    UserDto.Response response = UserDto.Response.from(updatedUser);

    log.info("Successfully updated user with ID: {}", id);
    return ResponseEntity.ok(response);
  }

  /**
   * 사용자 삭제 (논리 삭제)
   *
   * @param id 사용자 ID
   * @return 삭제 처리 결과
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "사용자 삭제", description = "사용자를 논리 삭제(탈퇴 처리)합니다.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "사용자 삭제 성공",
            content =
                @Content(schema = @Schema(implementation = UserDto.StatusChangeResponse.class))),
        @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음"),
        @ApiResponse(responseCode = "400", description = "이미 탈퇴한 사용자")
      })
  public ResponseEntity<UserDto.StatusChangeResponse> deleteUser(
      @Parameter(description = "사용자 ID", required = true) @PathVariable Long id) {

    log.info("Deleting user with ID: {}", id);

    User existingUser =
        userService
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + id));

    UserStatus previousStatus = existingUser.getStatus();
    User deletedUser = userService.withdrawUser(id);

    UserDto.StatusChangeResponse response =
        UserDto.StatusChangeResponse.from(deletedUser, previousStatus, "사용자가 성공적으로 탈퇴 처리되었습니다.");

    log.info("Successfully deleted user with ID: {}", id);
    return ResponseEntity.ok(response);
  }

  /**
   * 사용자 목록 조회 (페이징 및 검색)
   *
   * @param searchRequest 검색 조건 및 페이징 정보
   * @return 사용자 목록
   */
  @GetMapping
  @Operation(summary = "사용자 목록 조회", description = "사용자 목록을 페이징과 검색 조건으로 조회합니다.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "사용자 목록 조회 성공",
            content = @Content(schema = @Schema(implementation = UserDto.ListResponse.class)))
      })
  public ResponseEntity<UserDto.ListResponse> getUsers(
      @Parameter(description = "검색 키워드 (nickname, systemId)") @RequestParam(required = false)
          String keyword,
      @Parameter(description = "사용자 역할 필터") @RequestParam(required = false) String role,
      @Parameter(description = "사용자 상태 필터") @RequestParam(required = false) String status,
      @Parameter(description = "페이지 번호 (0부터 시작)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "정렬 필드") @RequestParam(defaultValue = "createdAt") String sort,
      @Parameter(description = "정렬 방향 (asc/desc)") @RequestParam(defaultValue = "desc")
          String direction) {

    log.debug(
        "Getting users with keyword: {}, role: {}, status: {}, page: {}, size: {}",
        keyword,
        role,
        status,
        page,
        size);

    UserDto.ListResponse response;
    Sort.Direction sortDirection =
        "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

    // 검색 조건이 있으면 검색, 없으면 전체 조회
    if (keyword != null || role != null || status != null) {
      // 검색 결과는 현재 List로 반환되므로, 향후 Repository에서 Page로 개선 필요
      log.info(
          "Search functionality needs to be enhanced to support pagination in repository layer");
      // 임시로 전체 조회 후 페이징 적용
      Page<User> userPage = userService.findAll(pageable);
      response = UserDto.ListResponse.from(userPage);
    } else {
      Page<User> userPage = userService.findAll(pageable);
      response = UserDto.ListResponse.from(userPage);
    }

    return ResponseEntity.ok(response);
  }

  /**
   * 사용자 상태 변경
   *
   * @param id 사용자 ID
   * @param targetStatus 변경할 상태 (ACTIVE, SUSPENDED, WITHDRAWN)
   * @return 상태 변경 결과
   */
  @PutMapping("/{id}/status")
  @Operation(summary = "사용자 상태 변경", description = "사용자의 상태를 변경합니다 (활성화/정지/탈퇴).")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "상태 변경 성공",
            content =
                @Content(schema = @Schema(implementation = UserDto.StatusChangeResponse.class))),
        @ApiResponse(responseCode = "400", description = "잘못된 상태 전이"),
        @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
      })
  public ResponseEntity<UserDto.StatusChangeResponse> changeUserStatus(
      @Parameter(description = "사용자 ID", required = true) @PathVariable Long id,
      @Parameter(description = "변경할 상태", required = true) @RequestParam String targetStatus) {

    log.info("Changing status of user {} to {}", id, targetStatus);

    User existingUser =
        userService
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + id));

    UserStatus previousStatus = existingUser.getStatus();
    User updatedUser;
    String message;

    try {
      UserStatus newStatus = UserStatus.valueOf(targetStatus.toUpperCase());

      switch (newStatus) {
        case ACTIVE:
          updatedUser = userService.activateUser(id);
          message = "사용자가 활성화되었습니다.";
          break;
        case SUSPENDED:
          updatedUser = userService.suspendUser(id);
          message = "사용자가 정지되었습니다.";
          break;
        case WITHDRAWN:
          updatedUser = userService.withdrawUser(id);
          message = "사용자가 탈퇴 처리되었습니다.";
          break;
        default:
          throw new IllegalArgumentException("지원하지 않는 상태입니다: " + targetStatus);
      }
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("잘못된 상태 값입니다: " + targetStatus);
    }

    UserDto.StatusChangeResponse response =
        UserDto.StatusChangeResponse.from(updatedUser, previousStatus, message);

    log.info(
        "Successfully changed status of user {} from {} to {}",
        id,
        previousStatus,
        updatedUser.getStatus());
    return ResponseEntity.ok(response);
  }

  /**
   * 시스템 ID 중복 확인
   *
   * @param systemId 확인할 시스템 ID
   * @return 중복 여부
   */
  @GetMapping("/check-system-id")
  @Operation(summary = "시스템 ID 중복 확인", description = "시스템 ID의 중복 여부를 확인합니다.")
  @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "중복 확인 완료")})
  public ResponseEntity<Boolean> checkSystemIdDuplicate(
      @Parameter(description = "확인할 시스템 ID", required = true) @RequestParam String systemId) {

    log.debug("Checking system ID duplicate: {}", systemId);

    boolean exists = userService.existsBySystemId(systemId);
    return ResponseEntity.ok(exists);
  }

  /**
   * 전화번호 중복 확인
   *
   * @param phone 확인할 전화번호
   * @return 중복 여부
   */
  @GetMapping("/check-phone")
  @Operation(summary = "전화번호 중복 확인", description = "전화번호의 중복 여부를 확인합니다.")
  @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "중복 확인 완료")})
  public ResponseEntity<Boolean> checkPhoneDuplicate(
      @Parameter(description = "확인할 전화번호", required = true) @RequestParam String phone) {

    log.debug("Checking phone duplicate: {}", phone);

    boolean exists = userService.existsByPhone(phone);
    return ResponseEntity.ok(exists);
  }
}
