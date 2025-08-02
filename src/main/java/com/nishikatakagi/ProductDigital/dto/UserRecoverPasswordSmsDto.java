package com.nishikatakagi.ProductDigital.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserRecoverPasswordSmsDto {
    @NotEmpty(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^\\+?[0-9]{10,14}$", message = "Số điện thoại không đúng định dạng")
    private String phone;
}