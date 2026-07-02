package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.Blog;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface BlogService {
    List<Blog> getBlogsList();
    SaResult detailById(Long id);
    SaResult detailBySlug(String slug);
    SaResult createBlog(Blog blog);
    SaResult updateBlog(Blog blog);
    SaResult deleteBlog(Long id);
    SaResult uploadFile(MultipartFile file, String type);
    SaResult uploadBatch(MultipartFile[] files, String type);
    SaResult generateSummary(String content);
}
