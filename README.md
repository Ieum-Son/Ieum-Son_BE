# Ieum-Son_BE

이음손 수어 학습 앱의 백엔드다. 회원가입과 로그인, 오늘의 학습, 학습 로드맵, 스트릭, 금조각, 랭킹, 마이페이지를 제공한다.

단어 카메라 채점은 이 서버가 하지 않는다. 오늘 학습 조회와 세션 티켓 발급만 담당하고, 좌표 채점은 별도 AI 서버의 웹소켓에서 처리한다. 흐름은 [docs/fe-camera-attempt.md](docs/fe-camera-attempt.md)를 본다.

## 기술 스택

- Java 21, Spring Boot 4.0.6, Gradle
- Spring Security, JWT
- MySQL, Spring Data JPA
- Redis
- AWS S3, Firebase FCM
- SpringDoc OpenAPI

기본 포트는 `8080`이다. Swagger UI는 `http://localhost:8080/swagger-ui.html`이다. `prod` 프로파일에서는 API 문서가 꺼진다.

## 도메인

| 패키지 | 역할 |
|---|---|
| `domain/auth` | 이메일 인증, 회원가입, 로그인, 토큰 재발급, 로그아웃, 탈퇴 |
| `domain/member` | 프로필, 이름, 설정, 프로필 이미지 |
| `domain/study` | 챕터/레슨, 오늘 학습, 문장 채점, 학습 마무리 |
| `domain/progress` | 스트릭, 달력, 금조각, 랭킹, 즐겨찾기 |
| `infrastructure` | S3 업로드, AI 세션 티켓, 단어 채점 기록 |

인증이 필요한 API는 `Authorization: Bearer {accessToken}`을 사용한다. 공개 경로는 이메일 인증, 회원가입, 로그인, 토큰 재발급, Swagger다.

## 로컬 실행

Java 21과 Docker가 필요하다.

```bash
docker compose up -d
./gradlew bootRun
```

`docker-compose.yml`은 MySQL 8과 Redis 7을 띄운다. `DB_PASSWORD`, `DB_NAME`을 환경 변수로 넣어야 한다.

테스트:

```bash
./gradlew test
```

테스트는 H2를 쓴다. 설정은 `src/test/resources/application-test.yml`에 있다.

로컬 DB 접속 보정은 `application-local.yml`에 있다.

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

## 환경 변수

| 변수 | 설명 | 기본값 |
|---|---|---|
| `DB_HOST` | MySQL 호스트 | |
| `DB_PORT` | MySQL 포트 | `3306` |
| `DB_NAME` | 데이터베이스 이름 | |
| `DB_USERNAME` | DB 사용자 | |
| `DB_PASSWORD` | DB 비밀번호 | |
| `DDL_AUTO` | Hibernate ddl-auto | `validate` |
| `REDIS_HOST` | Redis 호스트 | `localhost` |
| `REDIS_PORT` | Redis 포트 | `6379` |
| `REDIS_PASSWORD` | Redis 비밀번호 | 없음 |
| `JWT_SECRET` | 액세스/리프레시 토큰 서명 키 | |
| `TICKET_SECRET` | AI 세션 티켓 서명 키 | |
| `AI_SERVER_URL` | AI 서버 주소 | `http://localhost:8000` |
| `SPRING_MAIL_USERNAME` | 인증 메일 계정 | |
| `SPRING_MAIL_PASSWORD` | 인증 메일 비밀번호 | |
| `AWS_S3_BUCKET` | 프로필 이미지 버킷 | |
| `AWS_REGION` | S3 리전 | `ap-northeast-2` |
| `FCM_CREDENTIALS_PATH` | Firebase 서비스 계정 파일 | `firebase-service-account.json` |
| `FRONT_URL` | CORS 허용 출처 | `http://localhost:3000` |
| `SERVER_PORT` | 서버 포트 | `8080` |

## API

요청과 응답 예시는 Swagger를 본다. 카메라 채점 순서와 소켓 프레임은 `docs/`에 있다.

| 메서드 | 경로 | 설명 |
|---|---|---|
| POST | `/api/auth/verify` | 이메일 인증 코드 발송 |
| POST | `/api/auth/code` | 인증 코드 확인 |
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 |
| POST | `/api/auth/refresh` | 토큰 재발급 |
| POST | `/api/auth/logout` | 로그아웃 |
| DELETE | `/api/auth/account` | 회원 탈퇴 |
| GET | `/api/members/me` | 내 정보 |
| PATCH | `/api/members/me/rename` | 이름 변경 |
| GET, PATCH | `/api/members/me/settings` | 설정 조회/변경 |
| PATCH | `/api/members/me/profile` | 프로필 이미지 변경 |
| GET | `/api/study/chapters` | 학습 로드맵 |
| GET | `/api/study/lessons/{lessonId}` | 레슨 단어 |
| GET | `/api/progress/daily` | 오늘 학습과 세션 티켓 |
| POST | `/api/progress/sentences/{sentenceId}/answers` | 문장 빈칸 채점 |
| POST | `/api/progress/complete` | 학습 마무리 |
| GET | `/api/streak` | 주간 스트릭 |
| POST | `/api/streak/recover` | 스트릭 회복 |
| GET | `/api/streak/calendar` | 월별 학습 달력 |
| GET | `/api/streak/gold` | 금조각 내역 |
| GET | `/api/ranking` | 금조각 랭킹 |
| GET | `/api/favorites` | 즐겨찾기 목록 |
| POST, DELETE | `/api/favorites/{wordId}` | 즐겨찾기 추가/해제 |
| POST | `/internal/words/{wordId}/attempts` | AI 서버의 단어 통과 기록 |

## 문서

- [수어 카메라 채점](docs/fe-camera-attempt.md)
- [웹소켓 프레임과 에러](docs/ws-frames-and-errors.md)
