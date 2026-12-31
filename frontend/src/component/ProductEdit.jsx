import { useState } from "react";
import "./ProductEdit.css";

function ProductEdit({product,updateProduct,cancelEdit}) {

  const [formData, setFormData] = useState({
    name: product.name,
    category: product.category || "",
    location: product.location || "",
    minQuantity: product.minQuantity
  });

  // 입력값 변경
  const formDataChange = (e) => {

    const { name, value } = e.target;

    setFormData({
      ...formData,
      [name]: value
    });
  };

  // 수정 저장
  const submitProduct = (e) => {

    e.preventDefault();

    if (formData.name === "") {
      alert("상품명을 입력하세요.");
      return;
    }

    if (
      formData.minQuantity === "" ||
      Number(formData.minQuantity) < 0
    ) {
      alert("안전재고 수량을 확인하세요.");
      return;
    }

    const newData = {
      ...formData,
      minQuantity: Number(formData.minQuantity)
    };

    updateProduct(product.id, newData);
  };

  return (
    <div className="edit-card">

      <h2>상품 수정</h2>

      <p className="edit-description">
        변경할 상품 정보를 입력하세요.
      </p>

      <form onSubmit={submitProduct}>

        <div className="edit-grid">

          <div className="edit-group">
            <label>상품코드</label>

            <input type="text" value={product.sku} readOnly/>
          </div>

          <div className="edit-group">
            <label>상품명</label>

            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={formDataChange}
            />
          </div>

          <div className="edit-group">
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

          <div className="edit-group">
            <label>보관 위치</label>

            <input
              type="text"
              name="location"
              value={formData.location}
              onChange={formDataChange}
            />
          </div>

          <div className="edit-group">
            <label>안전재고 수량</label>

            <input
              type="number"
              name="minQuantity"
              value={formData.minQuantity}
              onChange={formDataChange}
            />
          </div>

          <div className="edit-group">
            <label>현재 재고 수량(입출고로 변경)</label>

            <input
              type="number"
              value={product.quantity}
              readOnly
            />
          </div>

        </div>

        <div className="edit-buttons">

          <button
            type="button"
            className="edit-cancel-btn"
            onClick={cancelEdit}
          >
            취소
          </button>

          <button
            type="submit"
            className="edit-save-btn"
          >
            저장
          </button>

        </div>
      </form>

    </div>
  );
}

export default ProductEdit;
