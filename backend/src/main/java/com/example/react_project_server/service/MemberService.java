package com.example.react_project_server.service;

import com.example.react_project_server.entity.Member;
import com.example.react_project_server.repository.MemberRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;

    //회원가입
    public boolean signup(Member member) {
        Member findmember = memberRepository.findByUsername(member.getUsername());
            if(findmember !=null){
                return false;
            }
            member.setId(null);
            memberRepository.save(member);

            return true;
    }
    //로그인
    public Member login(Member member) {
        Member loginMember = memberRepository.findByUsername(member.getUsername());

        // 아이디가 틀릴 경우
        if(loginMember == null){
            return null;
        }
        // 비밀번호가 틀릴 경우
        if(loginMember.getPassword().equals(member.getPassword())){
            return loginMember;
        }
        return null;
    }


}
