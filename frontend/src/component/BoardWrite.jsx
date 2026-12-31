import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

import { errorMessage } from "../api";
import "./Board.css";

function BoardWrite() {

  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    title: "",
    content: ""
  });

  // 입력값 변경
  const formDataChange = (e) => {

    const { name, value } = e.target;

    setFormData({
      ...formData,
      [name]: value
    });
  };

  // 게시글 등록
  const submitBoard = (e) => {

    e.preventDefault();

    if (formData.title === "" || formData.content === "") {
      alert("제목과 내용을 입력하세요.");
      return;
    }

    axios.post("/api/boards/insert", formData)
      .then((res) => {

        if (res.data) {

          alert("게시글이 등록되었습니다.");

          navigate("/board");

        } else {

          alert("로그인이 필요합니다.");

        }

      })
      .catch((err) => {
        console.log(err);
        alert(errorMessage(err));
      });
  };

  return (
    <div className="board-card">

      <h2>게시글 작성</h2>

      <form onSubmit={submitBoard}>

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
            onClick={() => navigate("/board")}
          >
            취소
          </button>

          <button
            type="submit"
            className="board-primary-btn"
          >
            등록
          </button>

        </div>

      </form>
    </div>
  );
}

export default BoardWrite;
