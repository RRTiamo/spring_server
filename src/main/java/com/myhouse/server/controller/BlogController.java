package com.myhouse.server.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.Blog;
import com.myhouse.server.entity.Category;
import com.myhouse.server.mapper.BlogMapper;
import com.myhouse.server.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/blogs")
public class BlogController {

    @Autowired(required = false)
    private BlogMapper blogMapper;

    @Autowired(required = false)
    private SysConfigController sysConfigController;

    @Autowired(required = false)
    private CategoryMapper categoryMapper;

    @org.springframework.beans.factory.annotation.Value("${upload.type:local}")
    private String uploadType;

    @org.springframework.beans.factory.annotation.Value("${upload.minio.endpoint:}")
    private String minioEndpoint;

    @org.springframework.beans.factory.annotation.Value("${upload.minio.access-key:}")
    private String minioAccessKey;

    @org.springframework.beans.factory.annotation.Value("${upload.minio.secret-key:}")
    private String minioSecretKey;

    @org.springframework.beans.factory.annotation.Value("${upload.minio.bucket-name:}")
    private String minioBucketName;

    // In-memory mock database for fallback
    public static final List<Blog> mockBlogs = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(100);

    static {
        // Guide placeholder post
        Blog blogGuide = new Blog();
        blogGuide.setId(10L);
        blogGuide.setSlug("config-guide");
        blogGuide.setTitle("系统存储与图床配置指南");
        blogGuide.setSummary("如何配置本地存储、MinIO 以及七牛云 Kodo 图床，实现博客媒体文件的高速渲染与稳定存放。本文为博主占位指南，内容可在此处或后台文章管理中自由编辑修改。");
        blogGuide.setContent("### 系统存储与图床配置指南\n\n欢迎来到您的个人博客「生活档案馆」！为了让您的图片、封面图和日记照片能够快速稳定地渲染，系统支持了三种存储引擎。您可以在后台的「系统配置」中进行动态切换：\n\n#### 1. 本地服务器磁盘存储 (Local)\n- **说明**：无需任何额外配置，上传的文件将直接存放在后端服务器所在磁盘的 `uploads/` 目录中。\n- **适用场景**：本地开发、轻量化个人部署、服务器宽带充裕。\n- **注意**：如果您的前后台分离部署在不同的物理服务器上，可能需要配置反向代理来保证前台可以访问到服务端口上的 uploads 图片。\n\n#### 2. MinIO 私有化对象存储\n- **说明**：自建 of S3 兼容对象存储服务。在配置时，需要填入 Endpoint（服务访问端点）、AccessKey/SecretKey 和 BucketName。\n- **注意**：您在 MinIO 中创建的存储空间桶（Bucket），其 Access Policy 必须手动设置为 **Read-Only** 或 **Public**。否则，由于前端渲染图片时无法带上鉴权签名，会导致图片裂图、加载失败（HTTP 403 Access Denied）。\n\n#### 3. 七牛云 Kodo 图床\n- **说明**：国内老牌的高速对象存储服务，带有出色的 CDN 加速域名。\n- **适用场景**：公网正式线上环境，对图片加载速度有较高要求。\n- **参数说明**：\n  - **Access Key / Secret Key**：在七牛云个人中心的「密钥管理」中获取。\n  - **Bucket Name**：您在七牛云创建的存储空间桶名。\n  - **加速访问域名**：必须以 `http://` 或 `https://` 开头，并且以 `/` 结尾。例如 `http://cdn.yourdomain.com/`，以便系统正确拼接出绝对 CDN URL。\n\n---\n*博主注：本指南文章仅用于占位，您可以在后台的「文章管理」中直接搜索并编辑本文，撰写属于您的存储配置或系统运维手记。*");
        blogGuide.setAuthor("admin");
        blogGuide.setCreateTime(LocalDateTime.now().minusDays(10));
        blogGuide.setUpdateTime(LocalDateTime.now());
        blogGuide.setViews(1);
        blogGuide.setTags("指南,图床,配置");
        blogGuide.setCategoryId(7L); // 思考
        blogGuide.setMood("thoughtful");
        blogGuide.setCover("/assets/writing-camera.png");
        blogGuide.setVisibility("public");
        mockBlogs.add(blogGuide);

        // Initial fallback seed data (2 articles)
        Blog blog1 = new Blog();
        blog1.setId(1L);
        blog1.setSlug("tokyo-rainy-night");
        blog1.setTitle("某一天的东京雨夜");
        blog1.setSummary("东京的雨在晚上八点开始下大。新宿街头的霓虹被水汽模糊成一团团暖色调的色块，我们在一家窄小的黑胶唱片店里避雨。");
        blog1.setContent("这是我们在东京的第五天。\n雨在晚上八点毫无预兆地开始下大。新宿街头的霓虹灯在湿滑的柏油路面上折射出绚烂而模糊的影，行人们行色匆匆，而我们在一把透明雨伞下，走进了那家窄小、隐秘的黑胶唱片店。");
        blog1.setAuthor("admin");
        blog1.setCreateTime(LocalDateTime.now().minusDays(5));
        blog1.setUpdateTime(LocalDateTime.now().minusDays(5));
        blog1.setViews(124);
        blog1.setTags("旅行,东京,雨夜");
        blog1.setCategoryId(3L); // 旅行 (恋爱子类)
        blog1.setMood("quiet");
        blog1.setCover("/assets/writing-tokyo.png");
        blog1.setVisibility("private");
        mockBlogs.add(blog1);

        Blog blog2 = new Blog();
        blog2.setId(2L);
        blog2.setSlug("analog-photography-thoughts");
        blog2.setTitle("银盐的温度：关于胶片与时间的低语");
        blog2.setSummary("为什么在数码像素高达一亿的今天，我们依然着迷于 36 张快门限制 of 银盐胶片？");
        blog2.setContent("每当我拉下 Leica M6 的快门扳手，听到那声清脆、干脆的“咔哒”，我都觉得自己在物理意义上挽留了时间。");
        blog2.setAuthor("admin");
        blog2.setCreateTime(LocalDateTime.now().minusDays(2));
        blog2.setUpdateTime(LocalDateTime.now());
        blog2.setViews(89);
        blog2.setTags("摄影,胶片,思考");
        blog2.setCategoryId(7L); // 思考
        blog2.setMood("thoughtful");
        blog2.setCover("/assets/writing-camera.png");
        blog2.setVisibility("public");
        mockBlogs.add(blog2);
    }

    private void mapBlogCategory(Blog blog) {
        if (blog == null) return;
        Long catId = blog.getCategoryId();
        if (catId != null && catId > 0) {
            Category category = findCategoryById(catId);
            if (category != null) {
                blog.setCategory(category.getName());
            } else {
                blog.setCategory(null);
            }
        } else {
            blog.setCategory(null);
        }
    }

    private Category findCategoryById(Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && categoryMapper != null) {
            try {
                return categoryMapper.selectById(id);
            } catch (Exception e) {
                System.err.println("Find category by ID failed: " + e.getMessage());
            }
        }
        // Fallback search in memory mockCategories list
        return CategoryController.mockCategories.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Get article list (anonymous access allowed)
    @GetMapping("/list")
    public SaResult list() {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                List<Blog> list = blogMapper.selectList(new QueryWrapper<Blog>().orderByDesc("create_time"));
                list.forEach(this::mapBlogCategory);
                return SaResult.data(list);
            } catch (Exception e) {
                System.err.println("Database list query failed, falling back to mock list. " + e.getMessage());
            }
        }
        mockBlogs.forEach(this::mapBlogCategory);
        return SaResult.data(mockBlogs);
    }

    // Get article detail by ID (anonymous access allowed)
    @GetMapping("/detail/{id}")
    public SaResult detail(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                Blog blog = blogMapper.selectById(id);
                if (blog != null) {
                    blog.setViews(blog.getViews() + 1);
                    blogMapper.updateById(blog);
                    mapBlogCategory(blog);
                    return SaResult.data(blog);
                }
            } catch (Exception e) {
                System.err.println("Database detail query failed, checking mock list. " + e.getMessage());
            }
        }
        Optional<Blog> opt = mockBlogs.stream().filter(b -> b.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            Blog blog = opt.get();
            blog.setViews(blog.getViews() + 1);
            mapBlogCategory(blog);
            return SaResult.data(blog);
        }
        return SaResult.error("未找到指定的文章");
    }

    // Get article detail by Slug (anonymous access allowed)
    @GetMapping("/detail/by-slug/{slug}")
    public SaResult detailBySlug(@PathVariable String slug) {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                Blog blog = blogMapper.selectOne(new QueryWrapper<Blog>().eq("slug", slug));
                if (blog != null) {
                    blog.setViews(blog.getViews() + 1);
                    blogMapper.updateById(blog);
                    mapBlogCategory(blog);
                    return SaResult.data(blog);
                }
            } catch (Exception e) {
                System.err.println("Database slug query failed, checking mock list. " + e.getMessage());
            }
        }
        Optional<Blog> opt = mockBlogs.stream().filter(b -> slug.equals(b.getSlug())).findFirst();
        if (opt.isPresent()) {
            Blog blog = opt.get();
            blog.setViews(blog.getViews() + 1);
            mapBlogCategory(blog);
            return SaResult.data(blog);
        }
        return SaResult.error("未找到指定的文章");
    }

    // Create article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/create")
    public SaResult create(@RequestBody Blog blog) {
        blog.setCreateTime(LocalDateTime.now());
        blog.setUpdateTime(LocalDateTime.now());
        blog.setViews(0);
        if (blog.getAuthor() == null) {
            blog.setAuthor("admin");
        }
        if (blog.getSlug() == null || blog.getSlug().trim().isEmpty()) {
            blog.setSlug("post-" + System.currentTimeMillis());
        }
        if (blog.getVisibility() == null) {
            blog.setVisibility("public");
        }

        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                // Ensure unique slug in Database
                Long existingCount = blogMapper.selectCount(new QueryWrapper<Blog>().eq("slug", blog.getSlug()));
                if (existingCount > 0) {
                    blog.setSlug(blog.getSlug() + "-" + (int)(Math.random() * 1000));
                }
                blogMapper.insert(blog);
                mapBlogCategory(blog);
                return SaResult.data(blog).setMsg("文章发布成功（已存入数据库）");
            } catch (Exception e) {
                System.err.println("Database save failed, falling back to mock memory write. " + e.getMessage());
            }
        }

        blog.setId(idGenerator.incrementAndGet());
        mockBlogs.add(0, blog);
        mapBlogCategory(blog);
        return SaResult.data(blog).setMsg("文章发布成功（已临时保存至内存）");
    }

    // Update article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PutMapping("/update")
    public SaResult update(@RequestBody Blog blog) {
        blog.setUpdateTime(LocalDateTime.now());
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null && blog.getId() != null && blog.getId() > 0) {
            try {
                int rows = blogMapper.updateById(blog);
                if (rows > 0) {
                    mapBlogCategory(blog);
                    return SaResult.data(blog).setMsg("文章更新成功（数据库已更新）");
                }
            } catch (Exception e) {
                System.err.println("Database update failed, falling back to mock update. " + e.getMessage());
            }
        }

        Optional<Blog> opt = mockBlogs.stream().filter(b -> b.getId().equals(blog.getId())).findFirst();
        if (opt.isPresent()) {
            Blog target = opt.get();
            target.setTitle(blog.getTitle());
            target.setSummary(blog.getSummary());
            target.setContent(blog.getContent());
            target.setTags(blog.getTags());
            target.setCategoryId(blog.getCategoryId());
            target.setMood(blog.getMood());
            target.setCover(blog.getCover());
            target.setVisibility(blog.getVisibility());
            target.setSlug(blog.getSlug());
            target.setUpdateTime(LocalDateTime.now());
            mapBlogCategory(target);
            return SaResult.data(target).setMsg("文章更新成功（内存已更新）");
        }
        return SaResult.error("未找到指定的文章");
    }

    // Delete article (Intercepted by SaTokenConfigure route guard, needs authentication)
    @DeleteMapping("/delete/{id}")
    public SaResult delete(@PathVariable Long id) {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                int rows = blogMapper.deleteById(id);
                if (rows > 0) {
                    return SaResult.ok("文章删除成功（数据库已更新）");
                }
            } catch (Exception e) {
                System.err.println("Database delete failed, falling back to mock delete: " + e.getMessage());
            }
        }
        boolean removed = mockBlogs.removeIf(b -> b.getId().equals(id));
        if (removed) {
            return SaResult.ok("文章删除成功（内存已更新）");
        }
        return SaResult.error("未找到指定的文章");
    }

    // Upload file for article cover (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/upload")
    public SaResult upload(@RequestParam("file") MultipartFile file,
                           @RequestParam(value = "type", required = false, defaultValue = "blog") String type) {
        return uploadSingleFile(file, type);
    }

    // Upload multiple files (Intercepted by SaTokenConfigure route guard, needs authentication)
    @PostMapping("/upload-batch")
    public SaResult uploadBatch(@RequestParam("files") MultipartFile[] files,
                                @RequestParam(value = "type", required = false, defaultValue = "blog") String type) {
        if (files == null || files.length == 0) {
            return SaResult.error("请选择要上传的文件");
        }
        List<String> urls = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            SaResult result = uploadSingleFile(file, type);
            if (result.getCode() == 200) {
                urls.add((String) result.getData());
            } else {
                return SaResult.error("批量上传中断: " + result.getMsg());
            }
        }
        return SaResult.data(urls).setMsg("批量文件上传成功");
    }

    private SaResult uploadSingleFile(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            return SaResult.error("请选择要上传的文件");
        }
        // 检查文件名后缀
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 生成唯一文件名
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + suffix;

        String currentUploadType = "local";
        if (sysConfigController != null) {
            currentUploadType = sysConfigController.getConfigValue("storage.type", "local");
        }

        // 根据推荐，如果检测到使用的是云端服务（如 qiniu 或 minio），在文件名（Object Key）前拼接 分类/yyyyMM/ 目录前缀
        String uploadKey = fileName;
        if ("minio".equalsIgnoreCase(currentUploadType) || "qiniu".equalsIgnoreCase(currentUploadType)) {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyyMM");
            String yearMonth = java.time.LocalDate.now().format(formatter);
            String safeType = (type != null && !type.trim().isEmpty()) ? type.trim().replaceAll("[^a-zA-Z0-9_-]", "") : "blog";
            uploadKey = safeType + "/" + yearMonth + "/" + fileName;
        }

        if ("minio".equalsIgnoreCase(currentUploadType)) {
            String minioEp = sysConfigController != null ? sysConfigController.getConfigValue("storage.minio.endpoint", minioEndpoint) : minioEndpoint;
            String minioAk = sysConfigController != null ? sysConfigController.getConfigValue("storage.minio.accessKey", minioAccessKey) : minioAccessKey;
            String minioSk = sysConfigController != null ? sysConfigController.getConfigValue("storage.minio.secretKey", minioSecretKey) : minioSecretKey;
            String minioBn = sysConfigController != null ? sysConfigController.getConfigValue("storage.minio.bucketName", minioBucketName) : minioBucketName;
            return uploadToMinio(file, uploadKey, minioEp, minioAk, minioSk, minioBn);
        } else if ("qiniu".equalsIgnoreCase(currentUploadType)) {
            String qiniuAk = sysConfigController != null ? sysConfigController.getConfigValue("storage.qiniu.accessKey", "") : "";
            String qiniuSk = sysConfigController != null ? sysConfigController.getConfigValue("storage.qiniu.secretKey", "") : "";
            String qiniuBn = sysConfigController != null ? sysConfigController.getConfigValue("storage.qiniu.bucketName", "") : "";
            String qiniuDomain = sysConfigController != null ? sysConfigController.getConfigValue("storage.qiniu.domain", "") : "";
            return uploadToQiniu(file, uploadKey, qiniuAk, qiniuSk, qiniuBn, qiniuDomain);
        } else {
            return uploadToLocal(file, fileName);
        }
    }

    private SaResult uploadToLocal(MultipartFile file, String fileName) {
        // 确保 uploads 文件夹存在
        File destDir = new File("uploads");
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        
        // 保存文件 (必须使用 getAbsoluteFile()，避免 Spring Boot 3/Tomcat 10 写入临时存储 work 目录报错)
        File destFile = new File(destDir, fileName).getAbsoluteFile();
        try {
            file.transferTo(destFile);
            // 返回可访问 of 绝对 URL，由于 context-path 是 /api
            String fileUrl = "http://localhost:8080/api/uploads/" + fileName;
            return SaResult.data(fileUrl).setMsg("文件本地上传成功");
        } catch (Exception e) {
            System.err.println("Local file upload failed: " + e.getMessage());
            return SaResult.error("本地文件保存失败: " + e.getMessage());
        }
    }

    private SaResult uploadToMinio(MultipartFile file, String fileName, String ep, String ak, String sk, String bn) {
        try {
            // 构建 MinIO 客户端
            io.minio.MinioClient minioClient = io.minio.MinioClient.builder()
                    .endpoint(ep)
                    .credentials(ak, sk)
                    .build();

            // 检查桶是否存在，若不存在则创建
            boolean found = minioClient.bucketExists(io.minio.BucketExistsArgs.builder().bucket(bn).build());
            if (!found) {
                minioClient.makeBucket(io.minio.MakeBucketArgs.builder().bucket(bn).build());
                // 设置桶访问策略为 Public Read
                String policy = "{\"Version\":\"2012-10-17\",\"Statement\":[{\"Sid\":\"PublicRead\",\"Effect\":\"Allow\",\"Principal\":\"*\",\"Action\":[\"s3:GetObject\"],\"Resource\":[\"arn:aws:s3:::" + bn + "/*\"]}]}";
                minioClient.setBucketPolicy(io.minio.SetBucketPolicyArgs.builder().bucket(bn).config(policy).build());
            }

            // 流式上传对象
            minioClient.putObject(
                    io.minio.PutObjectArgs.builder()
                            .bucket(bn)
                            .object(fileName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 拼接 MinIO 直链访问地址
            String fileUrl = ep + "/" + bn + "/" + fileName;
            return SaResult.data(fileUrl).setMsg("文件上传成功（已存入 MinIO 存储桶）");
        } catch (Exception e) {
            System.err.println("MinIO upload failed: " + e.getMessage());
            return SaResult.error("MinIO 存储失败: " + e.getMessage());
        }
    }

    private SaResult uploadToQiniu(MultipartFile file, String fileName, String ak, String sk, String bn, String domain) {
        try {
            com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(com.qiniu.storage.Region.autoRegion());
            com.qiniu.storage.UploadManager uploadManager = new com.qiniu.storage.UploadManager(cfg);
            com.qiniu.util.Auth auth = com.qiniu.util.Auth.create(ak, sk);
            String upToken = auth.uploadToken(bn);
            com.qiniu.http.Response response = uploadManager.put(file.getBytes(), fileName, upToken);
            if (response.isOK()) {
                String prefix = domain;
                if (!prefix.startsWith("http://") && !prefix.startsWith("https://")) {
                    prefix = "http://" + prefix;
                }
                if (!prefix.endsWith("/")) {
                    prefix = prefix + "/";
                }
                String fileUrl = prefix + fileName;
                return SaResult.data(fileUrl).setMsg("文件上传成功（已存入七牛云存储）");
            } else {
                return SaResult.error("七牛云上传失败: " + response.error);
            }
        } catch (Exception e) {
            System.err.println("Qiniu upload failed: " + e.getMessage());
            return SaResult.error("七牛云存储失败: " + e.getMessage());
        }
    }

    @org.springframework.beans.factory.annotation.Value("${deepseek.api-key:}")
    private String deepseekApiKey;

    @org.springframework.beans.factory.annotation.Value("${deepseek.base-url:}")
    private String deepseekBaseUrl;

    @org.springframework.beans.factory.annotation.Value("${deepseek.model-name:}")
    private String deepseekModelName;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/generate-summary")
    public SaResult generateSummary(@RequestBody Map<String, String> payload) {
        String content = payload.get("content");
        if (content == null || content.trim().isEmpty()) {
            return SaResult.error("文章正文内容不能为空");
        }

        String apiKey = sysConfigController != null ? sysConfigController.getConfigValue("deepseek.api-key", deepseekApiKey) : deepseekApiKey;
        String baseUrl = sysConfigController != null ? sysConfigController.getConfigValue("deepseek.base-url", deepseekBaseUrl) : deepseekBaseUrl;
        String modelName = sysConfigController != null ? sysConfigController.getConfigValue("deepseek.model-name", deepseekModelName) : deepseekModelName;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return SaResult.error("DeepSeek API 密钥未配置，请联系管理员");
        }

        try {
            // 构建请求 payload
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一位精通文字艺术的个人博客编辑，擅长撰写温暖、文艺、真诚且富有生活气息的随笔导言（即简介）。"
                    + "你的任务是根据用户提供的文章正文，生成一段80至150字的文章导言。\n\n"
                    + "写作规范：\n"
                    + "1. 风格需契合“生活档案馆”的调性：柔和、真诚、富有人情味、避免词藻过度堆砌。\n"
                    + "2. 避免使用任何商业宣传、夸张吹嘘或冷硬的说明性词汇，要像一位朋友在轻声低语。\n"
                    + "3. 请直接输出导言内容本身，绝对不能包含任何多余的开头（如“这是为您生成的导言：”）、结尾、或者Markdown修饰符（如双星号加粗）。\n"
                    + "4. 保证中文排版优美，自然流畅。");
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", "以下是文章的正文内容，请为它生成一段温暖文艺的导言：\n---\n" + content + "\n---");
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);

            String jsonRequest = objectMapper.writeValueAsString(requestBody);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonRequest))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    if (message != null) {
                        String summary = (String) message.get("content");
                        if (summary != null) {
                            return SaResult.data(summary.trim());
                        }
                    }
                }
                return SaResult.error("AI 响应解析错误");
            } else {
                System.err.println("DeepSeek API error status: " + response.statusCode() + ", body: " + response.body());
                return SaResult.error("AI 生成接口响应失败，状态码: " + response.statusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return SaResult.error("AI 生成简介异常: " + e.getMessage());
        }
    }
}
