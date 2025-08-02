package com.nishikatakagi.ProductDigital.repository;

import com.nishikatakagi.ProductDigital.model.Advertisement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AdvertisementRepository extends JpaRepository<Advertisement, Integer> {
    List<Advertisement> findAllByOrderByIdDesc();
    Advertisement findById(int id);
    
    @Query("SELECT a FROM Advertisement a WHERE a.isActive = true AND a.startDate <= :currentDate AND a.endDate >= :currentDate")
    List<Advertisement> findActiveAdsByDate(Date currentDate);
}