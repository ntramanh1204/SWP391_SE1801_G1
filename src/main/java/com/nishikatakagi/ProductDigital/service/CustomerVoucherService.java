package com.nishikatakagi.ProductDigital.service;

import java.util.List;

import com.nishikatakagi.ProductDigital.model.CustomerVoucher;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.model.Voucher;

public interface CustomerVoucherService {

    List<CustomerVoucher> getCustomerVouchersByUser(User user);

    CustomerVoucher getCustomerVoucherById(Integer id);

    void saveCustomerVoucher(CustomerVoucher customerVoucher);
    
}
