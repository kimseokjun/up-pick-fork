package org.oneog.uppick.domain.member.command.event;

public record MemberCreditChargedEvent(Long memberId, Long updatedCredit) {
}
