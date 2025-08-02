package com.nishikatakagi.ProductDigital.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.model.News;

@Service
public interface NewsService{
    List<News> findAll();
    News findById(int id);
    News save(News news);
    void deleteById(int id);
    List<News> findAllSortedByDateDescending();
}
