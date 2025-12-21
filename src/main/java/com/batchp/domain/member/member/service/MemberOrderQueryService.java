package com.batchp.domain.member.member.service;

import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.domain.order.order.repository.OrderRepository;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberOrderQueryService {
    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;

    public List<OrderSummaryDto> getOrderOfMember(long memberId) {
        if(!memberRepository.existsById(memberId))
            throw new ResourceNotFoundException("%d번 회원이 없습니다.".formatted(memberId));

        return orderRepository.findByMemberIdOrderByIdDesc(memberId)
                .stream()
                .map(OrderSummaryDto::from)
                .toList();
    }
}
