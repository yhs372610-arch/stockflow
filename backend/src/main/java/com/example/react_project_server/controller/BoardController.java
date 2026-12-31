package com.example.react_project_server.controller;

import com.example.react_project_server.entity.Board;
import com.example.react_project_server.service.BoardService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {
    private final BoardService boardService;

    //게시글 추가
    @PostMapping("/insert")
    public Board insert(@RequestBody Board board, HttpSession session){
        Long loginId = (Long) session.getAttribute("loginId");

        String loginName = (String) session.getAttribute("loginName");

        if(loginId == null){
            return null;
        }
        board.setId(null);
        board.setWriterId(loginId);
        board.setWriterName(loginName);

        return boardService.insert(board);
    }
    //게시글 전체보기
    @GetMapping("/list")
    public List<Board> findAll(){
        return boardService.findAll();
    }
    //게시글 상세보기
    @GetMapping("/{id}")
    public Board findById(@PathVariable Long id){
        return boardService.findById(id);
    }
    //게시글 수정
    @PutMapping("/update/{id}")
    public Board update(@PathVariable Long id, @RequestBody Board board, HttpSession session){
        Long loginId = (Long) session.getAttribute("loginId");

        if(loginId == null){
            return null;
        }
        return boardService.update(id,board,loginId);
    }
    //게시글 삭제
    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id, HttpSession session){
        Long loginId = (Long) session.getAttribute("loginId");

        if(loginId == null){
            return false;
        }
        return boardService.delete(id,loginId);
    }
    // 현재 로그인한 회원 ID 조회
    @GetMapping("/my-id")
    public Long myId(HttpSession session) {

        Long loginId =
                (Long) session.getAttribute("loginId");

        return loginId;
    }
}
