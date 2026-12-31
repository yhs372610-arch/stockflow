package com.example.react_project_server;

import com.example.react_project_server.ApiClient.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 원본 코드와 개선한 코드에 똑같이 돌리는 위험 검증 테스트.
 * 내부 클래스 대신 HTTP 요청과 DB 값만 확인하므로 수정 전 코드에도 그대로 실행할 수 있다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RiskVerificationTest {

    @LocalServerPort
    int port;
    @Autowired
    JdbcTemplate jdbc;

    ApiClient anonymous;
    ApiClient user;

    @BeforeEach
    void setUp() throws Exception {
        anonymous = new ApiClient(port);
        user = ApiClient.loggedIn(port);
    }

    static Map<String, Object> product(String sku) {
        return new HashMap<>(Map.of("sku", sku, "name", "온도 센서", "category", "센서",
                "location", "A-01", "quantity", 10, "minQuantity", 5));
    }

    long createProduct(String sku) throws Exception {
        return user.post("/api/products/insert", product(sku)).json().get("id").asLong();
    }

    int countSku(String sku) {
        return jdbc.queryForObject("select count(*) from products where sku = ?", Integer.class, sku);
    }

    @Test
    @DisplayName("01 권한: 로그인하지 않으면 상품을 등록할 수 없다")
    void anonymousCannotInsertProduct() throws Exception {
        String sku = ApiClient.unique("ANON");
        Response response = anonymous.post("/api/products/insert", product(sku));
        assertThat(countSku(sku)).isZero();
        assertThat(response.status()).isEqualTo(401);
    }

    @Test
    @DisplayName("02 권한: 로그인하지 않으면 상품을 수정하거나 삭제할 수 없다")
    void anonymousCannotChangeProduct() throws Exception {
        String sku = ApiClient.unique("KEEP");
        long id = createProduct(sku);
        Map<String, Object> changed = product(sku);
        changed.put("name", "변조");
        int updateStatus = anonymous.put("/api/products/update/" + id, changed).status();
        int deleteStatus = anonymous.delete("/api/products/delete/" + id).status();
        assertThat(countSku(sku)).isEqualTo(1);
        assertThat(updateStatus).isEqualTo(401);
        assertThat(deleteStatus).isEqualTo(401);
    }

    @Test
    @DisplayName("03 권한: 로그인하지 않으면 재고 목록을 볼 수 없다")
    void anonymousCannotReadProducts() throws Exception {
        assertThat(anonymous.get("/api/products/list").status()).isEqualTo(401);
    }

    @Test
    @DisplayName("04 권한: 로그인하지 않고 글을 쓰면 401을 받는다")
    void anonymousCannotWriteBoard() throws Exception {
        assertThat(anonymous.post("/api/boards/insert", Map.of("title", "제목", "content", "내용")).status())
                .isEqualTo(401);
    }

    @Test
    @DisplayName("05 권한: 다른 회원의 글을 수정하거나 삭제하면 403을 받고 글은 그대로다")
    void otherMemberCannotChangeBoard() throws Exception {
        long id = user.post("/api/boards/insert", Map.of("title", "원래 제목", "content", "내용"))
                .json().get("id").asLong();
        ApiClient other = ApiClient.loggedIn(port);
        int updateStatus = other.put("/api/boards/update/" + id, Map.of("title", "변조", "content", "변조")).status();
        int deleteStatus = other.delete("/api/boards/delete/" + id).status();
        assertThat(user.get("/api/boards/" + id).json().get("title").asString()).isEqualTo("원래 제목");
        assertThat(updateStatus).isEqualTo(403);
        assertThat(deleteStatus).isEqualTo(403);
    }

    @Test
    @DisplayName("06 보안: 비밀번호를 평문으로 저장하지 않는다")
    void passwordIsNotStoredAsPlainText() throws Exception {
        String username = ApiClient.unique("pw");
        anonymous.post("/api/members/signup", Map.of("username", username, "password", "plain-secret", "name", "회원"));
        String stored = jdbc.queryForObject("select password from members where username = ?", String.class, username);
        assertThat(stored).isNotEqualTo("plain-secret");
    }

    @Test
    @DisplayName("07 보안: 로그인하면 세션 ID가 바뀐다(세션 고정 방지)")
    void sessionIdChangesOnLogin() throws Exception {
        ApiClient client = ApiClient.loggedIn(port);
        String before = client.sessionId();
        String username = ApiClient.unique("fix");
        client.post("/api/members/signup", Map.of("username", username, "password", "test-pass-1", "name", "회원"));
        client.post("/api/members/login", Map.of("username", username, "password", "test-pass-1"));
        assertThat(before).isNotNull();
        assertThat(client.sessionId()).isNotEqualTo(before);
    }

    @Test
    @DisplayName("08 데이터: 등록 요청에 기존 id를 넣어도 기존 상품을 덮어쓰지 않는다")
    void insertDoesNotOverwriteExistingProduct() throws Exception {
        String sku = ApiClient.unique("ORIGIN");
        long id = createProduct(sku);
        Map<String, Object> attack = product(ApiClient.unique("ATTACK"));
        attack.put("id", id);
        attack.put("quantity", 9999);
        user.post("/api/products/insert", attack);
        Map<String, Object> row = jdbc.queryForMap("select sku, quantity from products where id = ?", id);
        assertThat(row.get("sku")).isEqualTo(sku);
        assertThat(row.get("quantity")).isEqualTo(10);
    }

    @Test
    @DisplayName("09 예외: 이미 있는 상품코드로 등록하면 409를 받는다")
    void duplicateSkuReturnsConflict() throws Exception {
        String sku = ApiClient.unique("DUP");
        createProduct(sku);
        assertThat(user.post("/api/products/insert", product(sku)).status()).isEqualTo(409);
    }

    @Test
    @DisplayName("10 예외: 음수 수량이나 빈 상품명은 400을 받고 저장되지 않는다")
    void invalidProductIsRejected() throws Exception {
        String sku = ApiClient.unique("BAD");
        Map<String, Object> negative = product(sku);
        negative.put("quantity", -5);
        Map<String, Object> blank = product(sku + "b");
        blank.put("name", " ");
        int negativeStatus = user.post("/api/products/insert", negative).status();
        int blankStatus = user.post("/api/products/insert", blank).status();
        assertThat(countSku(sku) + countSku(sku + "b")).isZero();
        assertThat(negativeStatus).isEqualTo(400);
        assertThat(blankStatus).isEqualTo(400);
    }

    @Test
    @DisplayName("11 예외: 없는 상품과 게시글은 404를 받는다")
    void missingResourceReturnsNotFound() throws Exception {
        assertThat(user.get("/api/products/999999999").status()).isEqualTo(404);
        assertThat(user.get("/api/boards/999999999").status()).isEqualTo(404);
        assertThat(user.delete("/api/products/delete/999999999").status()).isEqualTo(404);
    }

    @Test
    @DisplayName("12 데이터: 255자가 넘는 게시글 본문도 저장된다")
    void longBoardContentIsSaved() throws Exception {
        String content = "가".repeat(600);
        Response response = user.post("/api/boards/insert", Map.of("title", "긴 글", "content", content));
        assertThat(response.status()).isEqualTo(200);
        assertThat(response.json().get("content").asString()).hasSize(600);
    }

    @Test
    @DisplayName("13 예외: 비밀번호 없이 로그인하면 400을 받는다")
    void loginWithoutPasswordIsBadRequest() throws Exception {
        assertThat(anonymous.post("/api/members/login", Map.of("username", "nobody")).status()).isEqualTo(400);
    }

    @Test
    @DisplayName("14 예외: 아이디가 비어 있으면 가입할 수 없다")
    void blankSignupIsRejected() throws Exception {
        assertThat(anonymous.post("/api/members/signup", Map.of("username", " ", "password", "test-pass-1", "name", "회원"))
                .status()).isEqualTo(400);
    }

    @Test
    @DisplayName("15 동시성: 같은 아이디로 동시에 가입하면 한 명만 성공하고 서버 오류는 없다")
    void concurrentSignupCreatesOneMember() throws Exception {
        String username = ApiClient.unique("race");
        List<Callable<Integer>> tasks = IntStream.range(0, 20).<Callable<Integer>>mapToObj(i -> () ->
                new ApiClient(port).post("/api/members/signup",
                        Map.of("username", username, "password", "test-pass-1", "name", "회원")).status()).toList();
        List<Integer> statuses = ApiClient.runTogether(tasks);
        assertThat(jdbc.queryForObject("select count(*) from members where username = ?", Integer.class, username))
                .isEqualTo(1);
        assertThat(statuses).filteredOn(status -> status == 200).hasSize(1);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(19);
    }

    @Test
    @DisplayName("16 동시성: 같은 상품코드로 동시에 등록하면 하나만 성공하고 서버 오류는 없다")
    void concurrentInsertCreatesOneProduct() throws Exception {
        String sku = ApiClient.unique("RACE");
        List<Callable<Integer>> tasks = IntStream.range(0, 20).<Callable<Integer>>mapToObj(i -> () ->
                user.post("/api/products/insert", product(sku)).status()).toList();
        List<Integer> statuses = ApiClient.runTogether(tasks);
        assertThat(countSku(sku)).isEqualTo(1);
        assertThat(statuses).filteredOn(status -> status == 200).hasSize(1);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(19);
    }
}
