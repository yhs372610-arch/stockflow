package com.example.react_project_server.config;

import com.example.react_project_server.dto.BoardRequest;
import com.example.react_project_server.dto.ProductCreateRequest;
import com.example.react_project_server.dto.SignupRequest;
import com.example.react_project_server.dto.StockMovementRequest;
import com.example.react_project_server.entity.Member;
import com.example.react_project_server.entity.MovementType;
import com.example.react_project_server.entity.Product;
import com.example.react_project_server.repository.MemberRepository;
import com.example.react_project_server.service.BoardService;
import com.example.react_project_server.service.MemberService;
import com.example.react_project_server.service.ProductService;
import com.example.react_project_server.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** demo 프로필에서만 시연용 데이터를 넣는다. 회원이 한 명이라도 있으면 아무것도 하지 않는다. */
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataLoader implements CommandLineRunner {
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final ProductService productService;
    private final StockService stockService;
    private final BoardService boardService;

    @Override
    public void run(String... args) {
        if (memberRepository.count() > 0) {
            return;
        }
        memberService.signup(new SignupRequest("demo", "demo-1234", "시연계정"));
        Member demo = memberRepository.findByUsername("demo");

        product(demo, "SEN-001", "산업용 온도 센서", "센서", "A-01", 120, 30);
        product(demo, "SEN-002", "근접 센서", "센서", "A-02", 18, 25);
        product(demo, "MOT-001", "서보 모터", "모터", "B-01", 40, 10);
        product(demo, "EQP-001", "핸드 스캐너", "장비", "C-01", 7, 5);
        Product box = product(demo, "PKG-001", "택배 상자(중)", "포장재", "D-01", 300, 100);

        move(demo, box, MovementType.OUT, 220);
        move(demo, box, MovementType.IN, 50);

        boardService.insert(new BoardRequest("근접 센서 발주 요청", "SEN-002 재고가 안전재고보다 적습니다. 발주 부탁드립니다."),
                demo.getId(), demo.getName());
    }

    private Product product(Member member, String sku, String name, String category, String location,
                            int quantity, int minQuantity) {
        return productService.insert(
                new ProductCreateRequest(sku, name, category, location, quantity, minQuantity),
                member.getId(), member.getName());
    }

    private void move(Member member, Product product, MovementType type, int quantity) {
        stockService.move(product.getId(), new StockMovementRequest(UUID.randomUUID().toString(), type, quantity),
                member.getId(), member.getName());
    }
}
