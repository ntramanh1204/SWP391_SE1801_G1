package com.nishikatakagi.ProductDigital.service_impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.model.CustomerVoucher;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.model.Voucher;
import com.nishikatakagi.ProductDigital.repository.CustomerVoucherRepository;
import com.nishikatakagi.ProductDigital.service.CustomerVoucherService;

@Service
public class CustomerVoucherServiceImpl implements CustomerVoucherService {

    @Autowired
    CustomerVoucherRepository customerVoucherRepository;

    @Override
    public List<CustomerVoucher> getCustomerVouchersByUser(User user) {
        return customerVoucherRepository.getCustomerVouchersByUser(user);
    }

    @Override
    public CustomerVoucher getCustomerVoucherById(Integer id) {
        return customerVoucherRepository.getCustomerVoucherById(id);
    }

    @Override
    public void saveCustomerVoucher(CustomerVoucher customerVoucher) {
        customerVoucherRepository.save(customerVoucher);
    }


    
}
