package com.nishikatakagi.ProductDigital.dto;

import org.springframework.security.core.parameters.P;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRegisterRequestDto {
    @NotEmpty(message = "Tên đăng nhập không được để trống")
    // ten dang nhap khong co khoang trang va do dai tu 6 den 20 ky tu
    @Pattern(regexp = "^[a-zA-Z0-9]{6,20}$", message = "Tên đăng nhập không hợp lệ")
    String username;
    @NotEmpty(message = "Tên không được để trống")
    // ten khong chua so hoac ky tu dac biet
    @Pattern(regexp = "^[a-zA-Z]*$", message = "Tên không được chứa số hoặc ký tự đặc biệt")
    String firstname;
    @Pattern(regexp = "^[a-zA-Z]*$", message = "Họ không được chứa số hoặc ký tự đặc biệt")
    String lastname;
    @NotEmpty(message = "Email không được để trống")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Email không đúng định dạng")
    String email;
    @Pattern(regexp = "^[0-9]*$", message = "Số điện thoại không đúng định dạng")
    String phone;
    @Size(min = 8, message = "Mât khẩu phải có ít nhất 8 ký tự")
    @NotEmpty(message = "Password is required")
    //mat khau khong chua khoang trang
    @Pattern(regexp = "^[^\\s]*$", message = "Mật khẩu không được chứa khoảng trắng")
    String password;
    String repassword;
    String captcha;

    public UserRegisterRequestDto() {
        password = null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRepassword() {
        return repassword;
    }

    public void setRepassword(String repassword) {
        this.repassword = repassword;
    }

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }

}
