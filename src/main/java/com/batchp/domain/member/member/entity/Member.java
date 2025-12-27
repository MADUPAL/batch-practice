package com.batchp.domain.member.member.entity;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseEntity {

    @Column(unique = true)
    private String email;
    private String address;
    private String zipcode;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @OneToMany(mappedBy = "member")
    private List<Order> orders = new ArrayList<>();

    public static Member createUser(String email, String passwordHash, String address, String zipcode) {
        Member member = new Member();
        member.email = email;
        member.passwordHash = passwordHash;
        member.address = address;
        member.zipcode = zipcode;
        member.role = Role.USER;

        return member;
    }

    public static Member createAdmin(String email, String passwordHash, String address, String zipcode) {
        Member member = new Member();
        member.email = email;
        member.passwordHash = passwordHash;
        member.address = address;
        member.zipcode = zipcode;
        member.role = Role.ADMIN;

        return member;
    }
}
