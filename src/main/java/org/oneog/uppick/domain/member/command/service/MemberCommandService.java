package org.oneog.uppick.domain.member.command.service;

import org.oneog.uppick.common.dto.AuthMember;
import org.oneog.uppick.common.exception.BusinessException;
import org.oneog.uppick.domain.member.command.event.MemberCreditChargedEvent;
import org.oneog.uppick.domain.member.command.repository.MemberCommandRepository;
import org.oneog.uppick.domain.member.dto.request.CreditChargeRequest;
import org.oneog.uppick.domain.member.dto.response.CreditChargeResponse;
import org.oneog.uppick.domain.member.entity.Member;
import org.oneog.uppick.domain.member.exception.MemberErrorCode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MemberCommandService {

	private final MemberCommandRepository memberCommandRepository;
	private final ApplicationEventPublisher eventPublisher;

	public CreditChargeResponse chargeCredit(CreditChargeRequest request, AuthMember authMember) {
		Member member = memberCommandRepository.findById(authMember.getMemberId())
			.orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));

		member.addCredit(request.getAmount()); // 상태 변경

		// ✅ 이벤트 발행
		eventPublisher.publishEvent(new MemberCreditChargedEvent(member.getId(), member.getCredit()));
		log.info("[Event] MemberCreditChargedEvent 발행 - memberId={}, credit={}", member.getId(), member.getCredit());

		return new CreditChargeResponse(member.getCredit());
	}
}
