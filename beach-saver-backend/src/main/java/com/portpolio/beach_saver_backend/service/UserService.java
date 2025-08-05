package com.portpolio.beach_saver_backend.service;

import com.portpolio.beach_saver_backend.domain.User;
import com.portpolio.beach_saver_backend.domain.enums.UserRole;
import com.portpolio.beach_saver_backend.domain.enums.UserStatus;
import com.portpolio.beach_saver_backend.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 사용자 관리 서비스 - 사용자 CRUD 작업 - 역할별 비즈니스 규칙 적용 - 상태 전이 관리 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * 사용자 생성
   *
   * @param user 생성할 사용자 정보
   * @return 생성된 사용자
   */
  @Transactional
  public User createUser(User user) {
    log.info("Creating user with systemId: {}", user.getSystemId());

    // 비밀번호 암호화
    User userToSave =
        User.builder()
            .systemId(user.getSystemId())
            .nickname(user.getNickname())
            .phone(user.getPhone())
            .password(passwordEncoder.encode(user.getPassword()))
            .role(user.getRole())
            .organization(user.getOrganization())
            .status(UserStatus.ACTIVE)
            .build();

    User savedUser = userRepository.save(userToSave);
    log.info("Successfully created user with ID: {}", savedUser.getId());

    return savedUser;
  }

  /**
   * 사용자 ID로 조회
   *
   * @param id 사용자 ID
   * @return 사용자 정보
   */
  public Optional<User> findById(Long id) {
    log.debug("Finding user by ID: {}", id);
    return userRepository.findById(id);
  }

  /**
   * SystemId로 사용자 조회
   *
   * @param systemId 시스템 ID
   * @return 사용자 정보
   */
  public Optional<User> findBySystemId(String systemId) {
    log.debug("Finding user by systemId: {}", systemId);
    return userRepository.findAll().stream()
        .filter(user -> user.getSystemId().equals(systemId))
        .findFirst();
  }

  /**
   * 전화번호로 사용자 조회
   *
   * @param phone 전화번호
   * @return 사용자 정보
   */
  public Optional<User> findByPhone(String phone) {
    log.debug("Finding user by phone: {}", phone);
    return userRepository.findAll().stream()
        .filter(user -> phone.equals(user.getPhone()))
        .findFirst();
  }

  /**
   * 모든 사용자 조회 (페이징)
   *
   * @param pageable 페이징 정보
   * @return 사용자 목록
   */
  public Page<User> findAll(Pageable pageable) {
    log.debug("Finding all users with pagination");
    return userRepository.findAll(pageable);
  }

  /**
   * 키워드, 역할, 상태로 사용자 검색
   *
   * @param keyword 검색 키워드 (nickname, systemId)
   * @param role 역할
   * @param status 상태
   * @return 검색된 사용자 목록
   */
  public List<User> searchUsers(String keyword, String role, String status) {
    log.debug("Searching users with keyword: {}, role: {}, status: {}", keyword, role, status);
    return userRepository.searchUsers(keyword, role, status);
  }

  /**
   * 특정 역할의 사용자 목록 조회
   *
   * @param role 사용자 역할
   * @return 해당 역할의 사용자 목록
   */
  public List<User> findByRole(UserRole role) {
    log.debug("Finding users by role: {}", role);
    return userRepository.findAll().stream().filter(user -> user.getRole() == role).toList();
  }

  /**
   * 사용자 정보 수정
   *
   * @param id 사용자 ID
   * @param updatedUser 수정할 사용자 정보
   * @return 수정된 사용자
   */
  @Transactional
  public User updateUser(Long id, User updatedUser) {
    log.info("Updating user with ID: {}", id);

    User existingUser =
        userRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

    // 수정 가능한 필드만 업데이트
    User userToUpdate =
        User.builder()
            .id(existingUser.getId())
            .systemId(existingUser.getSystemId()) // systemId는 변경 불가
            .nickname(
                updatedUser.getNickname() != null
                    ? updatedUser.getNickname()
                    : existingUser.getNickname())
            .phone(
                updatedUser.getPhone() != null ? updatedUser.getPhone() : existingUser.getPhone())
            .password(
                updatedUser.getPassword() != null
                    ? passwordEncoder.encode(updatedUser.getPassword())
                    : existingUser.getPassword())
            .role(updatedUser.getRole() != null ? updatedUser.getRole() : existingUser.getRole())
            .organization(
                updatedUser.getOrganization() != null
                    ? updatedUser.getOrganization()
                    : existingUser.getOrganization())
            .status(existingUser.getStatus()) // 상태는 별도 메서드로 변경
            .deletedAt(existingUser.getDeletedAt())
            .build();

    User savedUser = userRepository.save(userToUpdate);
    log.info("Successfully updated user with ID: {}", savedUser.getId());

    return savedUser;
  }

  /**
   * 사용자 정지
   *
   * @param id 사용자 ID
   * @return 정지된 사용자
   */
  @Transactional
  public User suspendUser(Long id) {
    log.info("Suspending user with ID: {}", id);

    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

    if (user.getStatus() == UserStatus.WITHDRAWN) {
      throw new IllegalStateException("Cannot suspend withdrawn user");
    }

    user.suspend();
    User savedUser = userRepository.save(user);
    log.info("Successfully suspended user with ID: {}", savedUser.getId());

    return savedUser;
  }

  /**
   * 사용자 활성화
   *
   * @param id 사용자 ID
   * @return 활성화된 사용자
   */
  @Transactional
  public User activateUser(Long id) {
    log.info("Activating user with ID: {}", id);

    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

    if (user.getStatus() == UserStatus.WITHDRAWN) {
      throw new IllegalStateException("Cannot activate withdrawn user");
    }

    User activatedUser =
        User.builder()
            .id(user.getId())
            .systemId(user.getSystemId())
            .nickname(user.getNickname())
            .phone(user.getPhone())
            .password(user.getPassword())
            .role(user.getRole())
            .organization(user.getOrganization())
            .status(UserStatus.ACTIVE)
            .deletedAt(user.getDeletedAt())
            .build();

    User savedUser = userRepository.save(activatedUser);
    log.info("Successfully activated user with ID: {}", savedUser.getId());

    return savedUser;
  }

  /**
   * 사용자 탈퇴 (논리 삭제)
   *
   * @param id 사용자 ID
   * @return 탈퇴 처리된 사용자
   */
  @Transactional
  public User withdrawUser(Long id) {
    log.info("Withdrawing user with ID: {}", id);

    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

    if (user.getStatus() == UserStatus.WITHDRAWN) {
      throw new IllegalStateException("User is already withdrawn");
    }

    user.withdraw();
    User savedUser = userRepository.save(user);
    log.info("Successfully withdrew user with ID: {}", savedUser.getId());

    return savedUser;
  }

  /**
   * 사용자 영구 삭제 (물리 삭제)
   *
   * @param id 사용자 ID
   */
  @Transactional
  public void deleteUser(Long id) {
    log.warn("Permanently deleting user with ID: {}", id);

    if (!userRepository.existsById(id)) {
      throw new IllegalArgumentException("User not found with ID: " + id);
    }

    userRepository.deleteById(id);
    log.warn("Successfully deleted user with ID: {}", id);
  }

  /**
   * 비밀번호 검증
   *
   * @param rawPassword 원본 비밀번호
   * @param encodedPassword 암호화된 비밀번호
   * @return 일치 여부
   */
  public boolean verifyPassword(String rawPassword, String encodedPassword) {
    return passwordEncoder.matches(rawPassword, encodedPassword);
  }

  /**
   * 사용자 존재 여부 확인
   *
   * @param id 사용자 ID
   * @return 존재 여부
   */
  public boolean existsById(Long id) {
    return userRepository.existsById(id);
  }

  /**
   * SystemId 중복 확인
   *
   * @param systemId 시스템 ID
   * @return 중복 여부
   */
  public boolean existsBySystemId(String systemId) {
    return userRepository.findAll().stream().anyMatch(user -> user.getSystemId().equals(systemId));
  }

  /**
   * 전화번호 중복 확인
   *
   * @param phone 전화번호
   * @return 중복 여부
   */
  public boolean existsByPhone(String phone) {
    return userRepository.findAll().stream().anyMatch(user -> phone.equals(user.getPhone()));
  }
}
