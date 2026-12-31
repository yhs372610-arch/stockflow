package com.example.react_project_server.service;

import com.example.react_project_server.entity.Board;
import com.example.react_project_server.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardRepository boardRepository;

    //게시글 작성
    public Board insert(Board board){
        return boardRepository.save(board);
    }
    //게시글 전체보기
    public List<Board> findAll(){
        return boardRepository.findAll();
    }
    //게시글 상세보기
    public Board findById(Long id){
        return boardRepository.findById(id).orElse(null);
    }
    //게시글 수정
    public Board update(Long id, Board board, Long loginId) {
        Board oldBoard = boardRepository.findById(id).orElse(null);

        if (oldBoard == null) {
            return null;
        }

        if (!oldBoard.getWriterId().equals(loginId)) {
            return null;
        }
        oldBoard.setTitle(board.getTitle());
        oldBoard.setContent(board.getContent());

        return boardRepository.save(oldBoard);
    }
    //게시글 삭제
    public boolean delete(Long id, Long loginId){
        Board board = boardRepository.findById(id).orElse(null);

        if(board == null) {
            return false;
        }
        if(!board.getWriterId().equals(loginId)){
            return false;
        }
        boardRepository.deleteById(id);
        return true;
    }
}
