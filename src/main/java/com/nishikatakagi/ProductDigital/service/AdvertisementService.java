package com.nishikatakagi.ProductDigital.service;

import com.nishikatakagi.ProductDigital.model.Advertisement;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AdvertisementService {
    List<Advertisement> findAll();
    Advertisement findById(int id);
    Advertisement save(Advertisement advertisement);
    void deleteById(int id);
    List<Advertisement> findActiveAdsByDate();
}