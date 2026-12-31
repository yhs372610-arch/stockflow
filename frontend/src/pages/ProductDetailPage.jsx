import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";

import ProductDetail from "../component/ProductDetail";

function ProductDetailPage({ getProducts }) {

  const { id } = useParams();
  const navigate = useNavigate();

  const [product, setProduct] = useState(null);

  // 상품 상세 조회
  useEffect(() => {

    axios.get("/api/products/" + id)
      .then((res) => {
        setProduct(res.data);
      })
  }, [id]);

  // 목록으로 이동
  const goList = () => {
    navigate("/products");
  };

  // 수정 화면으로 이동
  const goEdit = () => {
    navigate("/products/" + id + "/edit");
  };

  // 상품 삭제
  const deleteProduct = () => {

    const result = window.confirm(
      "정말 상품을 삭제하시겠습니까?"
    );

    if (result === false) {
      return;
    }

    axios.delete("/api/products/delete/" + id)
      .then((res) => {

        if (res.data === true) {
          alert("상품이 삭제되었습니다.");

          getProducts();
          navigate("/products");
        } else {
          alert("상품을 찾을 수 없습니다.");
        }
      });
  };

  // 상품을 아직 불러오지 못한 경우
  if (product === null) {
    return <p>상품 정보를 불러오는 중입니다...</p>;
  }

  return (
    <ProductDetail product={product}
      backToList={goList}
      startEdit={goEdit}
      deleteProduct={deleteProduct}
    />
  );
}

export default ProductDetailPage;
