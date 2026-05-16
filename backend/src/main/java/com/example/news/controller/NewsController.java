package com.example.news.controller;

import com.example.news.entity.News;
import com.example.news.service.FileService;
import com.example.news.service.NewsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/news")
public class NewsController {

    private final NewsService newsService;
    private final FileService fileService;

    public NewsController(NewsService newsService, FileService fileService) {
        this.newsService = newsService;
        this.fileService = fileService;
    }

    @GetMapping
    public String listNews(@RequestParam(required = false) String title,
                           @RequestParam(required = false) String category,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<News> newsPage = newsService.findNews(title, category, PageRequest.of(page, 10, Sort.by("createdAt").descending()));
        
        model.addAttribute("newsPage", newsPage);
        model.addAttribute("title", title);
        model.addAttribute("category", category);
        return "news/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("news", new News());
        return "news/form";
    }

    @PostMapping("/save")
    public String saveNews(@ModelAttribute News news, 
                           @RequestParam("coverImageFile") MultipartFile file) {
        if (news.getId() != null) {
            News existing = newsService.getNewsById(news.getId());
            news.setAuthor(existing.getAuthor());
            news.setCreatedAt(existing.getCreatedAt()); // Preserve creation time
            
            if (file.isEmpty()) {
                news.setCoverImage(existing.getCoverImage());
            } else {
                String filePath = fileService.storeFile(file);
                news.setCoverImage(filePath);
            }
        } else if (!file.isEmpty()) {
             String filePath = fileService.storeFile(file);
             news.setCoverImage(filePath);
        }

        newsService.saveNews(news);
        return "redirect:/news";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        News news = newsService.getNewsById(id);
        model.addAttribute("news", news);
        return "news/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return "redirect:/news";
    }

    @PostMapping("/delete/batch")
    public String deleteBatch(@RequestParam("ids") java.util.List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            newsService.deleteNewsBatch(ids);
        }
        return "redirect:/news";
    }

    @GetMapping("/view/{id}")
    public String viewNews(@PathVariable Long id, Model model) {
        News news = newsService.getNewsById(id);
        model.addAttribute("news", news);
        return "news/detail";
    }
}
