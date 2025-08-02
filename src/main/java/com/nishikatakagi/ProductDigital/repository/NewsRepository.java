package com.nishikatakagi.ProductDigital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nishikatakagi.ProductDigital.model.News;

@Repository
public interface NewsRepository extends JpaRepository<News, Integer> {
    List<News> findAllByOrderByDateDesc();

    List<News> findAllByOrderByIdDesc();

    News findById(int id);
}
