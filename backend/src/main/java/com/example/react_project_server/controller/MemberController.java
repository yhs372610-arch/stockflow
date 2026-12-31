package com.example.react_project_server.controller;

import com.example.react_project_server.entity.Member;
import com.example.react_project_server.service.MemberService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    //회원가입
    @PostMapping("/signup")
    public String signup(@RequestBody Member member){
        boolean result = memberService.signup(member);
                if (result) {
                    return "success";
                }
                return "fail";
    }
    //로그인 상태
    @GetMapping("/me")
    public String me(HttpSession session){
        String name = (String) session.getAttribute("loginName");

        if(name != null){
            return name;
        }
        return "";
    }
    //로그인
    @PostMapping("/login")
    public String login(@RequestBody Member member, HttpSession session){
        Member loginMember = memberService.login(member);

        if(loginMember != null){
            session.setAttribute("loginId", loginMember.getId());
            session.setAttribute("loginName",loginMember.getName());

            return "success";
        }
        return "fail";
    }
    //로그아웃
    @PostMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "success";
    }
    //상태확인
    @GetMapping("/my-id")
    public Long myId(HttpSession session) {

        Long loginId =
                (Long) session.getAttribute("loginId");

        return loginId;
    }
}
