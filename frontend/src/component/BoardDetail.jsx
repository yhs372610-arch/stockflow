import { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import axios from "axios";

import { errorMessage } from "../api";
import "./Board.css";

function BoardDetail() {

  const navigate = useNavigate();
  const { id } = useParams();

  const [board, setBoard] = useState(null);
  const [loginId, setLoginId] = useState(null);
  const [loading, setLoading] = useState(true);

  // 수정 화면 여부
  const [editing, setEditing] = useState(false);

  // 수정 입력값
  const [formData, setFormData] = useState({
    title: "",
    content: ""
  });

  // 게시글 및 로그인 회원 조회
  useEffect(() => {

    axios.get("/api/boards/" + id)
      .then((res) => {

        setBoard(res.data);

        if (res.data) {
          setFormData({
            title: res.data.title,
            content: res.data.content
          });
        }

      })
      .catch((err) => {
        console.log(err);
        alert(errorMessage(err));
      })
      .finally(() => {
        setLoading(false);
      });

    axios.get("/api/members/my-id")
      .then((res) => {
        setLoginId(res.data);
      })
      .catch((err) => {
        console.log(err);
      });

  }, [id]);

  // 입력값 변경
  const formDataChange = (e) => {

    const { name, value } = e.target;

    setFormData({
      ...formData,
      [name]: value
    });
  };

  // 수정 시작
  const startEdit = () => {
    setEditing(true);
  };

  // 수정 저장
  const updateBoard = (e) => {

    e.preventDefault();

    if (formData.title === "" || formData.content === "") {
      alert("제목과 내용을 입력하세요.");
      return;
    }

    axios.put("/api/boards/update/" + id, formData)
      .then((res) => {

        if (res.data) {

          alert("게시글이 수정되었습니다.");

          setBoard(res.data);
          setEditing(false);

        } else {

          alert("게시글을 수정할 수 없습니다.");

        }

      })
      .catch((err) => {
        console.log(err);
        alert(errorMessage(err));
      });
  };

  // 게시글 삭제
  const deleteBoard = () => {

    const result = window.confirm(
      "정말 게시글을 삭제하시겠습니까?"
    );

    if (result === false) {
      return;
    }

    axios.delete("/api/boards/delete/" + id)
      .then((res) => {

        if (res.data === true) {

          alert("게시글이 삭제되었습니다.");

          navigate("/board");

        } else {

          alert("게시글을 삭제할 수 없습니다.");

        }

      })
      .catch((err) => {
        console.log(err);
        alert(errorMessage(err));
      });
  };

  if (loading) {
    return <p>게시글을 불러오는 중입니다...</p>;
  }

  if (board === null) {
    return <p>게시글을 찾을 수 없습니다.</p>;
  }

  // 작성자 본인 여부
  const isWriter = board.writerId === loginId;

  return (
    <div className="board-card">

      {editing ? (

        // 수정 화면
        <>
          <h2>게시글 수정</h2>

          <form onSubmit={updateBoard}>

            <div className="board-form-group">
              <label>제목</label>

              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={formDataChange}
                maxLength="255"
                required
              />
            </div>

            <div className="board-form-group">
              <label>내용</label>

              <textarea
                name="content"
                value={formData.content}
                onChange={formDataChange}
                rows="10"
                maxLength="5000"
                required
              />
            </div>

            <div className="board-buttons">

              <button
                type="button"
                className="board-secondary-btn"
                onClick={() => setEditing(false)}
              >
                취소
              </button>

              <button
                type="submit"
                className="board-primary-btn"
              >
                수정 저장
              </button>

            </div>
          </form>
        </>

      ) : (

        // 상세보기 화면
        <>
          <div className="board-detail-header">
            <h2>{board.title}</h2>
            <p>작성자: {board.writerName}</p>
          </div>

          <div className="board-content">
            {board.content}
          </div>

          <div className="board-buttons">

            <button
              type="button"
              className="board-secondary-btn"
              onClick={() => navigate("/board")}
            >
              목록
            </button>

            {isWriter && (
              <>
                <button
                  type="button"
                  className="board-primary-btn"
                  onClick={startEdit}
                >
                  수정
                </button>

                <button
                  type="button"
                  className="board-delete-btn"
                  onClick={deleteBoard}
                >
                  삭제
                </button>
              </>
            )}

          </div>
        </>

      )}

    </div>
  );
}

export default BoardDetail;
