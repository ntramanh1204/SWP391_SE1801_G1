package com.nishikatakagi.ProductDigital.service_impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.model.News;
import com.nishikatakagi.ProductDigital.repository.NewsRepository;
import com.nishikatakagi.ProductDigital.service.NewsService;

@Service
public class NewsServiceImpl implements NewsService {

    private final String UPLOAD_DIR = "src/main/resources/static/assets/images/news/";

    @Autowired
    private NewsRepository newsRepository;

    @Override
    public List<News> findAll() {
        return newsRepository.findAllByOrderByIdDesc();
    }

    @Override
    public News findById(int id) {
        return newsRepository.findById(id);
    }

    @Override
    public News save(News news) {
        return newsRepository.save(news);
    }

    @Override
    public void deleteById(int id) {
        News news = newsRepository.findById(id);
        if (news != null) {
            // Check if the image is a local file before attempting to delete
            if (news.getImage() != null && !news.getImage().isEmpty() && !isValidImageUrl(news.getImage())) {
                String imagePath = UPLOAD_DIR + news.getImage();
                try {
                    Path path = Paths.get(imagePath);
                    if (Files.exists(path)) {
                        Files.delete(path);
                    }
                } catch (IOException e) {
                    // Handle image deletion errors (log or re-throw)
                    throw new RuntimeException("Error deleting image for news with ID: " + id, e);
                }
            }
            newsRepository.deleteById(id); // Delete the news record
        } else {
            throw new RuntimeException("News not found"); // Or handle it differently
        }
    }

    // (You may want to reuse the existing method)
    private boolean isValidImageUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    @Override
    public List<News> findAllSortedByDateDescending() {
        return newsRepository.findAllByOrderByDateDesc();
    }
}
