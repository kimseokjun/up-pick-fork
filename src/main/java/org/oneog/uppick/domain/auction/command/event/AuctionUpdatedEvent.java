package org.oneog.uppick.domain.auction.command.event;

/**
 * 경매 데이터 변경 시 (입찰, 낙찰 등) 조회 모델 또는 캐시를 갱신하기 위한 이벤트
 */
public record AuctionUpdatedEvent(Long auctionId) {
}
