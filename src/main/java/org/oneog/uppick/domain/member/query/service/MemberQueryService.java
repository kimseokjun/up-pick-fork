package org.oneog.uppick.domain.member.query.service;

import org.oneog.uppick.common.dto.AuthMember;
import org.oneog.uppick.common.exception.BusinessException;
import org.oneog.uppick.domain.member.dto.response.CreditGetResponse;
import org.oneog.uppick.domain.member.entity.Member;
import org.oneog.uppick.domain.member.exception.MemberErrorCode;
import org.oneog.uppick.domain.member.query.repository.MemberQueryRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberQueryService {

	private final MemberQueryRepository memberQueryRepository;
	private final RedisTemplate<String, Object> redisTemplate;

	public CreditGetResponse getCredit(AuthMember authMember) {
		String cacheKey = "member:credit:" + authMember.getMemberId();

		// 1️⃣ Redis에서 캐시 조회
		Object cachedValue = redisTemplate.opsForValue().get(cacheKey);
		if (cachedValue != null) {
			log.info("✅ Redis 캐시 HIT: {}", cacheKey);
			return (CreditGetResponse)cachedValue;
		}

		// 2️⃣ 캐시에 없으면 DB 조회
		Member member = memberQueryRepository.findById(authMember.getMemberId())
			.orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));

		CreditGetResponse response = new CreditGetResponse(member.getCredit());

		// 3️⃣ Redis에 캐싱 (유효기간 5분)
		redisTemplate.opsForValue().set(cacheKey, response);
		log.info("💾 Redis 캐시 SET: {}", cacheKey);

		return response;
	}
}
