import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";

import { errorMessage } from "../api";
import ProductEdit from "../component/ProductEdit";

function ProductEditPage({ getProducts }) {

  const { id } = useParams();
  const navigate = useNavigate();

  const [product, setProduct] = useState(null);

  // 수정할 상품 조회
  useEffect(() => {

    axios.get("/api/products/" + id)
      .then((res) => {
        setProduct(res.data);
      })
      .catch((err) => {
        alert(errorMessage(err));
        navigate("/products");
      });
  }, [id, navigate]);

  // 상품 수정
  const updateProduct = (productId, newData) => {

    axios.put("/api/products/update/" + productId, newData)
      .then(() => {

        alert("상품이 수정되었습니다.");

        getProducts();
        navigate("/products/" + productId);
      })
      .catch((err) => alert(errorMessage(err)));
  };

  // 수정 취소
  const cancelEdit = () => {
    navigate("/products/" + id);
  };

  if (product === null) {
    return <p>상품 정보를 불러오는 중입니다...</p>;
  }

  return (
    <ProductEdit
      product={product}
      updateProduct={updateProduct}
      cancelEdit={cancelEdit}
    />
  );
}

export default ProductEditPage;
