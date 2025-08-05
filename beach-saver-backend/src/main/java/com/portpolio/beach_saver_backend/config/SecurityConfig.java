package com.portpolio.beach_saver_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 *
 * <p>Phase 1: 기본 PasswordEncoder 빈 설정 Phase 2: JWT 인증 시스템 구현 예정
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  /** 비밀번호 인코더 빈 등록 BCrypt 알고리즘을 사용하여 안전한 해시 생성 */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /** HTTP 보안 설정 Phase 1: 기본 설정 (모든 요청 허용) Phase 2: JWT 기반 인증/인가 구현 예정 */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        // CSRF 비활성화 (API 서버이므로)
        .csrf(csrf -> csrf.disable())

        // 세션 사용 안함 (JWT 사용 예정)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        // Phase 1: 모든 요청 허용 (개발 및 테스트용)
        // Phase 2: 역할 기반 접근 제어 구현 예정
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
        .build();
  }
}
