cqrs auction member 적용해보기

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


🚀 CQRS + Redis 캐시 무효화 구조

명령(Command) 과 조회(Query) 를 분리한 CQRS 패턴에
Redis 캐시 무효화(Event 기반) 를 결합하여,
조회 성능을 높이면서도 데이터 정합성을 유지하는 구조입니다
