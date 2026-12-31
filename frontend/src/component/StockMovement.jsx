import { useState, useEffect } from "react";
import axios from "axios";

import { errorMessage } from "../api";
import "./StockMovement.css";

const typeNames = { INITIAL: "최초 등록", IN: "입고", OUT: "출고" };

function StockMovement({ productId, onChanged }) {

  const [movements, setMovements] = useState([]);
  const [type, setType] = useState("IN");
  const [quantity, setQuantity] = useState("");
  const [sending, setSending] = useState(false);
  const [message, setMessage] = useState(null);

  // 요청 고유 번호: 응답을 못 받아 다시 눌러도 같은 번호를 보내 한 번만 처리되게 한다
  const [requestId, setRequestId] = useState(() => crypto.randomUUID());

  useEffect(() => {
    axios.get("/api/products/" + productId + "/movements")
      .then((res) => setMovements(res.data))
      .catch((err) => setMessage({ ok: false, text: errorMessage(err) }));
  }, [productId]);

  // 내용을 바꾸면 새로운 요청이므로 번호도 새로 만든다
  const changeType = (e) => {
    setType(e.target.value);
    setRequestId(crypto.randomUUID());
  };
  const changeQuantity = (e) => {
    setQuantity(e.target.value);
    setRequestId(crypto.randomUUID());
  };

  const submitMovement = (e) => {

    e.preventDefault();
    setSending(true);
    setMessage(null);

    axios.post("/api/products/" + productId + "/movements", { requestId, type, quantity: Number(quantity) })
      .then((res) => {
        setMessage({ ok: true, text: `${typeNames[type]} ${quantity}개를 처리했습니다. 현재 재고는 ${res.data.balanceAfter}개입니다.` });
        setQuantity("");
        setRequestId(crypto.randomUUID());
        onChanged(res.data.balanceAfter);

        return axios.get("/api/products/" + productId + "/movements")
          .then((list) => setMovements(list.data));
      })
      .catch((err) => setMessage({ ok: false, text: errorMessage(err) }))
      .finally(() => setSending(false));
  };

  return (
    <div className="detail-section">

      <h3>입출고</h3>

      <form className="movement-form" onSubmit={submitMovement}>

        <select aria-label="입출고 구분" value={type} onChange={changeType}>
          <option value="IN">입고</option>
          <option value="OUT">출고</option>
        </select>

        <input type="number" aria-label="수량" placeholder="수량" min="1" max="1000000" required
          value={quantity} onChange={changeQuantity}/>

        <button type="submit" disabled={sending}>처리</button>
      </form>

      {message && (
        <p role="status" className={message.ok ? "movement-message ok" : "movement-message fail"}>
          {message.text}
        </p>
      )}

      <table className="movement-table">
        <thead>
          <tr>
            <th>일시</th>
            <th>구분</th>
            <th>수량</th>
            <th>처리 후 재고</th>
            <th>담당자</th>
          </tr>
        </thead>
        <tbody>
          {movements.map((movement) => (
            <tr key={movement.id}>
              <td>{movement.createdAt.slice(0, 19).replace("T", " ")}</td>
              <td>{typeNames[movement.type]}</td>
              <td>{movement.type === "OUT" ? "-" : "+"}{movement.quantity}</td>
              <td>{movement.balanceAfter}</td>
              <td>{movement.memberName}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default StockMovement;
