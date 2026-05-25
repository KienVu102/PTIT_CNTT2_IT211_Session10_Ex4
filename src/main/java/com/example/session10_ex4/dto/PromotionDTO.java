package com.example.session10_ex4.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PromotionDTO {

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    private String code;

    @NotNull(message = "Phần trăm giảm giá không được để trống")
    @Min(value = 1, message = "Phần trăm giảm giá phải từ 1% trở lên")
    @Max(value = 100, message = "Phần trăm giảm giá không được vượt quá 100%")
    private Integer discountPercent;

    @NotNull(message = "Trạng thái kích hoạt không được để trống")
    private Boolean isActive;
}
