package org.oneog.uppick.domain.auction.command.service;

import java.util.List;

import org.oneog.uppick.common.exception.BusinessException;
import org.oneog.uppick.domain.auction.command.dto.request.AuctionBidRequest;
import org.oneog.uppick.domain.auction.command.event.AuctionUpdatedEvent;
import org.oneog.uppick.domain.auction.command.repository.AuctionCommandRepository;
import org.oneog.uppick.domain.auction.command.repository.BiddingDetailCommandRepository;
import org.oneog.uppick.domain.auction.entity.Auction;
import org.oneog.uppick.domain.auction.entity.BiddingDetail;
import org.oneog.uppick.domain.auction.exception.AuctionErrorCode;
import org.oneog.uppick.domain.auction.mapper.AuctionMapper;
import org.oneog.uppick.domain.auction.query.repository.AuctionQueryRepository;
import org.oneog.uppick.domain.auction.query.repository.BiddingDetailQueryRepository;
import org.oneog.uppick.domain.member.command.service.MemberExternalServiceApi;
import org.oneog.uppick.domain.notification.entity.NotificationType;
import org.oneog.uppick.domain.notification.service.NotificationExternalServiceApi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuctionCommandService {

	private final AuctionCommandRepository auctionCommandRepository;
	private final AuctionQueryRepository auctionReadRepository;
	private final BiddingDetailCommandRepository biddingDetailCommandRepository;
	private final BiddingDetailQueryRepository biddingDetailQueryRepository;
	private final AuctionMapper auctionMapper;

	private final MemberExternalServiceApi memberExternalServiceApi;
	private final NotificationExternalServiceApi notificationExternalServiceApi;
	private final ApplicationEventPublisher eventPublisher;

	public void bid(@Valid AuctionBidRequest request, long auctionId, long memberId) {

		Auction auction = auctionCommandRepository.findById(auctionId)
			.orElseThrow(() -> new BusinessException(AuctionErrorCode.NOT_FOUND));

		// 판매자 본인 입찰 방지
		if (auctionReadRepository.findSellerIdByAuctionId(auctionId).equals(memberId)) {
			throw new BusinessException(AuctionErrorCode.CANNOT_BID_OWN_AUCTION);
		}
		Long biddingPrice = request.getBiddingPrice();
		Long currentPrice = auction.getCurrentPrice();
		Long minPrice = auction.getMinPrice();

		// 포인트 확인
		Long memberPoint = auctionReadRepository.findPointByMemberId(memberId);
		if (biddingPrice > memberPoint) {
			throw new BusinessException(AuctionErrorCode.INSUFFICIENT_CREDIT);
		}

		// 입찰 가능 여부 확인

		boolean validBid =
			(currentPrice == null && biddingPrice >= minPrice)
				|| (currentPrice != null && biddingPrice > currentPrice);
		if (!validBid) {
			throw new BusinessException(AuctionErrorCode.WRONG_BIDDING_PRICE);
		}

		// 이전 최고 입찰자 조회
		Long previousBidderId = biddingDetailQueryRepository.findTopBidderIdByAuctionId(auctionId)
			.orElse(null);
		Long previousBidPrice = currentPrice;

		// 포인트 처리
		processMemberCredit(memberId, biddingPrice, previousBidderId, previousBidPrice);

		// 입찰가 갱신 및 기록
		auction.updateCurrentPrice(biddingPrice);

		BiddingDetail biddingDetail = auctionMapper.toEntity(auctionId, memberId, biddingPrice);
		biddingDetailCommandRepository.save(biddingDetail);

		// 알림 전송
		sendBidNotifications(auction, memberId, biddingPrice);

		// 캐시 무효화 이벤트 발행
		eventPublisher.publishEvent(new AuctionUpdatedEvent(auctionId));
	}

	private void processMemberCredit(Long memberId, Long biddingPrice, Long previousBidderId, Long previousBidPrice) {
		if (previousBidderId != null && previousBidderId.equals(memberId)) {
			long additionalAmount = biddingPrice - previousBidPrice;
			memberExternalServiceApi.updateMemberCredit(memberId, -additionalAmount);
			log.info("기존 입찰자({}) 재입찰: 추가 차감 {}", memberId, additionalAmount);
		} else {
			memberExternalServiceApi.updateMemberCredit(memberId, -biddingPrice);
			if (previousBidderId != null && previousBidPrice != null) {
				memberExternalServiceApi.updateMemberCredit(previousBidderId, previousBidPrice);
				log.info("이전 최고 입찰자({}) 환불: {}", previousBidderId, previousBidPrice);
			}
		}
	}

	private void sendBidNotifications(Auction auction, Long bidderId, Long biddingPrice) {
		Long sellerId = auctionReadRepository.findSellerIdByAuctionId(auction.getProductId());

		// 판매자 알림
		notificationExternalServiceApi.sendNotification(
			sellerId,
			NotificationType.BID,
			"새로운 입찰이 도착했습니다!",
			"회원 " + bidderId + "님이 " + biddingPrice + "원으로 입찰했습니다."
		);

		// 다른 입찰자 알림
		List<Long> participantIds = biddingDetailQueryRepository.findDistinctBidderIdsByAuctionId(auction.getId());
		for (Long participantId : participantIds) {
			if (!participantId.equals(bidderId)) {
				notificationExternalServiceApi.sendNotification(
					participantId,
					NotificationType.BID,
					"새로운 경쟁 입찰 발생",
					"다른 사용자가 " + biddingPrice + "원으로 입찰했습니다. 다시 입찰해보세요!"
				);
			}
		}
	}
}
