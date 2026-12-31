
import { useState, useEffect } from "react";
import axios from "axios";

import {BrowserRouter,Navigate,Routes,Route,useLocation,useNavigate} from "react-router-dom";

import Login from "./component/Login";
import Signup from "./component/Signup";

import ProductForm from "./component/ProductForm";
import ProductList from "./component/ProductList";
import ProductDetailPage from "./pages/ProductDetailPage";
import ProductEditPage from "./pages/ProductEditPage";


import BoardList from "./component/BoardList";
import BoardWrite from "./component/BoardWrite";
import BoardDetail from "./component/BoardDetail";


import { errorMessage } from "./api";
import "./App.css";

function StockFlowLayout({products,getProducts,insertProduct,loginName,setLoginName}) {

  const navigate = useNavigate();

  // 주소에 맞춰 메뉴를 표시하므로 새로고침해도 어긋나지 않는다
  const { pathname } = useLocation();
  const menu = pathname.startsWith("/board") ? "board"
    : pathname === "/products/new" ? "insert" : "list";

  // 전체 재고 페이지
  const goList = () => {
    getProducts();
    navigate("/products");
  };

  // 상품 추가 페이지
  const goInsert = () => {
    navigate("/products/new");
  };

  // 업무 게시판으로 이동
const goBoard = () => {
  navigate("/board");
};

  // 로그아웃
  const logout = () => {

    axios.post("/api/members/logout")
      .then((res) => {

        if (res.data === "success") {
          setLoginName("");
          alert("로그아웃되었습니다.");
          navigate("/login");
        }
      })
      .catch((err) => alert(errorMessage(err)));
  };

  return (
    <div className="app-container">

      <aside className="sidebar">

        <div className="logo">
          <span className="logo-icon">⬡</span>
          <span>StockFlow</span>
        </div>

        <div className="menu-title">목록</div>

        <button type="button" className={menu === "list" ? "menu-item active" : "menu-item"}
        onClick={goList}>
          <span>전체 재고</span>
        </button>

        <button type="button" className={menu === "insert" ? "menu-item active" : "menu-item"}
          onClick={goInsert}>
          <span>재고 등록</span>
        </button>

<button type="button" className={menu === "board" ? "menu-item active" : "menu-item"}
 onClick={goBoard}>
  <span>업무 게시판</span>
</button>

        <div className="menu-divider"></div>

        <div className="menu-title">계정</div>


{/* 로그인 계정 정보 */}
<div className="account-card">

  <div className="account-profile">

    {/* 이름 첫 글자 */}
    <div className="account-avatar">
      {loginName.charAt(0)}
    </div>

    {/* 이름과 로그인 상태 */}
    <div className="account-info">

      <strong className="account-name">
        {loginName}
      </strong>

      <div className="account-status">
        <span className="status-dot"></span>
        <span>로그인 중</span>
      </div>

    </div>

  </div>

  {/* 구분선 */}
  <div className="account-divider"></div>

  {/* 로그아웃 버튼 */}
  <button
    type="button"
    className="account-logout"
    onClick={logout}
  >
    로그아웃
  </button>

</div>

      </aside>

      <div className="main-area">

        <header className="header">
          <span>창고 재고 관리 시스템</span>
          <span>{loginName}님 환영합니다.</span>
        </header>

        <main className="content">
          <Routes>
            <Route path="/"
              element={<ProductList products={products} getProducts={getProducts}/>}/>

            <Route path="/products"
              element={<ProductList products={products} getProducts={getProducts}/>}
            />
            <Route path="/products/new"
            element={<ProductForm insertProduct={insertProduct}/>}/>

            <Route path="/products/:id"
              element={<ProductDetailPage getProducts={getProducts}/>}/>

            <Route path="/products/:id/edit"
            element={<ProductEditPage getProducts={getProducts}/>}/>
                      {/* 업무 게시판 전체 목록 */}
<Route
  path="/board"
  element={<BoardList />}
/>

{/* 게시글 작성 */}
<Route
  path="/board/new"
  element={<BoardWrite />}
/>

{/* 게시글 상세 / 수정 / 삭제 */}
<Route
  path="/board/:id"
  element={<BoardDetail />}
/>

{/* 로그인한 상태로 /login 등 없는 주소에 오면 재고 목록으로 보낸다 */}
<Route path="*" element={<Navigate to="/products" replace />}/>
          </Routes>
        </main>
      </div>
    </div>
  );
}

function App() {

  const [products, setProducts] = useState([]);

  const [loginName, setLoginName] = useState("");

  // 로그인 상태를 서버에 확인하는 중인지 여부
  const [checking, setChecking] = useState(true);

  // 새로고침해도 세션이 살아 있으면 로그인 상태를 되살린다
  useEffect(() => {
    axios.get("/api/members/me")
      .then((res) => setLoginName(res.data))
      .catch((err) => console.log(err))
      .finally(() => setChecking(false));
  }, []);

  // 전체 보기
  const getProducts = () => {

    axios.get("/api/products/list")
      .then((res) => {
        setProducts(res.data);
      })
      .catch((err) => alert(errorMessage(err)));
  };

  // 로그인하면 바로 재고 목록을 불러온다
  useEffect(() => {
    if (loginName !== "") {
      getProducts();
    }
  }, [loginName]);

  // 상품 추가
  const insertProduct = (newData, resetForm) => {

    axios.post("/api/products/insert", newData)
      .then(() => {
        alert("상품이 등록되었습니다.");
        resetForm();
        getProducts();
      })
      .catch((err) => alert(errorMessage(err)));
  };

  if (checking) {
    return null;
  }

  return (
    <BrowserRouter>
      {loginName === "" ? (
        <Routes>
          <Route path="/login" element={<Login setLoginName={setLoginName} />}/>
          <Route path="/signup" element={<Signup />}/>
          <Route path="*" element={<Login setLoginName={setLoginName} />}/>
        </Routes>
      ) : (
        <StockFlowLayout
          products={products}
          getProducts={getProducts}
          insertProduct={insertProduct}
          loginName={loginName}
          setLoginName={setLoginName}
        />
      )}
    </BrowserRouter>
  );
}

export default App;
