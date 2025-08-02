package com.nishikatakagi.ProductDigital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nishikatakagi.ProductDigital.model.CustomerVoucher;
import com.nishikatakagi.ProductDigital.model.User;

@Repository
public interface CustomerVoucherRepository extends JpaRepository<CustomerVoucher, Integer> {

    List<CustomerVoucher> getCustomerVouchersByUser(User user);

    CustomerVoucher getCustomerVoucherById(Integer id);
    
}
