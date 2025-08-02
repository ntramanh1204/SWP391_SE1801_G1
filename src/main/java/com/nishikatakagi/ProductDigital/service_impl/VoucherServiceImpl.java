package com.nishikatakagi.ProductDigital.service_impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.model.Voucher;
import com.nishikatakagi.ProductDigital.repository.VoucherRepository;
import com.nishikatakagi.ProductDigital.service.VoucherService;
@Service
public class VoucherServiceImpl implements VoucherService {

    @Autowired
    VoucherRepository voucherRepository;

    @Override
    public List<Voucher> getAllVouchers() {
        return voucherRepository.findAll();
    }

    @Override
    public void saveVoucher(Voucher voucher) {
        voucherRepository.save(voucher);
    }

    @Override
    public Voucher getVoucherById(Integer id) {
        return voucherRepository.findById(id).get();
    }

    
    
}
