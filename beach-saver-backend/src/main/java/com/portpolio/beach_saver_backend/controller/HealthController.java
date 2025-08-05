package com.portpolio.beach_saver_backend.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 애플리케이션 상태 확인을 위한 Health Check 컨트롤러 */
@RestController
@RequestMapping("/api")
public class HealthController {

  /**
   * 애플리케이션 상태 확인 엔드포인트
   *
   * @return 애플리케이션 상태 정보
   */
  @GetMapping("/health")
  public ResponseEntity<Map<String, Object>> health() {
    Map<String, Object> healthInfo = new HashMap<>();
    healthInfo.put("status", "UP");
    healthInfo.put("timestamp", LocalDateTime.now());
    healthInfo.put("application", "Beach Saver Backend");
    healthInfo.put("version", "0.0.1-SNAPSHOT");

    return ResponseEntity.ok(healthInfo);
  }

  /**
   * 루트 경로 핸들러
   *
   * @return 애플리케이션 정보
   */
  @GetMapping("/")
  public ResponseEntity<Map<String, Object>> root() {
    Map<String, Object> appInfo = new HashMap<>();
    appInfo.put("name", "Beach Saver Backend API");
    appInfo.put("version", "0.0.1-SNAPSHOT");
    appInfo.put("description", "해변 정화 활동 관리 시스템 백엔드 API");
    appInfo.put("health", "/api/health");
    appInfo.put("docs", "/swagger-ui/index.html");

    return ResponseEntity.ok(appInfo);
  }
}
