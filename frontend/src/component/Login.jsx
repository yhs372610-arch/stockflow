import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

import { errorMessage } from "../api";
import "./Auth.css";

function Login({ setLoginName }) {

  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    username: "",
    password: ""
  });

  const formDataChange = (e) => {

    const { name, value } = e.target;

    setFormData({
      ...formData,
      [name]: value
    });
  };

  // 로그인
  const submitLogin = (e) => {

    e.preventDefault();

    axios.post("/api/members/login", formData)
      .then((res) => {

        if (res.data === "success") {

          axios.get("/api/members/me")
            .then((res) => {
              setLoginName(res.data);
              alert("로그인되었습니다.");
              navigate("/products");
            });
        }
      })
      .catch((err) => alert(errorMessage(err)));
  };

  return (
    <div className="auth-container">

      <div className="auth-card">

        <h2>로그인</h2>

        <form onSubmit={submitLogin}>

          <div className="auth-group">
            <label>아이디</label>

            <input type="text" name="username" value={formData.username} onChange={formDataChange}/>
          </div>

          <div className="auth-group">
            <label>비밀번호</label>

            <input type="password" name="password" value={formData.password} onChange={formDataChange}/>
          </div>

          <button type="submit" className="auth-submit">로그인</button>

        </form>

        <button type="button" className="auth-link" onClick={() => navigate("/signup")}>
          회원가입
        </button>
      </div>
    </div>
  );
}

export default Login;
