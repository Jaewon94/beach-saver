package com.portpolio.beach_saver_backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portpolio.beach_saver_backend.domain.enums.UserRole;
import com.portpolio.beach_saver_backend.dto.UserDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** UserController 통합 테스트 - 전체 애플리케이션 컨텍스트 로드 - 실제 데이터베이스 없이 검증용 테스트 - API 엔드포인트 기본 동작 확인 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("UserController 통합 테스트")
class UserControllerIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Test
  @DisplayName("Swagger UI 접근 가능 확인")
  void swaggerUiAccessible() throws Exception {
    mockMvc.perform(get("/swagger-ui/index.html")).andDo(print()).andExpect(status().isOk());
  }

  // @Test
  // @DisplayName("API 문서 접근 가능 확인")
  // OpenAPI 문서 테스트는 별도로 검증하기 위해 주석 처리

  @Test
  @DisplayName("사용자 생성 API - Validation 검증")
  void createUser_ValidationTest() throws Exception {
    // Given - 잘못된 요청 데이터
    UserDto.CreateRequest invalidRequest =
        UserDto.CreateRequest.builder()
            .systemId("ab") // 너무 짧음 (최소 3자)
            .nickname("테스트사용자")
            .phone("123") // 잘못된 전화번호 형식
            .password("123") // 너무 짧음 (최소 8자)
            .role(UserRole.CITIZEN)
            .build();

    // When & Then
    mockMvc
        .perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
        .andDo(print())
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation Failed"))
        .andExpect(jsonPath("$.fieldErrors").exists())
        .andExpect(jsonPath("$.fieldErrors.systemId").exists())
        .andExpect(jsonPath("$.fieldErrors.phone").exists())
        .andExpect(jsonPath("$.fieldErrors.password").exists());
  }

  @Test
  @DisplayName("사용자 목록 조회 API - 기본 호출")
  void getUsers_BasicCall() throws Exception {
    mockMvc
        .perform(get("/api/users").param("page", "0").param("size", "10"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.users").isArray())
        .andExpect(jsonPath("$.currentPage").exists())
        .andExpect(jsonPath("$.totalPages").exists())
        .andExpect(jsonPath("$.totalElements").exists());
  }

  @Test
  @DisplayName("사용자 조회 API - 존재하지 않는 ID")
  void getUser_NotFound() throws Exception {
    mockMvc
        .perform(get("/api/users/99999"))
        .andDo(print())
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("사용자를 찾을 수 없습니다. ID: 99999"));
  }

  @Test
  @DisplayName("시스템 ID 중복 확인 API - 기본 호출")
  void checkSystemIdDuplicate_BasicCall() throws Exception {
    mockMvc
        .perform(get("/api/users/check-system-id").param("systemId", "non_existing_user"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().string("false"));
  }

  @Test
  @DisplayName("전화번호 중복 확인 API - 기본 호출")
  void checkPhoneDuplicate_BasicCall() throws Exception {
    mockMvc
        .perform(get("/api/users/check-phone").param("phone", "01099999999"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().string("false"));
  }

  @Test
  @DisplayName("GlobalExceptionHandler - 일반 예외 처리")
  void globalExceptionHandling() throws Exception {
    // 존재하지 않는 사용자에 대한 상태 변경 시도
    mockMvc
        .perform(put("/api/users/99999/status").param("targetStatus", "ACTIVE"))
        .andDo(print())
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.timestamp").exists())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"))
        .andExpect(jsonPath("$.message").exists())
        .andExpect(jsonPath("$.path").exists());
  }
}
