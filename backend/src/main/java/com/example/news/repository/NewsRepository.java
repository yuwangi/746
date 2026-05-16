package com.example.news.repository;

import com.example.news.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsRepository extends JpaRepository<News, Long> {
    
    @Query("SELECT n FROM News n WHERE " +
           "(:title IS NULL OR n.title LIKE %:title%) AND " +
           "(:category IS NULL OR n.category = :category)")
    Page<News> findByTitleAndCategory(@Param("title") String title, 
                                      @Param("category") String category, 
                                      Pageable pageable);
}
