import StockMovement from "./StockMovement";
import "./ProductDetail.css";

function ProductDetail({product,backToList,startEdit,deleteProduct,stockChanged})
{
  return (
    <div className="detail-card">

      <div className="detail-header">

        <div>
          <h2>{product.name}</h2>
          <p>상품코드: {product.sku}</p>
        </div>

        {product.quantity < product.minQuantity ? (
          <span className="status-badge shortage">
            재고 부족
          </span>
        ) : (
          <span className="status-badge normal">
            정상 재고
          </span>
        )}

      </div>

      <div className="detail-section">

        <h3>기본 정보</h3>

        <div className="detail-grid">

          <div className="detail-item">
            <span>상품 ID</span>
            <strong>{product.id}</strong>
          </div>

          <div className="detail-item">
            <span>상품코드</span>
            <strong>{product.sku}</strong>
          </div>

          <div className="detail-item">
            <span>상품명</span>
            <strong>{product.name}</strong>
          </div>

          <div className="detail-item">
            <span>카테고리</span>
            <strong>{product.category || "-"}</strong>
          </div>

          <div className="detail-item">
            <span>보관 위치</span>
            <strong>{product.location || "-"}</strong>
          </div>
        </div>
      </div>

      <div className="detail-section">

        <h3>재고 정보</h3>

        <div className="detail-stock-grid">

          <div className="detail-stock-box">
            <span>현재 재고</span>
            <strong>{product.quantity}개</strong>
          </div>

          <div className="detail-stock-box">
            <span>안전재고</span>
            <strong>{product.minQuantity}개</strong>
          </div>

        </div>
      </div>

      <StockMovement productId={product.id} onChanged={stockChanged}/>

      <div className="detail-buttons">

        <button type="button" className="detail-back-btn" onClick={backToList}>
          목록으로 돌아가기
        </button>

        <button type="button" className="detail-edit-btn" onClick={startEdit}>
          상품 수정
        </button>

        <button type="button" className="detail-delete-btn" onClick={deleteProduct}>
          상품 삭제
        </button>
      </div>

    </div>
  );
}

export default ProductDetail;
