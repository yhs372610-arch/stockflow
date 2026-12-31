import { useState } from 'react'
import { useNavigate } from 'react-router-dom';
import axios from "axios"

import { errorMessage } from "../api"
import './Auth.css'

function Signup() {

    const navigate=useNavigate();

    const [formData, setFormData] = useState({
        username : "",
        password : "",
        name : ""
    })
    const formDataChange=(e)=>{
        const{name, value} = e.target;

        setFormData({
            ...formData,
            [name] : value
        })
    }
    const submitSignup=(e)=>{
        e.preventDefault();

        axios.post("/api/members/signup", formData)
        .then((res)=>{
            if(res.data === "success"){
                alert("회원가입이 완료되었습니다.");
                navigate("/login")
            }
        })
        .catch((err)=>alert(errorMessage(err)))
    }
  return (
    <div className='auth-container'>
        <div className='auth-card'>
            <h2>회원가입</h2>
            <form onSubmit={submitSignup}>
            <div className='auth-group'>
                <label>아이디</label>
                <input type='text' name='username' onChange={formDataChange} value={formData.username}/>
            </div>
            <div className='auth-group'>
                <label>비밀번호(영문, 숫자, 기호 8~64자)</label>
                <input type='password' name='password' onChange={formDataChange} value={formData.password}/>
            </div>
            <div className='auth-group'>
                <label>이름</label>
                <input type='text' name='name' onChange={formDataChange} value={formData.name}/>
            </div>
            <button type='submit' className='auth-submit'>
                회원가입
            </button>
            </form>
            <button type='button' className='auth-link' onClick={()=>navigate("/login")}>
                로그인으로 돌아가기
            </button>
        </div>
    </div>
  )
}

export default Signup