package com.batchp.global.initData;

import com.batchp.domain.item.item.service.ItemService;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.member.member.service.MemberAuthService;
import com.batchp.domain.member.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@RequiredArgsConstructor
public class BaseInitData {
    @Autowired
    @Lazy
    private BaseInitData self;
    private final MemberService memberService;
    private final MemberAuthService memberAuthService;
    private final ItemService itemService;
    @Bean
    ApplicationRunner baseInitDataApplicationRunner() {
        return args -> {
            self.makeAdmin();
            self.makeItems();
        };
    }

    @Transactional
    public void makeAdmin() {
        if (memberService.countAdmin() != 0) return;
        memberAuthService.makeAdmin("admin@admin.com", "0000", "HQ", "00000");
    }

    @Transactional
    public void makeItems() {
        if (itemService.count() != 0) return;
        itemService.create("커피콩1", 10000, 100);
        itemService.create("커피콩2", 15000, 100);
        itemService.create("커피콩3", 15000, 100);
        itemService.create("커피콩4", 15000, 100);
        itemService.create("커피콩5", 15000, 100);

    }
}