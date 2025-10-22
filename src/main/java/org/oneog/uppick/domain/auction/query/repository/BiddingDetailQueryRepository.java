package org.oneog.uppick.domain.auction.query.repository;

import static org.oneog.uppick.domain.auction.entity.QBiddingDetail.*;

import java.util.List;
import java.util.Optional;

import org.oneog.uppick.domain.auction.entity.BiddingDetail;
import org.springframework.stereotype.Repository;

import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BiddingDetailQueryRepository {

	private final JPAQueryFactory jpaQueryFactory;

	/**
	 * 해당 경매에 입찰한 모든 사용자 ID 조회 (중복 제거)
	 */
	public List<Long> findDistinctBidderIdsByAuctionId(Long auctionId) {
		return jpaQueryFactory
			.select(biddingDetail.memberId).distinct()
			.from(biddingDetail)
			.where(biddingDetail.auctionId.eq(auctionId))
			.fetch();
	}

	/**
	 * 현재 경매의 최고 입찰자 ID 조회
	 */
	public Optional<Long> findTopBidderIdByAuctionId(Long auctionId) {
		Long bidderId = jpaQueryFactory
			.select(biddingDetail.memberId)
			.from(biddingDetail)
			.where(biddingDetail.auctionId.eq(auctionId))
			.orderBy(biddingDetail.bidPrice.desc())
			.limit(1)
			.fetchOne();

		return Optional.ofNullable(bidderId);
	}

	/**
	 * 경매의 최고 입찰 내역 조회 (BiddingDetail 전체 객체)
	 */
	public Optional<BiddingDetail> findTopByAuctionIdOrderByBidPriceDesc(Long auctionId) {
		BiddingDetail topBidding = jpaQueryFactory
			.selectFrom(biddingDetail)
			.where(biddingDetail.auctionId.eq(auctionId))
			.orderBy(biddingDetail.bidPrice.desc())
			.limit(1)
			.fetchOne();

		return Optional.ofNullable(topBidding);
	}
}
