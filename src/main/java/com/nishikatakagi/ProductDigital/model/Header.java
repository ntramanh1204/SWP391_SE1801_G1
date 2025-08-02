package com.nishikatakagi.ProductDigital.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "headers")
@EntityListeners(AuditingEntityListener.class)
public class Header {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Title không được để trống")
    @Size(max = 50, message = "Title không được quá 50 ký tự")
    @Pattern(regexp = "^\\S.*", message = "Title không được có khoảng trắng ở đầu")
    private String title;
    @NotBlank(message = "URL không được để trống")
    @Pattern(regexp = "^(http|https)://.*$", message = "URL phải đúng định dạng")
    private String url;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Getters and Setters
}
