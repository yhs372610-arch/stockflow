package com.example.react_project_server.service;

import com.example.react_project_server.dto.LoginRequest;
import com.example.react_project_server.dto.SignupRequest;
import com.example.react_project_server.entity.Member;
import com.example.react_project_server.exception.ApiException;
import com.example.react_project_server.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    //회원가입
    public void signup(SignupRequest request) {
        if (memberRepository.findByUsername(request.username()) != null) {
            throw ApiException.conflict("이미 사용 중인 아이디입니다.");
        }
        Member member = new Member();
        member.setUsername(request.username());
        member.setPassword(passwordEncoder.encode(request.password()));
        member.setName(request.name());
        memberRepository.save(member);
    }

    //로그인: 아이디와 비밀번호 중 무엇이 틀렸는지는 알려주지 않는다
    public Member login(LoginRequest request) {
        Member member = memberRepository.findByUsername(request.username());
        if (member == null || !passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 틀렸습니다.");
        }
        return member;
    }
}
