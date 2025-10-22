package org.oneog.uppick.domain.member.command.repository;

import org.oneog.uppick.domain.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberCommandRepository extends JpaRepository<Member, Long> {
	boolean existsByEmail(String email);

	boolean existsByNickname(String nickname);
}
