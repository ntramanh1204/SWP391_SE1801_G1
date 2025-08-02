package com.nishikatakagi.ProductDigital.service_impl;

import com.nishikatakagi.ProductDigital.model.Advertisement;
import com.nishikatakagi.ProductDigital.repository.AdvertisementRepository;
import com.nishikatakagi.ProductDigital.service.AdvertisementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AdvertisementServiceImpl implements AdvertisementService {

    @Autowired
    private AdvertisementRepository advertisementRepository;

    @Override
    public List<Advertisement> findAll() {
        return advertisementRepository.findAllByOrderByIdDesc();
    }

    @Override
    public Advertisement findById(int id) {
        return advertisementRepository.findById(id);
    }

    @Override
    public Advertisement save(Advertisement advertisement) {
        return advertisementRepository.save(advertisement);
    }

    @Override
    public void deleteById(int id) {
        advertisementRepository.deleteById(id);
    }

    @Override
    public List<Advertisement> findActiveAdsByDate() {
        return advertisementRepository.findActiveAdsByDate(new Date());
    }
}