package com.nishikatakagi.ProductDigital.service;

import java.util.List;

import com.nishikatakagi.ProductDigital.model.Voucher;

public interface VoucherService {

    List<Voucher> getAllVouchers();

    void saveVoucher(Voucher voucher);

    Voucher getVoucherById(Integer id);

    
}
