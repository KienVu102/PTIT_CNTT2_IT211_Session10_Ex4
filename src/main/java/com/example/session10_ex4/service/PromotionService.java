package com.example.session10_ex4.service;

import com.example.session10_ex4.dto.ApplyPromoDTO;
import com.example.session10_ex4.dto.PromotionDTO;
import com.example.session10_ex4.exception.BusinessException;
import com.example.session10_ex4.model.Order;
import com.example.session10_ex4.model.Promotion;
import com.example.session10_ex4.repository.OrderRepository;
import com.example.session10_ex4.repository.PromotionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    public PromotionService(PromotionRepository promotionRepository,
                            OrderRepository orderRepository) {
        this.promotionRepository = promotionRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Tạo mới một chương trình khuyến mãi.
     * Validation đầu vào đã được xử lý tại tầng Controller thông qua @Valid.
     */
    @Transactional
    public Promotion createPromotion(PromotionDTO dto) {
        log.info("Bắt đầu tạo chương trình khuyến mãi mới. Code: {}, Giảm: {}%, Kích hoạt: {}",
                dto.getCode(), dto.getDiscountPercent(), dto.getIsActive());

        try {
            Promotion promotion = new Promotion();
            promotion.setCode(dto.getCode());
            promotion.setDiscountPercent(dto.getDiscountPercent());
            promotion.setIsActive(dto.getIsActive());

            Promotion savedPromotion = promotionRepository.save(promotion);
            log.info("Tạo chương trình khuyến mãi thành công! ID: {}, Code: {}", savedPromotion.getId(), savedPromotion.getCode());
            return savedPromotion;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo chương trình khuyến mãi: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Áp dụng mã giảm giá cho đơn hàng.
     * Bẫy dữ liệu:
     *   - promoCode = "EXPIRED" → ném BusinessException (HTTP 400, Log WARN)
     *   - promoCode = "CRASH"   → ném NullPointerException (HTTP 500, Log ERROR)
     */
    @Transactional
    public Order applyPromotion(ApplyPromoDTO dto) {
        Long orderId = dto.getOrderId();
        String promoCode = dto.getPromoCode();

        log.info("Bắt đầu áp dụng mã khuyến mãi. OrderID: {}, PromoCode: {}", orderId, promoCode);

        try {
            // ===== BẪY DỮ LIỆU 1: Mã "EXPIRED" - Mô phỏng mã hết hạn =====
            if ("EXPIRED".equalsIgnoreCase(promoCode)) {
                String msg = "Mã khuyến mãi '" + promoCode + "' đã hết hạn hoặc bị vô hiệu hóa!";
                log.warn("Bẫy dữ liệu kích hoạt (WARN): {}", msg);
                throw new BusinessException("PROMO_INVALID", msg);
            }

            // ===== BẪY DỮ LIỆU 2: Mã "CRASH" - Mô phỏng lỗi hệ thống nghiêm trọng =====
            if ("CRASH".equalsIgnoreCase(promoCode)) {
                log.error("Bẫy dữ liệu kích hoạt (ERROR): Mã 'CRASH' gây ra NullPointerException!");
                throw new NullPointerException("Simulated system crash - NullPointerException triggered by promoCode 'CRASH'");
            }

            // Kiểm tra đơn hàng tồn tại
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> {
                        String msg = "Không tìm thấy đơn hàng với ID: " + orderId;
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException("ORDER_NOT_FOUND", msg);
                    });

            // Kiểm tra mã khuyến mãi tồn tại trong DB
            Promotion promotion = promotionRepository.findByCode(promoCode)
                    .orElseThrow(() -> {
                        String msg = "Mã khuyến mãi '" + promoCode + "' không tồn tại trong hệ thống!";
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException("PROMO_INVALID", msg);
                    });

            // Kiểm tra mã khuyến mãi còn hoạt động
            if (!promotion.getIsActive()) {
                String msg = "Mã khuyến mãi '" + promoCode + "' đã bị vô hiệu hóa (isActive = false)!";
                log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                throw new BusinessException("PROMO_INVALID", msg);
            }

            // Tính toán số tiền được giảm
            Double totalAmount = order.getTotalAmount();
            Double discountAmount = totalAmount * promotion.getDiscountPercent() / 100.0;
            Double finalAmount = totalAmount - discountAmount;

            // Cập nhật đơn hàng
            order.setDiscountAmount(discountAmount);
            order.setFinalAmount(finalAmount);
            Order savedOrder = orderRepository.save(order);

            log.info("Áp dụng mã khuyến mãi thành công! OrderID: {}, PromoCode: {}, Giảm: {}%, " +
                            "Tổng tiền: {}, Tiền giảm: {}, Thanh toán cuối: {}",
                    orderId, promoCode, promotion.getDiscountPercent(),
                    totalAmount, discountAmount, finalAmount);

            return savedOrder;
        } catch (BusinessException e) {
            // Re-throw để GlobalExceptionHandler xử lý (HTTP 400)
            throw e;
        } catch (NullPointerException e) {
            // Re-throw để GlobalExceptionHandler xử lý (HTTP 500)
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi áp dụng mã khuyến mãi: {}", e.getMessage(), e);
            throw e;
        }
    }
}
