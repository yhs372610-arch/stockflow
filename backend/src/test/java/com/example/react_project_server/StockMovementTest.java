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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

/** 입출고 수량과 이력의 일치, 중복 요청, 동시 요청을 검증한다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class StockMovementTest {

    @LocalServerPort
    int port;
    @Autowired
    JdbcTemplate jdbc;

    ApiClient user;

    @BeforeEach
    void setUp() throws Exception {
        user = ApiClient.loggedIn(port);
    }

    long createProduct(int quantity) throws Exception {
        return user.post("/api/products/insert", Map.of("sku", ApiClient.unique("STK"), "name", "서보 모터",
                "quantity", quantity, "minQuantity", 5)).json().get("id").asLong();
    }

    Response move(long productId, String type, int quantity, String requestId) throws Exception {
        return user.post("/api/products/" + productId + "/movements",
                Map.of("requestId", requestId, "type", type, "quantity", quantity));
    }

    static String newRequestId() {
        return UUID.randomUUID().toString();
    }

    int quantity(long productId) {
        return jdbc.queryForObject("select quantity from products where id = ?", Integer.class, productId);
    }

    int movementCount(long productId) {
        return jdbc.queryForObject("select count(*) from stock_movements where product_id = ?", Integer.class, productId);
    }

    /** 이력을 처음부터 다시 계산해 각 줄의 잔량과 현재 재고가 모두 맞는지 확인한다. */
    void assertHistoryMatchesStock(long productId) {
        int balance = 0;
        for (Map<String, Object> row : jdbc.queryForList(
                "select type, quantity, balance_after from stock_movements where product_id = ? order by id", productId)) {
            int quantity = ((Number) row.get("quantity")).intValue();
            balance += row.get("type").equals("OUT") ? -quantity : quantity;
            assertThat(((Number) row.get("balance_after")).intValue()).isEqualTo(balance);
        }
        assertThat(quantity(productId)).isEqualTo(balance);
    }

    @Test
    @DisplayName("입고와 출고가 재고와 이력에 함께 반영된다")
    void movementUpdatesStockAndHistory() throws Exception {
        long id = createProduct(10);
        assertThat(move(id, "IN", 5, newRequestId()).json().get("balanceAfter").asInt()).isEqualTo(15);
        assertThat(move(id, "OUT", 12, newRequestId()).json().get("balanceAfter").asInt()).isEqualTo(3);
        assertThat(movementCount(id)).isEqualTo(3);
        assertThat(user.get("/api/products/" + id + "/movements").json().get(0).get("type").asString()).isEqualTo("OUT");
        assertHistoryMatchesStock(id);
    }

    @Test
    @DisplayName("재고보다 많이 출고하면 409를 받고 재고와 이력은 그대로다")
    void cannotShipMoreThanStock() throws Exception {
        long id = createProduct(3);
        assertThat(move(id, "OUT", 4, newRequestId()).status()).isEqualTo(409);
        assertThat(quantity(id)).isEqualTo(3);
        assertThat(movementCount(id)).isEqualTo(1);
    }

    @Test
    @DisplayName("같은 요청이 두 번 와도 한 번만 처리하고 같은 결과를 돌려준다")
    void repeatedRequestIsProcessedOnce() throws Exception {
        long id = createProduct(10);
        String requestId = newRequestId();
        Response first = move(id, "OUT", 4, requestId);
        Response second = move(id, "OUT", 4, requestId);
        assertThat(second.status()).isEqualTo(200);
        assertThat(second.json().get("id").asLong()).isEqualTo(first.json().get("id").asLong());
        assertThat(quantity(id)).isEqualTo(6);
        assertHistoryMatchesStock(id);
    }

    @Test
    @DisplayName("같은 요청 20개가 동시에 와도 한 번만 처리한다")
    void concurrentDuplicatesAreProcessedOnce() throws Exception {
        long id = createProduct(100);
        String requestId = newRequestId();
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tasks.add(() -> move(id, "OUT", 10, requestId).status());
        }
        assertThat(ApiClient.runTogether(tasks)).containsOnly(200);
        assertThat(quantity(id)).isEqualTo(90);
        assertThat(movementCount(id)).isEqualTo(2);
        assertHistoryMatchesStock(id);
    }

    @Test
    @DisplayName("같은 요청 번호를 다른 내용이나 다른 상품에 쓰면 409를 받는다")
    void requestIdCannotBeReusedForAnotherRequest() throws Exception {
        long id = createProduct(10);
        long other = createProduct(10);
        String requestId = newRequestId();
        move(id, "OUT", 1, requestId);
        assertThat(move(id, "OUT", 2, requestId).status()).isEqualTo(409);
        assertThat(move(other, "OUT", 1, requestId).status()).isEqualTo(409);
        assertThat(quantity(id)).isEqualTo(9);
        assertThat(quantity(other)).isEqualTo(10);
    }

    @Test
    @DisplayName("재고 50개에 1개씩 100건을 동시에 출고하면 정확히 50건만 성공한다")
    void concurrentShipmentsNeverOversell() throws Exception {
        long id = createProduct(50);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            tasks.add(() -> move(id, "OUT", 1, newRequestId()).status());
        }
        List<Integer> statuses = ApiClient.runTogether(tasks);
        assertThat(statuses).filteredOn(status -> status == 200).hasSize(50);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(50);
        assertThat(quantity(id)).isZero();
        assertHistoryMatchesStock(id);
    }

    @Test
    @DisplayName("입고·출고와 상품 정보 수정이 동시에 와도 재고가 사라지지 않는다")
    void productEditDoesNotLoseStock() throws Exception {
        long id = createProduct(100);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            int number = i;
            tasks.add(() -> move(id, "IN", 3, newRequestId()).status());
            tasks.add(() -> move(id, "OUT", 2, newRequestId()).status());
            tasks.add(() -> user.put("/api/products/update/" + id,
                    Map.of("name", "이름" + number, "minQuantity", number)).status());
        }
        assertThat(ApiClient.runTogether(tasks)).containsOnly(200);
        assertThat(quantity(id)).isEqualTo(120);
        assertThat(movementCount(id)).isEqualTo(41);
        assertHistoryMatchesStock(id);
    }

    @Test
    @DisplayName("0이나 음수 수량, INITIAL 유형, 잘못된 유형은 400을 받는다")
    void invalidMovementIsRejected() throws Exception {
        long id = createProduct(10);
        assertThat(move(id, "OUT", 0, newRequestId()).status()).isEqualTo(400);
        assertThat(move(id, "IN", -3, newRequestId()).status()).isEqualTo(400);
        assertThat(move(id, "INITIAL", 1, newRequestId()).status()).isEqualTo(400);
        assertThat(move(id, "RETURN", 1, newRequestId()).status()).isEqualTo(400);
        assertThat(quantity(id)).isEqualTo(10);
    }

    @Test
    @DisplayName("로그인하지 않으면 입출고할 수 없다")
    void anonymousCannotMoveStock() throws Exception {
        long id = createProduct(10);
        user = new ApiClient(port);
        assertThat(move(id, "OUT", 1, newRequestId()).status()).isEqualTo(401);
        assertThat(quantity(id)).isEqualTo(10);
    }

    @Test
    @DisplayName("입출고 이력이 있는 상품은 삭제할 수 없고, 없으면 삭제된다")
    void productWithHistoryCannotBeDeleted() throws Exception {
        long moved = createProduct(10);
        long unused = createProduct(10);
        move(moved, "OUT", 1, newRequestId());
        assertThat(user.delete("/api/products/delete/" + moved).status()).isEqualTo(409);
        assertThat(user.delete("/api/products/delete/" + unused).status()).isEqualTo(200);
        assertThat(movementCount(moved)).isEqualTo(2);
        assertThat(movementCount(unused)).isZero();
    }
}
