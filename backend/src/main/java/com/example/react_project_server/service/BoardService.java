package com.example.react_project_server.service;

import com.example.react_project_server.dto.BoardRequest;
import com.example.react_project_server.entity.Board;
import com.example.react_project_server.exception.ApiException;
import com.example.react_project_server.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardRepository boardRepository;

    //게시글 작성
    public Board insert(BoardRequest request, Long loginId, String loginName){
        Board board = new Board();
        board.setTitle(request.title());
        board.setContent(request.content());
        board.setWriterId(loginId);
        board.setWriterName(loginName);
        return boardRepository.save(board);
    }
    //게시글 전체보기
    public List<Board> findAll(){
        return boardRepository.findAll();
    }
    //게시글 상세보기
    public Board findById(Long id){
        return boardRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("게시글을 찾을 수 없습니다."));
    }
    //게시글 수정
    public Board update(Long id, BoardRequest request, Long loginId) {
        Board board = findOwn(id, loginId);
        board.setTitle(request.title());
        board.setContent(request.content());
        return boardRepository.save(board);
    }
    //게시글 삭제
    public boolean delete(Long id, Long loginId){
        boardRepository.delete(findOwn(id, loginId));
        return true;
    }
    //작성자 본인의 글만 돌려준다
    private Board findOwn(Long id, Long loginId){
        Board board = findById(id);
        if(!board.getWriterId().equals(loginId)){
            throw new ApiException(HttpStatus.FORBIDDEN, "작성자만 수정하거나 삭제할 수 있습니다.");
        }
        return board;
    }
}
