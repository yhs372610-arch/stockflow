import { useState } from "react";
import { useNavigate } from "react-router-dom";

import "./ProductList.css";

function ProductList({ products}) {

  const navigate = useNavigate();

  const [keyword, setKeyword] = useState("");

  // 검색
  const filteredProducts = products.filter((product) => {

    return (
      product.name.toLowerCase()
        .includes(keyword.toLowerCase()) ||

      product.sku.toLowerCase()
        .includes(keyword.toLowerCase())
    );
  });

  // 상품 상세보기로 이동
  const goDetail = (id) => {
    navigate("/products/" + id);
  };

  return (
    <div className="product-list-card">

      <div className="list-header">

        <h2>재고 목록</h2>

        <p className="list-description">
          등록된 상품의 현황입니다.
        </p>

        <span className="product-count">
          총 {products.length}개 상품
        </span>
      </div>

      <div className="search-area">

        <input
          type="text"
          placeholder="상품명 또는 상품코드 검색"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
      </div>

      <div className="table-wrapper">

        <table className="product-table">

          <thead>
            <tr>
              <th>상품코드</th>
              <th>상품명</th>
              <th>카테고리</th>
              <th>보관 위치</th>
              <th>현재 재고</th>
              <th>안전재고</th>
              <th>상태</th>
            </tr>
          </thead>

          <tbody>

            {filteredProducts.length === 0 ? (

              <tr>
                <td colSpan="7" className="empty-message">
                  조회된 상품이 없습니다.
                </td>
              </tr>

            ) : (

              filteredProducts.map((product) => (

                <tr key={product.id}>

                  <td>{product.sku}</td>

                  <td>
                    <button
                      type="button"
                      className="product-name-btn"
                      onClick={() => goDetail(product.id)}
                    >
                      {product.name}
                    </button>
                  </td>

                  <td>{product.category || "-"}</td>
                  <td>{product.location || "-"}</td>
                  <td>{product.quantity}</td>
                  <td>{product.minQuantity}</td>

                  <td>
                    {product.quantity < product.minQuantity ? (

                      <span className="status-badge shortage">
                        재고 부족
                      </span>

                    ) : (
                      <span className="status-badge normal">
                        정상
                      </span>

                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default ProductList;
