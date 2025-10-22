package org.oneog.uppick.domain.auction.query.repository;

import static org.oneog.uppick.domain.auction.entity.QAuction.*;
import static org.oneog.uppick.domain.member.entity.QMember.*;
import static org.oneog.uppick.domain.product.entity.QProduct.*;

import java.time.LocalDateTime;
import java.util.List;

import org.oneog.uppick.domain.auction.entity.Auction;
import org.oneog.uppick.domain.auction.enums.AuctionStatus;
import org.springframework.stereotype.Repository;

import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AuctionQueryRepository {

	private final JPAQueryFactory jpaQueryFactory;

	/**
	 * 경매 ID로 판매자 ID 조회
	 */
	public Long findSellerIdByAuctionId(Long auctionId) {
		return jpaQueryFactory
			.select(product.registerId)
			.from(auction)
			.join(product).on(auction.productId.eq(product.id))
			.where(auction.id.eq(auctionId))
			.fetchOne();
	}

	/**
	 * 상품 ID로 상품 이름 조회
	 */
	public String findProductNameByProductId(Long productId) {
		return jpaQueryFactory
			.select(product.name)
			.from(product)
			.where(product.id.eq(productId))
			.fetchOne();
	}

	/**
	 * 회원 ID로 현재 포인트 조회
	 */
	public Long findPointByMemberId(Long memberId) {
		return jpaQueryFactory
			.select(member.credit)
			.from(member)
			.where(member.id.eq(memberId))
			.fetchOne();
	}

	/**
	 * (⚠️ Command 계층에서만 써야 함 — Query 계층에서는 실제로는 잘 사용 안 함)
	 */
	public void updateMemberCredit(Long memberId, Long amountChange) {
		jpaQueryFactory.update(member)
			.set(member.credit, member.credit.add(amountChange))
			.where(member.id.eq(memberId))
			.execute();
	}

	/**
	 * 종료 시간이 현재(now) 이전이며, 상태가 특정 상태(AuctionStatus.IN_PROGRESS)인 경매 목록 조회
	 */
	public List<Auction> findAllByEndAtBeforeAndStatus(LocalDateTime now, AuctionStatus auctionStatus) {
		return jpaQueryFactory
			.selectFrom(auction)
			.where(
				auction.endAt.before(now),
				auction.status.eq(auctionStatus)
			)
			.fetch();
	}
}
