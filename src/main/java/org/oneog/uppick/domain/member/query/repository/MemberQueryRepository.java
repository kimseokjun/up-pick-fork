package org.oneog.uppick.domain.member.query.repository;

import java.util.Optional;

import org.oneog.uppick.domain.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberQueryRepository extends JpaRepository<Member, Long> {
	Optional<Member> findByEmail(String email);

	Member findMemberById(Long memberId);
}
