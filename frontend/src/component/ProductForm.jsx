import { useState } from "react";
import "./ProductForm.css";

function ProductForm({ insertProduct }) {

  const [formData, setFormData] = useState({
    sku: "",
    name: "",
    category: "",
    location: "",
    quantity: "",
    minQuantity: ""
  });

  // 입력값 변경
  const formDataChange = (e) => {

    const { name, value } = e.target;

    setFormData({
      ...formData,
      [name]: value
    });
  };
// 초기화
  const resetForm = () => {

    setFormData({
      sku: "",
      name: "",
      category: "",
      location: "",
      quantity: "",
      minQuantity: ""
    });
  };

  // 상품 등록
  const submitProduct = (e) => {

    e.preventDefault();

    // 상품명, 상품코드 확인
    if (formData.sku === "" || formData.name === "") {
      alert("상품코드와 상품명을 입력하세요.");
      return;
    }

    // 수량 확인
    if (
      formData.quantity === "" ||
      formData.minQuantity === "" ||
      Number(formData.quantity) < 0 ||
      Number(formData.minQuantity) < 0
    ) {
      alert("수량을 확인하세요.");
      return;
    }

    // 서버에 등록할 데이터
    const newData = {
      ...formData,
      quantity: Number(formData.quantity),
      minQuantity: Number(formData.minQuantity)
    };

    insertProduct(newData, resetForm);
  };

  return (
    <div className="product-card">

      <h2>신규 상품 등록</h2>

      <p className="form-description">
        새로운 상품 정보를 입력하세요.
      </p>

      <form onSubmit={submitProduct}>

        <div className="form-grid">

          <div className="form-group">
            <label>상품코드</label>
            <input
              type="text"
              name="sku"
              placeholder="예: PRD-001"
              value={formData.sku}
              onChange={formDataChange}
            />
          </div>

          <div className="form-group">
            <label>상품명</label>
            <input
              type="text"
              name="name"
              placeholder="예: 산업용 온도 센서"
              value={formData.name}
              onChange={formDataChange}
            />
          </div>

          <div className="form-group">
            <label>카테고리</label>
            <select
              name="category"
              value={formData.category}
              onChange={formDataChange}
            >
              <option value="">카테고리 선택</option>
              <option value="센서">센서</option>
              <option value="모터">모터</option>
              <option value="장비">장비</option>
              <option value="포장재">포장재</option>
              <option value="기타">기타</option>
            </select>
          </div>

          <div className="form-group">
            <label>보관 위치</label>
            <input
              type="text"
              name="location"
              placeholder="예: A-01"
              value={formData.location}
              onChange={formDataChange}
            />
          </div>

          <div className="form-group">
            <label>현재 재고 수량</label>
            <input
              type="number"
              name="quantity"
              value={formData.quantity}
              onChange={formDataChange}
            />
          </div>

          <div className="form-group">
            <label>안전재고 수량</label>
            <input
              type="number"
              name="minQuantity"
              value={formData.minQuantity}
              onChange={formDataChange}
            />
          </div>

        </div>
        <div className="form-buttons">
          <button type="button" className="cancel-btn" onClick={resetForm}>
            초기화
          </button>

          <button type="submit" className="save-btn">
            상품 등록
          </button>

        </div>

      </form>

    </div>
  );
}

export default ProductForm;
