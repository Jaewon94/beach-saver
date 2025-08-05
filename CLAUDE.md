# Beach-Saver 프로젝트 가이드

Beach-Saver는 부산시를 위한 해양 폐기물 관리 플랫폼입니다.

## 🏗️ 프로젝트 구조

### 백엔드 (활성)
```
beach-saver-backend/    # 메인 백엔드 (Spring Boot 3.5.0, Java 17)
├── src/main/java/com/portpolio/beach_saver_backend/
│   ├── domain/        # 도메인 엔티티 (User, Organization, Report 등)
│   ├── domain/enums/  # 열거형 (UserRole, UserStatus 등)
│   └── domain/common/ # 공통 기본 클래스 (BaseEntity)
├── src/main/resources/
│   ├── application.yml           # 설정 파일
│   └── db/migration/V1__init.sql # 데이터베이스 초기 스키마
├── build.gradle      # 의존성 및 빌드 설정
└── docker-compose.yml # MySQL 8.0 컨테이너
```

### 백엔드 (레거시)
```
backend/  # 이전 구현체 (com.boogiOnAndOn 패키지)
```

## 🛠️ 개발 환경 설정

### 1. 필수 요구사항
- Java 17
- Gradle 8.8
- MySQL 8.0
- Docker & Docker Compose

### 2. 데이터베이스 시작
```bash
cd beach-saver-backend
docker-compose up -d  # MySQL 컨테이너 실행
```

### 3. 환경 변수 설정
```bash
cp .env.template .env  # 환경 변수 파일 생성
# .env 파일을 편집하여 필요한 값들 설정
```

### 4. 애플리케이션 실행
```bash
./gradlew bootRun     # Spring Boot 애플리케이션 실행
./gradlew test        # 테스트 실행
./gradlew spotlessApply  # 코드 포맷팅 적용
```

## 🎯 핵심 아키텍처

### 사용자 역할 체계 (RBAC)
```
플랫폼 관리자 (PLATFORM_ADMIN)
├── 시/도 관리자 (CITY_ADMIN)
│   └── 구/군 관리자 (DISTRICT_ADMIN)
│       ├── 조사자 (INVESTIGATOR)    # 해변 쓰레기 조사
│       ├── 청소자 (CLEANER)         # 해변 청소 작업
│       ├── 수거자 (COLLECTOR)       # 쓰레기 수거 작업
│       └── 시민 (CITIZEN)          # 자원봉사자
```

### 워크플로우
1. **조사자**: 해변 쓰레기 현황 조사 → 조사 보고서 작성
2. **청소자**: 조사 보고서 기반 청소 작업 → 청소 보고서 작성  
3. **수거자**: 임시 집하장에서 쓰레기 수거 → 수거 완료 처리

### 주요 엔티티
- **User**: 사용자 정보 (역할, 조직, 상태 관리)
- **Organization**: 조직 구조 (시/도/구/군 계층)
- **Report**: 보고서 (조사/청소/수거 요청)
- **Beach**: 해변 정보 (위치, 관할 조직)
- **CollectionDepot**: 임시 집하장 (수거 대기/완료 상태)

## 🔧 기술 스택

### 백엔드
- **Framework**: Spring Boot 3.5.0
- **Language**: Java 17
- **Database**: MySQL 8.0 + Flyway (마이그레이션)
- **ORM**: JPA/Hibernate + QueryDSL
- **Security**: JWT 토큰 기반 인증
- **Build**: Gradle 8.8
- **Code Quality**: Spotless, Checkstyle, Husky, lint-staged

### 프론트엔드 (계획)
- **Mobile**: React Native (현장 작업자용)
- **Web**: Next.js (관리자 대시보드)

### 인프라
- **Container**: Docker, Docker Compose v2 (services 형식)
- **Environment**: .env 기반 환경 변수 관리
- **Migration**: Flyway DB 마이그레이션

## 📊 데이터베이스 설계

### 핵심 특징
- **CHECK 제약조건**: ENUM 값을 DB 레벨에서 검증
- **논리 삭제**: deleted_at 컬럼으로 소프트 딜리트 지원
- **감사 추적**: BaseEntity의 created_at/updated_at/created_by/updated_by
- **계층 구조**: Organization의 parent_id로 조직 계층 표현
- **상태 관리**: 각 엔티티별 status 필드로 생명주기 관리

### 주요 테이블
```sql
-- 사용자 (role: PLATFORM_ADMIN, CITY_ADMIN, DISTRICT_ADMIN, INVESTIGATOR, CLEANER, COLLECTOR, CITIZEN)
user (id, system_id, nickname, phone, password, role, org_id, status, deleted_at)

-- 조직 계층 (type: Platform/City/District)  
organization (id, name, type, parent_id)

-- 보고서 (type: INVESTIGATION, CLEANING, COLLECTION_REQUEST)
report (id, type, user_id, team_id, status, gps_lat, gps_lng, content)

-- 임시 집하장 (status: WAITING, COMPLETED)
collection_depot (id, report_id, status, collector_id, collection_completed_at)
```

## 🚀 개발 현황

### 완료된 작업
✅ 프로젝트 초기 구조 설정  
✅ 개발 환경 구축 (Docker, 환경변수)  
✅ 코드 품질 도구 설정 (Spotless, Checkstyle, Husky)  
✅ 데이터베이스 스키마 설계  
✅ JWT 토큰 처리 기초 구현  
✅ 도메인 엔티티 모델링 (User, Organization 등)  
✅ 테스트 환경 분리  

### 진행 중인 작업
🔄 도메인 엔티티 구현 완성  
🔄 Repository 계층 구현  
🔄 Service 계층 구현  

## 🎯 우선순위 개발 계획

Sequential Thinking 분석을 통한 체계적 개발 로드맵입니다.

### 📊 우선순위 매트릭스
**높은 비즈니스 임팩트 + 기술적 실현 가능성** 기준으로 단계적 접근

### 🚀 Phase 1: 기반 구축 (1-2주)
**즉시 착수 가능한 핵심 기반 작업**

1. **UserRepository 완성**
   - QueryDSL 설정 활용한 커스텀 쿼리 구현
   - 복잡한 사용자 검색 로직 (역할별, 조직별, 상태별)
   - 페이징 및 정렬 지원

2. **UserService 기본 로직**  
   - CRUD + 역할별 비즈니스 규칙 구현
   - 사용자 상태 전이 로직 (ACTIVE/SUSPENDED/WITHDRAWN)
   - 입력 데이터 검증 및 예외 처리

3. **기본 User CRUD API**
   - RESTful 컨트롤러 구현
   - 입력 검증 (Bean Validation)
   - 예외 처리 및 응답 표준화

### 🔐 Phase 2: 인증/인가 시스템 (2-3주)
**모든 API의 보안 기반**

4. **JWT 인증 시스템 완성**
   - 토큰 생성/검증 로직 완성
   - Refresh Token 메커니즘
   - Security Configuration 설정

5. **역할 기반 접근 제어**
   - 7개 역할 권한 체계 구현
   - Method-level Security 설정
   - 계층적 권한 검증 (Platform > City > District)

6. **로그인 API**
   - 휴대폰 번호 + 인증번호 방식
   - 다중 역할 계정 선택 기능
   - 보안 로그 및 감사 추적

### 🏢 Phase 3: 조직 관리 (3-4주)  
**사용자 그룹핑 및 계층 구조**

7. **Organization/Team 관리**
   - 계층 구조 CRUD API
   - 사용자-조직 매핑 관리
   - 팀 구성 및 팀장 지정 로직

8. **파일 업로드 시스템**
   - S3 연동 설정
   - 이미지 업로드/다운로드 API
   - 파일 메타데이터 관리
   - 이미지 리사이징/압축

### 📋 Phase 4: 핵심 워크플로우 (5-6주)
**조사→청소→수거 비즈니스 로직**

9. **Report 시스템 MVP**
   - 기본 보고서 CRUD API
   - 보고서 타입별 전용 엔드포인트
   - 이미지 첨부 기능 연동

10. **워크플로우 로직**
    - 상태 전이 관리 (DRAFT→SUBMITTED→APPROVED)
    - 보고서 간 연결 관계 (조사→청소→수거)
    - 집하장 상태 관리 (WAITING→COMPLETED)

### ⏳ Phase 5: 고도화 (7주차 이후)
**고급 기능 및 사용자 경험 개선**

- **복잡한 사용자 승인 플로우**: 시민 자가가입→승인→역할전환
- **통계/대시보드 API**: 기간별/지역별 통계, 실적 분석
- **알림 시스템**: Push/SMS/Email 다채널 알림
- **프론트엔드 개발**: React Native(모바일) + Next.js(웹)

### 🎯 현재 진행 상황

#### ✅ 완료된 작업
- 프로젝트 구조 설정 (Spring Boot 3.5.0, Java 17)
- 데이터베이스 스키마 설계 (V1__init.sql)  
- 도메인 엔티티 모델링 (User, UserRole 등)
- 개발 환경 구축 (Docker, 환경변수)
- 코드 품질 도구 설정 (Spotless, Checkstyle, Husky)
- JWT 토큰 처리 기초 구현
- QueryDSL 설정 (JPAQueryFactory 빈 추가)

#### 🔄 진행 중인 작업  
- Phase 1 착수 준비: UserRepository/Service/Controller 구현

#### ⏳ 다음 목표
- 1-2주 내 Phase 1 완료 (사용자 관리 기반 구축)
- 3-4주 내 Phase 2 완료 (인증/인가 시스템)

### 📈 개발 전략의 핵심 장점

✅ **점진적 가치 제공**: 매주 동작하는 기능 증가  
✅ **기술적 리스크 분산**: 복잡한 기능을 단계적 구현  
✅ **독립적 테스트**: 각 단계별 검증 가능  
✅ **조기 피드백**: 비즈니스 요구사항 검증 기회  

## 📝 주요 문서

### 기획 문서
- `docs/README.md`: 프로젝트 전체 개요
- `docs/1-기획/`: 요구사항, 유스케이스, 기능명세
- `docs/2-설계/`: 시스템 아키텍처, DB 설계, API 명세
- `docs/3-운영/`: 배포, 모니터링 계획

### 개발 문서  
- `beach-saver-backend/개발순서.md`: 개발 이력 및 Git 커밋 로그
- `beach-saver-backend/README.md`: 백엔드 상세 개발 가이드

## 🔍 코드 품질 및 규칙

### 포맷팅
```bash
./gradlew spotlessCheck  # 코드 스타일 검사
./gradlew spotlessApply  # 코드 포맷팅 적용  
```

### Git 훅
- **pre-commit**: Husky + lint-staged로 커밋 전 자동 포맷팅
- **commit-msg**: 커밋 메시지 규칙 검증

### 네이밍 규칙
- **Package**: com.portpolio.beach_saver_backend
- **Entity**: User, Organization, Report (Pascal Case)
- **Enum**: UserRole, UserStatus (Pascal Case)  
- **DB Table**: user, organization, report (snake_case)
- **DB Column**: user_id, created_at (snake_case)

## 💡 개발 팁

### 자주 사용하는 명령어
```bash
# 개발 환경 전체 재시작
docker compose down && docker compose up -d
./gradlew clean bootRun

# 테스트 실행
./gradlew test

# DB 마이그레이션 확인
# (애플리케이션 실행 시 Flyway가 자동으로 V1__init.sql 실행)

# 코드 품질 검사
./gradlew spotlessCheck checkstyleMain checkstyleTest
```

### Docker Compose v2 형식 사용
이 프로젝트는 최신 Docker Compose v2 형식을 사용합니다:
```yaml
services:  # v2 형식 (version 명시하지 않음)
  mysql:
    image: mysql:8.0
    container_name: beachsaver-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: beachsaver_dev
      MYSQL_DATABASE: beachsaver_dev
      MYSQL_USER: beachsaver_developer
      MYSQL_PASSWORD: beachsaver_developer
      TZ: Asia/Seoul
    ports:
      - '3306:3306'
    volumes:
      - ./mysql-data:/var/lib/mysql
      - ./mysql-init.d:/docker-entrypoint-initdb.d
    env_file:
      - .env.dev
```

### 중요한 설정 파일
- `.env`: 환경 변수 (DB 접속 정보 등)
- `application.yml`: Spring Boot 설정
- `docker-compose.yml`: MySQL 컨테이너 설정
- `build.gradle`: 의존성 및 빌드 설정

### 개발 시 주의사항
1. **이중 백엔드**: `backend/`(레거시)와 `beach-saver-backend/`(활성) 구분
2. **환경 변수**: .env 파일은 Git에 커밋하지 않음 (.env.template 참고)
3. **DB 스키마**: Flyway 마이그레이션 파일로만 수정 (V1__init.sql)
4. **코드 스타일**: 커밋 전 자동으로 Spotless 포맷팅 적용됨
5. **Enum 동기화**: Java Enum과 DB CHECK 제약조건 값이 일치해야 함

## 🤖 Claude Code MCP 서버 설정

사용자가 전역으로 적용한 MCP 서버들 (/Users/jaewon/.claude/settings.json):

- **puppeteer**: 브라우저 자동화 및 스크린샷
- **sequential-thinking**: 복잡한 다단계 추론 분석
- **github**: GitHub 리포지토리 관리 (PAT 토큰 구성됨)
- **filesystem**: 파일 시스템 접근 (/Users/jaewon 루트)
- **brave-search**: 웹 검색 기능 (API 키 구성됨)
- **mcp-installer**: MCP 서버 설치 관리
- **figma**: Figma 디자인 파일 연동 (API 키 구성됨)  
- **upstash-context-7-mcp**: 컨텍스트 검색 및 문서 조회 (HTTP 방식)

### MCP 활용 가이드

1. **개발 작업**: sequential-thinking으로 복잡한 분석, github로 코드 관리
2. **UI/UX**: figma로 디자인 파일 연동, puppeteer로 UI 테스트
3. **문서화**: upstash-context-7으로 라이브러리 문서 조회
4. **검색**: brave-search로 기술 정보 검색
5. **파일 관리**: filesystem으로 프로젝트 파일 접근

### Beach-Saver 프로젝트별 MCP 활용 방안

#### 1. Sequential Thinking 활용
- 시스템 전체 아키텍처 체계적 분석
- 사용자 역할 체계(RBAC) 복잡성 분석  
- 데이터베이스 스키마 최적화 전략 수립
- 조사→청소→수거 워크플로우 개선 방안 도출

#### 2. GitHub 활용
- 코드 리뷰 및 Pull Request 관리
- 이슈 트래킹 및 프로젝트 관리
- 릴리스 노트 자동 생성
- 개발 워크플로우 자동화

#### 3. Figma 활용
- 현장 작업자용 모바일 앱 UI 디자인 검토
- 관리자 대시보드 레이아웃 및 컴포넌트 설계
- 디자인 시스템 일관성 검증
- 접근성(WCAG) 가이드라인 준수 확인

#### 4. Puppeteer 활용
- E2E 테스트 자동화
- UI 컴포넌트 시각적 회귀 테스트
- 성능 모니터링 및 스크린샷 비교
- 자동화된 QA 프로세스

#### 5. Brave Search 활용
- Spring Boot 3.5.0 최신 기능 및 보안 업데이트 정보
- React Native 최신 동향 및 성능 최적화 기법
- 해양 폐기물 관리 관련 최신 정책 및 기술 동향
- MySQL 8.0 성능 튜닝 및 모니터링 방법

### 🎯 사용자 커스텀 Sub-Agent들

전문 도메인별 11개 Sub-Agent가 `/Users/jaewon/.claude/agents/`에 설정되어 있습니다.

#### 핵심 설계 및 분석 에이전트

##### 1. 요구사항분석가
- 막연한 아이디어를 구체적 기능 명세서로 변환
- Beach-Saver의 복잡한 사용자 역할 체계 분석
- 조사→청소→수거 워크플로우 요구사항 명확화

##### 2. 시스템설계자  
- 요구사항 기반 시스템 아키텍처 설계
- Spring Boot 기반 확장 가능한 구조 설계
- 전국 확장 고려한 조직 계층 구조 설계

##### 3. 데이터베이스설계자
- 기능 명세 기반 데이터베이스 스키마 설계
- Beach-Saver의 복잡한 보고서 관계 최적화
- MySQL 8.0 + Flyway 마이그레이션 전략

#### 개발 및 구현 에이전트

##### 4. API설계자
- RESTful API 설계 및 OpenAPI 명세 생성
- 역할별 권한 체계 API 보안 설계
- 모바일/웹 클라이언트 최적화 API 구조

##### 5. 컴포넌트설계자
- 재사용 가능한 UI 컴포넌트 설계
- React Native(모바일) + Next.js(웹) 컴포넌트 분리
- 접근성(WCAG) 준수 컴포넌트 아키텍처

##### 6. UX디자이너
- 사용자 중심 디자인 및 와이어프레임 생성
- 현장 작업자와 관리자의 서로 다른 UX 요구사항 설계
- 모바일 우선 반응형 디자인 시스템

#### 품질 및 운영 에이전트

##### 7. 테스트자동화엔지니어
- 단위/통합 테스트 자동화 전략
- 복잡한 워크플로우 E2E 테스트 시나리오
- CI/CD 파이프라인 테스트 통합

##### 8. 데브옵스배포엔지니어
- Docker 컨테이너화 및 CI/CD 파이프라인 구축
- AWS 기반 확장 가능한 인프라 설계
- 모니터링 및 로그 관리 시스템

##### 9. 시니어코드리뷰어
- 포괄적인 코드 품질 검토
- Spring Boot 보안 및 성능 최적화 리뷰
- 코드 품질 표준 및 모범 사례 검증

#### 전략 및 관리 에이전트

##### 10. 비즈니스아이디어검증가
- 4단계 필터 프레임워크로 아이디어 객관적 평가
- Beach-Saver의 시장 생존 가능성 및 확장성 분석
- 해양 환경 관리 시장 경쟁력 검증

##### 11. 프로젝트매니저
- 복잡한 프로젝트의 다중 에이전트 작업 조율
- 개발 단계별 우선순위 관리 및 리소스 할당
- 품질 게이트 및 마일스톤 관리

### Sub-Agent 활용 전략

#### 개발 단계별 Sub-Agent 활용

**1. 기획/분석 단계**
```bash
# 요구사항분석가 → 시스템설계자 → 데이터베이스설계자
# 복잡한 요구사항을 체계적으로 분석하고 설계
```

**2. API/UI 설계 단계**  
```bash
# API설계자 → UX디자이너 → 컴포넌트설계자
# 백엔드 API와 프론트엔드 UI를 일관되게 설계
```

**3. 구현 단계**
```bash
# 시니어코드리뷰어 → 테스트자동화엔지니어
# 고품질 코드 구현과 테스트 자동화
```

**4. 배포/운영 단계**
```bash
# 데브옵스배포엔지니어 → 프로젝트매니저
# 안정적인 배포와 운영 관리
```

#### Beach-Saver 프로젝트 특화 활용

**복잡한 역할 체계 분석**: 요구사항분석가 + 시스템설계자  
**보고서 관계 최적화**: 데이터베이스설계자 + API설계자  
**모바일/웹 분리 설계**: UX디자이너 + 컴포넌트설계자  
**워크플로우 테스트**: 테스트자동화엔지니어 + 시니어코드리뷰어

## 📚 문서화 및 Notion 정리 가이드

### 🎯 문서화 철학
**"코드보다 문서가 먼저, 문서 없는 기능은 존재하지 않는다"**

이 프로젝트는 **문서화를 최우선**으로 하며, 모든 개발 과정에서 문서의 **즉시 생성과 지속적 최신화**를 원칙으로 합니다.

### 📋 문서화 우선순위 체계

#### 🔥 Tier 1: 필수 문서 (개발과 동시 작성)
```
1. API 명세서 (OpenAPI/Swagger)
2. 데이터베이스 스키마 문서
3. 비즈니스 로직 플로우차트
4. 사용자 역할 및 권한 매트릭스
5. 환경 설정 및 배포 가이드
```

#### ⚡ Tier 2: 실시간 업데이트 문서
```
1. 개발 진행 상황 (Phase별 체크리스트)
2. 코드 리뷰 및 이슈 트래킹
3. 테스트 커버리지 리포트
4. 성능 모니터링 결과
5. 장애 대응 및 해결 로그
```

#### 📊 Tier 3: 주기적 업데이트 문서
```
1. 시스템 아키텍처 다이어그램
2. 사용자 가이드 및 튜토리얼
3. 운영 매뉴얼 및 FAQ
4. 보안 감사 및 취약점 분석
5. 성능 벤치마크 및 최적화 방안
```

### 🗂️ Notion 워크스페이스 구조

Beach-Saver 프로젝트를 위한 **체계적인 Notion 정리 구조**:

#### 📁 메인 페이지 구조
```
🏖️ Beach-Saver 프로젝트
├── 📋 프로젝트 개요
│   ├── 🎯 비전 및 목표
│   ├── 👥 팀 구성 및 역할
│   ├── 📅 전체 일정 및 마일스톤
│   └── 🔗 주요 링크 모음
│
├── 🏗️ 기술 아키텍처  
│   ├── 🎨 시스템 설계도
│   ├── 🗄️ 데이터베이스 ERD
│   ├── 🔧 기술 스택 선정 이유
│   └── 🚀 배포 아키텍처
│
├── 📊 개발 현황 대시보드
│   ├── ✅ Phase별 진행 상황
│   ├── 🐞 이슈 트래킹 보드
│   ├── 📈 개발 속도 메트릭
│   └── 🔄 Sprint 회고
│
├── 📖 API 문서
│   ├── 🔐 인증/인가 API
│   ├── 👤 사용자 관리 API  
│   ├── 📋 보고서 관리 API
│   └── 🏢 조직 관리 API
│
├── 🧪 테스트 및 QA
│   ├── 🎯 테스트 시나리오
│   ├── 📊 커버리지 리포트
│   ├── 🚨 버그 리포트
│   └── ✨ QA 체크리스트
│
├── 🚀 배포 및 운영
│   ├── 🔧 환경 설정 가이드
│   ├── 📦 배포 프로세스
│   ├── 📊 모니터링 대시보드
│   └── 🆘 장애 대응 매뉴얼
│
└── 📚 지식 관리
    ├── 💡 기술 연구 노트
    ├── 🔍 트러블슈팅 가이드
    ├── 📋 코드 리뷰 가이드라인
    └── 🎓 학습 자료 모음
```

### 📝 실시간 문서화 워크플로우

#### 🔄 개발 → 문서화 동시 진행 프로세스

**1. 기능 개발 시작 전**
```markdown
[ ] Notion에 기능 명세서 작성
[ ] API 명세 초안 작성 (OpenAPI)
[ ] 데이터베이스 스키마 변경사항 문서화
[ ] 테스트 케이스 시나리오 작성
```

**2. 개발 진행 중**
```markdown
[ ] 코드 커밋마다 관련 문서 업데이트
[ ] Pull Request에 문서 변경사항 포함
[ ] 일일 스탠드업에서 문서 상태 공유
[ ] 블로커/이슈 발생 시 즉시 Notion에 기록
```

**3. 기능 완료 후**
```markdown
[ ] API 문서 최종 검토 및 업데이트
[ ] 사용자 가이드 업데이트
[ ] 테스트 결과 및 커버리지 업데이트
[ ] Notion 대시보드 상태 업데이트
```

### 🎯 Notion 페이지별 관리 지침

#### 📊 개발 현황 대시보드
- **실시간 업데이트**: 매일 오전 10시, 오후 6시
- **Phase 진행률**: Kanban 보드로 시각화
- **이슈 트래킹**: 우선순위별 색상 코딩
- **Sprint 목표**: 주간 단위 달성 지표

#### 📖 API 문서 관리
- **자동 동기화**: OpenAPI/Swagger와 Notion 연동
- **변경 이력**: 모든 API 변경사항 버전별 추적
- **예제 코드**: 각 API별 실제 요청/응답 예시
- **권한 매트릭스**: 역할별 API 접근 권한 테이블

#### 🧪 테스트 문서화
- **테스트 시나리오**: 사용자 스토리 기반 시나리오
- **커버리지 추적**: 코드 커버리지 변화 그래프
- **자동화 현황**: CI/CD 파이프라인 테스트 결과
- **성능 벤치마크**: API 응답시간 및 부하 테스트 결과

### 🚨 문서화 품질 관리

#### ✅ 문서화 체크리스트
**매 Sprint 종료 시 점검**

```markdown
문서 완성도 체크:
[ ] 모든 새 기능의 API 명세 완료
[ ] 데이터베이스 변경사항 반영 완료  
[ ] 사용자 가이드 업데이트 완료
[ ] 테스트 문서 최신화 완료
[ ] 배포 가이드 업데이트 완료

문서 품질 체크:  
[ ] 개발자가 아닌 사람도 이해 가능한 설명
[ ] 스크린샷 및 다이어그램 최신 상태
[ ] 예제 코드 실행 가능 상태
[ ] 링크 및 참조 정상 동작
[ ] 오타 및 문법 오류 제거
```

#### 🔍 문서 리뷰 프로세스
1. **자체 검토**: 작성자가 24시간 후 재검토
2. **동료 리뷰**: 다른 개발자의 가독성 검증
3. **사용자 테스트**: 실제 문서를 따라 작업해보기
4. **정기 감사**: 주 1회 전체 문서 일관성 검토

### 📱 Notion 템플릿 및 자동화

#### 🎨 자주 사용하는 템플릿

**1. 기능 개발 템플릿**
```markdown
## 🎯 기능 개요
- 기능명: 
- 담당자:
- 예상 일정:
- 우선순위:

## 📋 요구사항
- [ ] 비즈니스 요구사항
- [ ] 기술적 요구사항  
- [ ] 성능 요구사항

## 🔧 기술 설계
- API 엔드포인트:
- 데이터베이스 변경:
- 외부 의존성:

## ✅ 완료 기준
- [ ] 기능 구현 완료
- [ ] 테스트 작성 완료
- [ ] 문서 업데이트 완료
- [ ] 코드 리뷰 완료
```

**2. 이슈 트래킹 템플릿**
```markdown
## 🐞 이슈 정보
- 발견일: 
- 심각도: 🔴 Critical / 🟡 Major / 🟢 Minor
- 담당자:
- 예상 해결일:

## 📄 이슈 설명
- 현상:
- 재현 단계:
- 예상 결과 vs 실제 결과:

## 🔧 해결 방안
- 원인 분석:
- 해결 방법:
- 테스트 계획:

## 📚 학습 내용
- 근본 원인:
- 예방 방법:
- 관련 문서 업데이트:
```

### 🤖 자동화 및 연동

#### 🔗 도구 연동 설정
- **GitHub**: 커밋/PR과 Notion 페이지 자동 연결
- **Slack**: 중요 문서 업데이트 시 자동 알림
- **Jenkins/GitHub Actions**: 배포 시 문서 자동 업데이트
- **Swagger**: API 문서 자동 동기화

#### 📊 메트릭 대시보드
- **문서화 완성도**: 기능별 문서화 완료율
- **문서 활용도**: 페이지 조회수 및 활용 빈도
- **업데이트 주기**: 마지막 업데이트로부터 경과 시간
- **품질 지표**: 링크 깨짐, 오타 등 품질 이슈

### 🎯 문서화 성공 지표

#### 📈 정량적 지표
- **문돈업 완성도**: 모든 기능 ≥95% 문서화 완료
- **최신성**: 코드 변경 후 24시간 내 문서 업데이트
- **품질**: 월 1회 문서 품질 감사에서 ≥90점
- **활용도**: 개발팀 구성원 월 평균 ≥50회 문서 접근

#### 🏆 정성적 지표
- **자율성**: 새 팀원이 문서만으로 온보딩 가능
- **신뢰성**: 문서 내용과 실제 구현 간 불일치 제로
- **완성도**: 비개발자도 시스템 이해 가능
- **지속성**: 개발 완료 후에도 문서 유지 관리

---

> **💡 문서화 원칙**
> - **문서 없는 기능은 배포하지 않는다**
> - **코드가 변경되면 문서도 즉시 변경한다**  
> - **모든 의사결정 과정을 기록한다**
> - **미래의 나와 팀원을 위해 친절하게 작성한다**
