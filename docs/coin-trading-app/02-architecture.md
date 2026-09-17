# 2. 시스템 구조

전제: 제품 형태 **A (거래소 API 클라이언트)**, 이용자 소수, 거래소 1곳부터.

자체 거래소가 아니므로 핵심은 **시세 구독 → 주문 전달 → 상태 동기화**다.  
돈이 움직이는 곳은 거래소이고, 우리 시스템은 그 앞단이다.

## 2.1 전체 그림

```text
[Mobile / Web]
      |
      | HTTPS + 세션
      v
[API / BFF] ---- 초대·권한·감사로그 ---- [DB]
      |
      | 거래소 REST/WebSocket
      v
[Exchange Adapter]  <== 업비트 또는 바이낸스 등 한 곳
      |
      v
[거래소]

별도 경로:
시세 WebSocket → Market Data Hub → 클라이언트 푸시
알림 규칙 → Notification Worker → FCM / 이메일
```

소수 인원이면 위 상자를 **프로세스 하나 + 워커 하나 + DB 하나**로 붙여도 된다.  
논리 경계만 모듈로 나누고, 배포는 모노리스로 시작한다.

## 2.2 모듈 경계

| 모듈 | 책임 | 하지 않는 것 |
| --- | --- | --- |
| **Identity** | 초대, 로그인, 역할, 세션, 기기 등록 | 공개 회원가입 |
| **ExchangeAccount** | 거래소 연결, API 키 수명주기, 권한 검증(출금 키 거부) | 키를 로그/클라이언트에 노출 |
| **MarketData** | 티커·호가·캔들 구독, 짧은 TTL 캐시 | 자체 가격 산정 |
| **Trading** | 주문 생성/취소, 클라이언트 요청 → 거래소 요청 매핑, idempotency | 매칭, 레버리지 엔진 |
| **Portfolio** | 잔고·보유·평단 조회, 거래소 상태와 우리 캐시 동기화 | 자체 원장으로 잔고를 “진실”로 취급 |
| **Audit** | 누가 언제 어떤 주문을 냈는지 불변 로그 | 사용자 편집 가능 메모와 혼용 |
| **Notify** | 지정가 도달, 체결, 키 만료, 로그인 이상 | 마케팅 푸시 |
| **Admin** | 초대 발급, 사용자 정지, 연결 강제 해제 | 사용자 대신 출금 |

진실의 원천(source of truth):

- 잔고·미체결·체결 = **거래소**
- 초대·역할·알림 규칙·감사로그 = **우리 DB**
- 시세 = 거래소 스트림, 로컬 캐시는 수초 이내

## 2.3 권장 저장소 구조 (나중에 코드로 옮길 때)

```text
apps/
  web/                 # 관리·트레이딩 UI (소수면 웹만으로도 충분)
  mobile/              # 필요해지면 추가. 웹뷰 래퍼로 시작하지 말 것
services/
  api/                 # Identity, Trading, Portfolio, Admin
  worker/              # 시세 구독, 알림, 동기화 폴링
packages/
  exchange-<name>/     # 거래소 1곳 어댑터. 인터페이스는 좁게
  domain/              # Order, Balance, Invitation 등 순수 모델
infra/
  db/                  # 마이그레이션
  deploy/              # 단일 서버 또는 작은 PaaS
```

처음부터 `apps/mobile`과 멀티 거래소 패키지를 깔지 않는다.  
웹 MVP가 주문 한 사이클(조회→주문→체결 확인)을 통과한 뒤에 모바일을 연다.

## 2.4 데이터 모델 초안

구현하지 않고 관계만 고정한다.

- `users`: id, email, role, status, invited_by, created_at
- `invitations`: code, expires_at, consumed_by, consumed_at
- `exchange_connections`: user_id, exchange, key_id, permissions, ip_restricted, status
- `api_key_secrets`: connection_id, encrypted_payload, key_version  
  (별 테이블 또는 시크릿 매니저. 평문 금지)
- `orders`: id, user_id, client_order_id, exchange_order_id, symbol, side, type, status, requested_at
- `audit_events`: actor_id, action, payload_hash, ip, created_at
- `alert_rules`: user_id, symbol, condition, channel, enabled

`orders`는 거래소 주문의 **우리 쪽 그림자**다. 실패·지연·중복 요청을 추적하려고 둔다.  
잔고 테이블을 만들어 그 숫자를 믿기 시작하면 거래소와 어긋난다. 잔고는 조회 캐시 정도만 둔다.

## 2.5 핵심 흐름

### 초대 가입

1. admin이 이메일 또는 일회 코드 발급
2. 사용자 가입·로그인
3. 역할 부여 (기본 `trader` 또는 `viewer`)
4. allowlist 밖 요청은 전부 거절

### 거래소 연결

1. 사용자가 API 키/시크릿 입력 (출금 권한 있으면 거부)
2. 서버가 거래소에 잔고 조회로 키 유효성 확인
3. 시크릿은 암호화 저장 또는 기기 보안저장소 (결정 1.2에 따름)
4. 연결 이벤트를 audit에 기록

### 주문

1. 클라이언트가 `client_order_id`와 함께 주문 요청
2. API가 권한·심볼·최소 수량 검증
3. 동일 `client_order_id`면 재전송해도 주문이 두 번 나가지 않게 함
4. 어댑터가 거래소에 전달
5. 거래소 id를 저장하고, 미체결은 폴링 또는 사용자 소켓으로 동기화
6. 체결과 에러를 알림

### 시세

- 거래소 공개 스트림을 서버가 구독하고, 로그인한 소수 클라이언트에만 중계
- 소수 인원이면 클라이언트가 공개 시세 스트림을 직접 구독해도 된다. 주문만 우리 API를 통하게 하는 구성이 더 단순하다.

## 2.6 보안 최소선

소수 앱이라도 자산 접근이라서 이 목록은 기능보다 먼저 지킨다.

- 초대제. 공개 가입 없음
- API 키: 출금 권한 금지, IP 화이트리스트, 회전(rotation) 가능
- 시크릿: 앱 소스, 로그, 클라이언트 스토리지 평문 저장 금지
- 모든 주문·연결·권한 변경은 audit log
- 관리자라도 다른 사용자 키 평문을 조회하지 못함
- 출금, 내부 전송, 지갑 생성 UI 없음
- 서버 비밀키·DB는 거래소 키와 분리된 권한

키를 **서버에 둘지 기기에 둘지**:

| 방식 | 장점 | 단점 |
| --- | --- | --- |
| 서버 보관 | 웹/모바일 공유, 알림·자동 재시도 쉬움 | 서버 침해 = 전원 자산 위험 |
| 기기 보관 | 서버가 키를 모으지 않음 | 기기 분실, 멀티 디바이스, 서버 대행 주문 불가 |

소수·멀티 디바이스·알림 자동화가 필요하면 서버 보관 + 강한 암호화를 기본으로 검토한다.  
“내 폰에서만 주문”이면 기기 보관이 더 맞다. 이 선택은 아키텍처 분기점이므로 구현 전에 고른다.

## 2.7 인프라 (소수 규모)

- 단일 리전, 단일 API 프로세스, 단일 Postgres
- Redis는 시세 팬아웃·레이트 리밋이 필요해지기 전에는 넣지 않아도 됨
- 거래소 웹소켓은 워커 1개가 구독
- 백업: DB 스냅샷 + 시크릿 매니저
- 관측: 주문 성공/실패율, 거래소 지연, 인증 실패. 시세 차트 모니터링은 나중

## 2.8 Golfpang 저장소와의 관계

현재 앱은 `m.golfpang.com`을 여는 Android WebView 래퍼다.  
코인 거래 앱의 기반 코드로 쓰지 않는다.

- 패키지·키스토어·FCM 설정이 골프팡 제품에 묶여 있다
- WebView로 거래소 API 키를 다루면 탈취 면이 넓다
- 거래 도메인은 시세 스트림·idempotent 주문 등 다른 실패 모드를 가진다

결정이 끝나면 **새 저장소**에서 웹 MVP부터 시작한다.
