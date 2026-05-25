package com.example.session10_ex4.controller;

import com.example.session10_ex4.dto.ApplyPromoDTO;
import com.example.session10_ex4.dto.PromotionDTO;
import com.example.session10_ex4.model.Order;
import com.example.session10_ex4.model.Promotion;
import com.example.session10_ex4.service.PromotionService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/promo")
@Slf4j
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /**
     * POST /api/promo
     * Tạo mới một chương trình khuyến mãi.
     * Yêu cầu kích hoạt Validation dữ liệu đầu vào (@Valid).
     * Nếu Validation thất bại → MethodArgumentNotValidException → GlobalExceptionHandler xử lý.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPromotion(@Valid @RequestBody PromotionDTO promotionDTO) {
        log.info("Nhận request POST tạo mới chương trình khuyến mãi. Dữ liệu: {}", promotionDTO);

        Promotion promotion = promotionService.createPromotion(promotionDTO);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Tạo chương trình khuyến mãi thành công!");
        response.put("data", promotion);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/promo/apply
     * Áp dụng mã giảm giá cho đơn hàng, tính toán lại tiền và cập nhật trạng thái đơn.
     * Mọi Exception được GlobalExceptionHandler bắt và xử lý tập trung.
     */
    @PostMapping("/apply")
    public ResponseEntity<Map<String, Object>> applyPromotion(@Valid @RequestBody ApplyPromoDTO applyPromoDTO) {
        log.info("Nhận request POST áp dụng mã khuyến mãi. Dữ liệu: {}", applyPromoDTO);

        Order updatedOrder = promotionService.applyPromotion(applyPromoDTO);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Áp dụng mã khuyến mãi thành công!");
        response.put("data", updatedOrder);

        return ResponseEntity.ok(response);
    }
}
