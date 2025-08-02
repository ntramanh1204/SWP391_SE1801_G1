package com.nishikatakagi.ProductDigital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nishikatakagi.ProductDigital.model.Voucher;

public interface VoucherRepository extends JpaRepository<Voucher, Integer> {
    
}
