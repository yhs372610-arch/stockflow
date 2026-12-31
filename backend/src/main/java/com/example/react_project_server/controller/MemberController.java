package com.example.react_project_server.controller;

import com.example.react_project_server.dto.LoginRequest;
import com.example.react_project_server.dto.SignupRequest;
import com.example.react_project_server.entity.Member;
import com.example.react_project_server.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    //회원가입
    @PostMapping("/signup")
    public String signup(@Valid @RequestBody SignupRequest request){
        memberService.signup(request);
        return "success";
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
    public String login(@Valid @RequestBody LoginRequest request, HttpServletRequest http){
        Member loginMember = memberService.login(request);

        // 로그인 전에 쓰던 세션 ID를 버려 세션 고정 공격을 막는다
        HttpSession session = http.getSession();
        http.changeSessionId();
        session.setAttribute("loginId", loginMember.getId());
        session.setAttribute("loginName", loginMember.getName());
        return "success";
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
