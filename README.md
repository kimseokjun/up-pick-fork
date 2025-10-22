cqrs auction member 적용해보기
```
member
 ├── command
 │   ├── controller
 │   ├── service
 │   ├── event
 │   │   ├── MemberCreditChargedEvent.java
 │   │   └── MemberEventHandler.java
 │   └── repository
 └── query
     ├── controller
     ├── service
     └── repository
```

데이터 조회가 빈번한 회원 포인트(credit) 영역에서 읽기 부하를 줄이기 위해 Redis 캐시를 도입

단순 캐싱이 아니라, 데이터 변경 시 캐시를 자동 무효화하여 DB와 캐시의 정합성 보장

이를 위해 Spring Event + TransactionPhase.AFTER_COMMIT 을 사용해
트랜잭션 커밋 이후 Redis 캐시를 안전하게 삭제하도록 설계

 주요 동작 흐름  
1 Command: 포인트 충전 (쓰기 요청)  

2 Event: 캐시 무효화 (Redis 삭제)  

3 Query: 포인트 조회 (읽기 요청)

동작 시나리오 요약    
   
단계	구성 요소	역할	Redis 상태  
①	Command (충전)	DB에서 포인트 업데이트, 이벤트 발행	기존 캐시 존재   
②	Event Handler	Redis 캐시 삭제 (무효화)	❌ 삭제됨   
③	Query (조회)	캐시 미스 발생 → DB 조회 + Redis 갱신	✅ 최신 데이터 저장  
