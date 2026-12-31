import { useEffect, useState } from 'react'
import axios from 'axios'

import { errorMessage } from '../api'
import './Board.css'
import { useNavigate } from 'react-router-dom'

function BoardList() {
    const navigate = useNavigate();
    const [boards, setBoards] = useState([])
    const [keyword, setKeyword] = useState('')
    //게시글 전체보기
    const getBoards =()=>{
        axios.get("/api/boards/list")
        .then((res)=>{
            setBoards(res.data)
        })
        .catch((err)=>alert(errorMessage(err)))
    }
    useEffect(()=>{
        getBoards();
    },[])
    //검색
    const filteredBoards = boards.filter((board)=>{
        return board.title.includes(keyword);
    })
    //상세보기
    const goDetail=(id)=>{
        navigate("/board/" + id);
    }
    //게시글 추가
    const goWrite=()=>{
        navigate("/board/new");
    }
    
  return (
    <div className='board-card'>
        <div>
            <h2>업무 게시판</h2>
            <p>공지사항과 업무 요청을 공유하는 게시판</p>
        </div>
        <button type='button' className='board-primary-btn' onClick={goWrite}>
            글쓰기
        </button>
        <div className='board-search'>
            <input type='text' placeholder='제목 검색'
                   onChange={(e)=>setKeyword(e.target.value)}/>
            <button type='button' onClick={getBoards}>
                새로고침
            </button>
        </div>
        <div className='table-wrapper'>
            <table className='board-table'>
                <thead>
                    <tr>
                        <th>번호</th>
                        <th>제목</th>
                        <th>작성자</th>
                    </tr>
                </thead>

                <tbody>
                    {filteredBoards.length === 0 ? (
                        <tr>
                            <td colSpan="3" className='board-empty'>
                                등록된 게시글이 없습니다.
                            </td>
                        </tr>
                    )
                    : (
                        filteredBoards.map((board)=>(
                            <tr key={board.id}>
                                <td>{board.id}</td>
                                <td>
                                    <button type='button' className='board-title-btn'
                                            onClick={()=>goDetail(board.id)}>
                                                {board.title}
                                            </button>
                                </td>
                                <td>{board.writerName}</td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
        </div>
    </div>
  )
}

export default BoardList