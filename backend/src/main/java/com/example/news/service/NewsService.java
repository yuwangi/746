package com.example.news.service;

import com.example.news.entity.News;
import com.example.news.entity.User;
import com.example.news.repository.NewsRepository;
import com.example.news.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    public NewsService(NewsRepository newsRepository, UserRepository userRepository) {
        this.newsRepository = newsRepository;
        this.userRepository = userRepository;
    }

    public Page<News> findNews(String title, String category, Pageable pageable) {
        title = (title == null || title.isEmpty()) ? null : title;
        category = (category == null || category.isEmpty() || "all".equals(category)) ? null : category;
        return newsRepository.findByTitleAndCategory(title, category, pageable);
    }

    public News getNewsById(Long id) {
        return newsRepository.findById(id).orElseThrow(() -> new RuntimeException("未找到该新闻"));
    }

    @Transactional
    public void saveNews(News news) {
        if (news.getId() == null) {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            news.setAuthor(user);
        }
        newsRepository.save(news);
    }

    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }

    @Transactional
    public void deleteNewsBatch(java.util.List<Long> ids) {
        newsRepository.deleteAllByIdInBatch(ids);
    }
}
