package org.oneog.uppick.domain.auction.command.handler;

import org.oneog.uppick.domain.auction.command.event.AuctionUpdatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuctionEventHandler {

	private final RedisTemplate<String, Object> redisTemplate;

	@EventListener
	public void handleAuctionUpdated(AuctionUpdatedEvent event) {
		String cacheKey = "auction:" + event.auctionId();
		redisTemplate.delete(cacheKey); // 캐시 무효화
		log.info("🔄 캐시 무효화 완료: {}", cacheKey);
	}
}

