// 서버가 보낸 안내 문구를 꺼낸다. 응답이 없으면 연결 문제로 안내한다.
export function errorMessage(err) {
  return err.response?.data?.message || "서버에 연결하지 못했습니다. 잠시 후 다시 시도하세요.";
}
