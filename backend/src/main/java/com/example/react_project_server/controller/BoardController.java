package com.example.react_project_server.controller;

import com.example.react_project_server.dto.BoardRequest;
import com.example.react_project_server.entity.Board;
import com.example.react_project_server.service.BoardService;
import jakarta.validation.Valid;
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
    public Board insert(@Valid @RequestBody BoardRequest request,
                        @SessionAttribute Long loginId, @SessionAttribute String loginName){
        return boardService.insert(request, loginId, loginName);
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
    public Board update(@PathVariable Long id, @Valid @RequestBody BoardRequest request,
                        @SessionAttribute Long loginId){
        return boardService.update(id, request, loginId);
    }
    //게시글 삭제
    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id, @SessionAttribute Long loginId){
        return boardService.delete(id, loginId);
    }
}
