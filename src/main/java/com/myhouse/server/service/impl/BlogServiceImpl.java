package com.myhouse.server.service.impl;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.service.impl.CategoryServiceImpl;
import com.myhouse.server.service.SysConfigService;
import com.myhouse.server.entity.Blog;
import com.myhouse.server.entity.Category;
import com.myhouse.server.mapper.BlogMapper;
import com.myhouse.server.mapper.CategoryMapper;
import com.myhouse.server.service.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BlogServiceImpl implements BlogService {

    @Autowired(required = false)
    private BlogMapper blogMapper;

    @Autowired(required = false)
    private CategoryMapper categoryMapper;

    @Autowired(required = false)
    private SysConfigService sysConfigService;

    @Value("${upload.type:local}")
    private String uploadType;

    @Value("${upload.minio.endpoint:}")
    private String minioEndpoint;

    @Value("${upload.minio.access-key:}")
    private String minioAccessKey;

    @Value("${upload.minio.secret-key:}")
    private String minioSecretKey;

    @Value("${upload.minio.bucket-name:}")
    private String minioBucketName;

    @Value("${deepseek.api-key:}")
    private String deepseekApiKey;

    @Value("${deepseek.base-url:}")
    private String deepseekBaseUrl;

    @Value("${deepseek.model-name:}")
    private String deepseekModelName;

    private static final ObjectMapper objectMapper = new ObjectMapper();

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
        blogGuide.setCategoryId(7L);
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
        blog1.setCategoryId(3L);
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
        blog2.setCategoryId(7L);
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
        return CategoryServiceImpl.mockCategories.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Blog> getBlogsList() {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                List<Blog> list = blogMapper.selectList(new QueryWrapper<Blog>().orderByDesc("create_time"));
                for (Blog b : list) {
                    mapBlogCategory(b);
                }
                return list;
            } catch (Exception e) {
                System.err.println("Database list query failed, checking mock list. " + e.getMessage());
            }
        }
        return mockBlogs;
    }

    @Override
    public SaResult detailById(Long id) {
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
                System.err.println("Database ID query failed, checking mock list. " + e.getMessage());
            }
        }
        Optional<Blog> opt = mockBlogs.stream().filter(b -> id.equals(b.getId())).findFirst();
        if (opt.isPresent()) {
            Blog blog = opt.get();
            blog.setViews(blog.getViews() + 1);
            mapBlogCategory(blog);
            return SaResult.data(blog);
        }
        return SaResult.error("未找到指定的文章");
    }

    @Override
    public SaResult detailBySlug(String slug) {
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                Blog blog = blogMapper.selectBySlugCustom(slug);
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

    @Override
    public SaResult createBlog(Blog blog) {
        if (blog == null || blog.getCover() == null || blog.getCover().trim().isEmpty()) {
            return SaResult.error("文章封面不能为空");
        }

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

    @Override
    public SaResult updateBlog(Blog blog) {
        if (blog == null || blog.getCover() == null || blog.getCover().trim().isEmpty()) {
            return SaResult.error("文章封面不能为空");
        }

        blog.setUpdateTime(LocalDateTime.now());
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null && blog.getId() != null && blog.getId() > 0) {
            try {
                int rows = blogMapper.updateById(blog);
                if (rows > 0) {
                    mapBlogCategory(blog);
                    return SaResult.data(blog).setMsg("文章更新成功（数据库已更新）");
                }
            } catch (Exception e) {
                System.err.println("Database update failed, falling back to mock update: " + e.getMessage());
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

    @Override
    public SaResult deleteBlog(Long id) {
        Blog blogToDelete = null;
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            blogToDelete = blogMapper.selectById(id);
        } else {
            Optional<Blog> opt = mockBlogs.stream().filter(b -> b.getId().equals(id)).findFirst();
            if (opt.isPresent()) {
                blogToDelete = opt.get();
            }
        }

        boolean deletedFromSource = false;
        if (MyBatisPlusConfig.isDbAvailable() && blogMapper != null) {
            try {
                int rows = blogMapper.deleteById(id);
                if (rows > 0) {
                    deletedFromSource = true;
                }
            } catch (Exception e) {
                System.err.println("Database delete failed, falling back to mock delete: " + e.getMessage());
            }
        }
        if (!deletedFromSource) {
            deletedFromSource = mockBlogs.removeIf(b -> b.getId().equals(id));
        }

        if (deletedFromSource) {
            if (blogToDelete != null) {
                final Blog targetBlog = blogToDelete;
                new Thread(() -> {
                    List<String> imageUrls = extractImageUrls(targetBlog.getContent(), targetBlog.getCover());
                    for (String url : imageUrls) {
                        String key = parseFileNameFromUrl(url);
                        if (key != null) {
                            deleteFileFromStorage(key);
                        }
                    }
                }).start();
            }
            return SaResult.ok("文章及关联图片删除成功");
        }
        return SaResult.error("未找到指定的文章");
    }

    @Override
    public SaResult uploadFile(MultipartFile file, String type) {
        return uploadSingleFile(file, type);
    }

    @Override
    public SaResult uploadBatch(MultipartFile[] files, String type) {
        if (files == null || files.length == 0) {
            return SaResult.error("没有检测到上传的文件");
        }
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            SaResult result = uploadSingleFile(file, type);
            if (result.getCode() == 200) {
                urls.add((String) result.getData());
            } else {
                return result;
            }
        }
        return SaResult.data(urls);
    }

    @Override
    public SaResult generateSummary(String content) {
        if (content == null || content.trim().isEmpty()) {
            return SaResult.error("文章正文内容不能为空");
        }

        String apiKey = sysConfigService != null ? sysConfigService.getConfigValue("deepseek.api-key", deepseekApiKey) : deepseekApiKey;
        String baseUrl = sysConfigService != null ? sysConfigService.getConfigValue("deepseek.base-url", deepseekBaseUrl) : deepseekBaseUrl;
        String modelName = sysConfigService != null ? sysConfigService.getConfigValue("deepseek.model-name", deepseekModelName) : deepseekModelName;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return SaResult.error("DeepSeek API 密钥未配置，请联系管理员");
        }

        try {
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("model", modelName);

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

            requestParams.put("messages", messages);
            requestParams.put("temperature", 0.7);

            String jsonRequest = objectMapper.writeValueAsString(requestParams);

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

    private SaResult uploadSingleFile(MultipartFile file, String type) {
        if (file.isEmpty()) {
            return SaResult.error("上传文件内容为空");
        }

        String activeType = uploadType;
        if (sysConfigService != null) {
            activeType = sysConfigService.getConfigValue("storage.type", uploadType);
        }

        String suffix = "";
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String generatedFileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + suffix;

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyyMM");
        String yearMonth = java.time.LocalDate.now().format(formatter);
        String safeType = (type != null && !type.trim().isEmpty()) ? type.trim().replaceAll("[^a-zA-Z0-9_-]", "") : "blog";
        String storageKey = safeType + "/" + yearMonth + "/" + generatedFileName;

        try {
            if ("qiniu".equalsIgnoreCase(activeType)) {
                String ak = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.accessKey", "") : "";
                String sk = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.secretKey", "") : "";
                String bucketName = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.bucketName", "") : "";
                String domain = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.domain", "") : "";

                if (ak.isEmpty() || sk.isEmpty() || bucketName.isEmpty() || domain.isEmpty()) {
                    return SaResult.error("七牛云存储参数未配置完整，请检查配置");
                }

                com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(com.qiniu.storage.Region.autoRegion());
                com.qiniu.storage.UploadManager uploadManager = new com.qiniu.storage.UploadManager(cfg);
                com.qiniu.util.Auth auth = com.qiniu.util.Auth.create(ak, sk);
                String upToken = auth.uploadToken(bucketName);

                byte[] uploadBytes = file.getBytes();
                uploadManager.put(uploadBytes, storageKey, upToken);

                String fileUrl = domain.endsWith("/") ? (domain + storageKey) : (domain + "/" + storageKey);
                return SaResult.data(fileUrl).setMsg("上传成功（已存至七牛云）");

            } else if ("minio".equalsIgnoreCase(activeType)) {
                String minioEp = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.endpoint", minioEndpoint) : minioEndpoint;
                String minioAk = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.accessKey", minioAccessKey) : minioAccessKey;
                String minioSk = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.secretKey", minioSecretKey) : minioSecretKey;
                String minioBn = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.bucketName", minioBucketName) : minioBucketName;

                if (minioEp.isEmpty() || minioAk.isEmpty() || minioSk.isEmpty() || minioBn.isEmpty()) {
                    return SaResult.error("MinIO 存储参数未配置完整，请检查配置");
                }

                io.minio.MinioClient minioClient = io.minio.MinioClient.builder()
                        .endpoint(minioEp)
                        .credentials(minioAk, minioSk)
                        .build();

                boolean found = minioClient.bucketExists(io.minio.BucketExistsArgs.builder().bucket(minioBn).build());
                if (!found) {
                    minioClient.makeBucket(io.minio.MakeBucketArgs.builder().bucket(minioBn).build());
                }

                java.io.InputStream is = file.getInputStream();
                minioClient.putObject(
                        io.minio.PutObjectArgs.builder()
                                .bucket(minioBn)
                                .object(storageKey)
                                .stream(is, file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );

                String fileUrl = minioEp.endsWith("/") ? (minioEp + minioBn + "/" + storageKey) : (minioEp + "/" + minioBn + "/" + storageKey);
                return SaResult.data(fileUrl).setMsg("上传成功（已存至 MinIO）");

            } else {
                File uploadsDir = new File("uploads").getAbsoluteFile();
                File subDir = new File(uploadsDir, safeType + "/" + yearMonth);
                if (!subDir.exists()) {
                    subDir.mkdirs();
                }

                File destFile = new File(subDir, generatedFileName);
                file.transferTo(destFile);

                String fileUrl = "/api/uploads/" + storageKey;
                return SaResult.data(fileUrl).setMsg("上传成功（已存至本地）");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return SaResult.error("媒体文件存储异常: " + e.getMessage());
        }
    }

    private List<String> extractImageUrls(String content, String cover) {
        List<String> urls = new ArrayList<>();
        if (cover != null && !cover.trim().isEmpty()) {
            urls.add(cover.trim());
        }
        if (content != null && !content.trim().isEmpty()) {
            java.util.regex.Pattern mdPattern = java.util.regex.Pattern.compile("!\\s*\\[.*?\\]\\((.*?)\\)");
            java.util.regex.Matcher mdMatcher = mdPattern.matcher(content);
            while (mdMatcher.find()) {
                urls.add(mdMatcher.group(1).trim());
            }

            java.util.regex.Pattern htmlPattern = java.util.regex.Pattern.compile("<\\s*img.*?src\\s*=\\s*[\"'](.*?)[\"']");
            java.util.regex.Matcher htmlMatcher = htmlPattern.matcher(content);
            while (htmlMatcher.find()) {
                urls.add(htmlMatcher.group(1).trim());
            }
        }
        return urls;
    }

    private String parseFileNameFromUrl(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        String cleanUrl = url.trim();

        if (cleanUrl.contains("/api/uploads/")) {
            return cleanUrl.substring(cleanUrl.indexOf("/api/uploads/") + "/api/uploads/".length());
        }

        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(blog|about|achieve|logo|writing|avatar)/\\d{6}/[^/\\?]+");
        java.util.regex.Matcher matcher = pattern.matcher(cleanUrl);
        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }

    private void deleteFileFromStorage(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) return;

        String type = "local";
        if (sysConfigService != null) {
            type = sysConfigService.getConfigValue("storage.type", "local");
        }

        try {
            if ("qiniu".equalsIgnoreCase(type)) {
                String ak = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.accessKey", "") : "";
                String sk = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.secretKey", "") : "";
                String bucketName = sysConfigService != null ? sysConfigService.getConfigValue("storage.qiniu.bucketName", "") : "";
                if (!ak.isEmpty() && !sk.isEmpty() && !bucketName.isEmpty()) {
                    com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(com.qiniu.storage.Region.autoRegion());
                    com.qiniu.util.Auth auth = com.qiniu.util.Auth.create(ak, sk);
                    com.qiniu.storage.BucketManager bucketManager = new com.qiniu.storage.BucketManager(auth, cfg);
                    bucketManager.delete(bucketName, fileName);
                    System.out.println("Deleted article image from Qiniu: " + fileName);
                }
            } else if ("minio".equalsIgnoreCase(type)) {
                String minioEp = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.endpoint", minioEndpoint) : minioEndpoint;
                String minioAk = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.accessKey", minioAccessKey) : minioAccessKey;
                String minioSk = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.secretKey", minioSecretKey) : minioSecretKey;
                String minioBn = sysConfigService != null ? sysConfigService.getConfigValue("storage.minio.bucketName", minioBucketName) : minioBucketName;

                io.minio.MinioClient minioClient = io.minio.MinioClient.builder()
                        .endpoint(minioEp)
                        .credentials(minioAk, minioSk)
                        .build();
                minioClient.removeObject(
                        io.minio.RemoveObjectArgs.builder()
                                .bucket(minioBn)
                                .object(fileName)
                                .build()
                );
                System.out.println("Deleted article image from MinIO: " + fileName);
            } else {
                File uploadsDir = new File("uploads").getAbsoluteFile();
                File fileToDelete = new File(uploadsDir, fileName).getAbsoluteFile();
                if (fileToDelete.exists() && fileToDelete.isFile() && fileToDelete.getPath().startsWith(uploadsDir.getPath())) {
                    if (fileToDelete.delete()) {
                        System.out.println("Deleted article image from local storage: " + fileName);
                        File parent = fileToDelete.getParentFile();
                        while (parent != null && !parent.equals(uploadsDir)) {
                            File[] subFiles = parent.listFiles();
                            if (subFiles != null && subFiles.length == 0) {
                                parent.delete();
                                parent = parent.getParentFile();
                            } else {
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to auto-delete article image " + fileName + ": " + e.getMessage());
        }
    }

}
