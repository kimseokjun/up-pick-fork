package org.oneog.uppick.domain.member.command.event;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemberEventHandler {

	private final RedisTemplate<String, Object> redisTemplate;

	// 트랜잭션이 완전히 커밋된 이후에만 실행
	@org.springframework.transaction.event.TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleCreditCharged(MemberCreditChargedEvent event) {
		String cacheKey = "member:credit:" + event.memberId();

		// ✅ Redis 캐시 실제 삭제
		Boolean deleted = redisTemplate.delete(cacheKey);
		log.info("🔄 캐시 무효화 완료: {} (삭제 성공 여부: {})", cacheKey, deleted);

		// 알림 전송 (예시)
		log.info("📢 포인트 충전 알림 전송: memberId={}, credit={}", event.memberId(), event.updatedCredit());
	}
}
