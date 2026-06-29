package com.myhouse.server.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.*;

@RestController
@RequestMapping("/files")
@SaCheckLogin
public class FileController {

    @Autowired(required = false)
    private SysConfigController sysConfigController;

    private String getConfig(String key, String defaultValue) {
        if (sysConfigController != null) {
            return sysConfigController.getConfigValue(key, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 获取当前的存储介质配置及空间基本信息
     */
    @GetMapping("/storage-type")
    public SaResult getStorageType() {
        String type = getConfig("storage.type", "local");
        Map<String, Object> data = new HashMap<>();
        data.put("type", type.toLowerCase());

        if ("qiniu".equalsIgnoreCase(type)) {
            data.put("bucketName", getConfig("storage.qiniu.bucketName", ""));
            data.put("domain", getConfig("storage.qiniu.domain", ""));
        } else if ("minio".equalsIgnoreCase(type)) {
            data.put("bucketName", getConfig("storage.minio.bucketName", ""));
            data.put("endpoint", getConfig("storage.minio.endpoint", ""));
        } else {
            data.put("localPath", "uploads");
        }

        return SaResult.data(data);
    }

    /**
     * 列出所有的文件列表
     */
    @GetMapping("/list")
    public SaResult getFileList() {
        String type = getConfig("storage.type", "local");
        List<Map<String, Object>> fileList = new ArrayList<>();

        try {
            if ("qiniu".equalsIgnoreCase(type)) {
                String ak = getConfig("storage.qiniu.accessKey", "");
                String sk = getConfig("storage.qiniu.secretKey", "");
                String bucketName = getConfig("storage.qiniu.bucketName", "");
                String domain = getConfig("storage.qiniu.domain", "");

                if (ak.isEmpty() || sk.isEmpty() || bucketName.isEmpty()) {
                    return SaResult.error("七牛云存储配置不完整，无法加载文件列表");
                }

                com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(com.qiniu.storage.Region.autoRegion());
                com.qiniu.util.Auth auth = com.qiniu.util.Auth.create(ak, sk);
                com.qiniu.storage.BucketManager bucketManager = new com.qiniu.storage.BucketManager(auth, cfg);

                com.qiniu.storage.BucketManager.FileListIterator fileListIterator = bucketManager.createFileListIterator(bucketName, "", 1000, null);
                while (fileListIterator.hasNext()) {
                    com.qiniu.storage.model.FileInfo[] items = fileListIterator.next();
                    for (com.qiniu.storage.model.FileInfo item : items) {
                        Map<String, Object> fileMap = new HashMap<>();
                        fileMap.put("fileName", item.key);

                        String prefix = domain;
                        if (!prefix.startsWith("http://") && !prefix.startsWith("https://")) {
                            prefix = "http://" + prefix;
                        }
                        if (!prefix.endsWith("/")) {
                            prefix = prefix + "/";
                        }

                        fileMap.put("url", prefix + item.key);
                        fileMap.put("size", item.fsize);
                        // 七牛云 putTime 是以 100 纳秒为单位的时间戳，需转换为毫秒时间戳
                        fileMap.put("updateTime", item.putTime / 10000);
                        fileMap.put("storageType", "qiniu");
                        fileList.add(fileMap);
                    }
                }
            } else if ("minio".equalsIgnoreCase(type)) {
                String ep = getConfig("storage.minio.endpoint", "http://localhost:9000");
                String ak = getConfig("storage.minio.accessKey", "minioadmin");
                String sk = getConfig("storage.minio.secretKey", "minioadmin");
                String bucketName = getConfig("storage.minio.bucketName", "my-house");

                io.minio.MinioClient minioClient = io.minio.MinioClient.builder()
                        .endpoint(ep)
                        .credentials(ak, sk)
                        .build();

                // 检查桶是否存在，避错
                boolean found = minioClient.bucketExists(io.minio.BucketExistsArgs.builder().bucket(bucketName).build());
                if (found) {
                    Iterable<io.minio.Result<io.minio.messages.Item>> results = minioClient.listObjects(
                            io.minio.ListObjectsArgs.builder().bucket(bucketName).recursive(true).build()
                    );

                    for (io.minio.Result<io.minio.messages.Item> result : results) {
                        io.minio.messages.Item item = result.get();
                        Map<String, Object> fileMap = new HashMap<>();
                        fileMap.put("fileName", item.objectName());
                        fileMap.put("url", ep + "/" + bucketName + "/" + item.objectName());
                        fileMap.put("size", item.size());
                        if (item.lastModified() != null) {
                            fileMap.put("updateTime", item.lastModified().toInstant().toEpochMilli());
                        } else {
                            fileMap.put("updateTime", System.currentTimeMillis());
                        }
                        fileMap.put("storageType", "minio");
                        fileList.add(fileMap);
                    }
                }
            } else {
                // 本地存储模式
                File destDir = new File("uploads");
                if (destDir.exists() && destDir.isDirectory()) {
                    File[] files = destDir.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            if (f.isFile()) {
                                Map<String, Object> fileMap = new HashMap<>();
                                fileMap.put("fileName", f.getName());
                                fileMap.put("url", "http://localhost:8080/api/uploads/" + f.getName());
                                fileMap.put("size", f.length());
                                fileMap.put("updateTime", f.lastModified());
                                fileMap.put("storageType", "local");
                                fileList.add(fileMap);
                            }
                        }
                    }
                }
            }

            // 按更新时间降序排列（最新上传排最前）
            fileList.sort((o1, o2) -> {
                Long t1 = (Long) o1.get("updateTime");
                Long t2 = (Long) o2.get("updateTime");
                return t2.compareTo(t1);
            });

            return SaResult.data(fileList);
        } catch (Exception e) {
            e.printStackTrace();
            return SaResult.error("加载文件列表失败: " + e.getMessage());
        }
    }

    /**
     * 删除指定的文件
     */
    @DeleteMapping("/delete")
    public SaResult deleteFile(@RequestParam String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return SaResult.error("文件名不能为空");
        }

        String type = getConfig("storage.type", "local");

        try {
            if ("qiniu".equalsIgnoreCase(type)) {
                String ak = getConfig("storage.qiniu.accessKey", "");
                String sk = getConfig("storage.qiniu.secretKey", "");
                String bucketName = getConfig("storage.qiniu.bucketName", "");

                if (ak.isEmpty() || sk.isEmpty() || bucketName.isEmpty()) {
                    return SaResult.error("七牛云存储配置不完整，无法删除文件");
                }

                com.qiniu.storage.Configuration cfg = new com.qiniu.storage.Configuration(com.qiniu.storage.Region.autoRegion());
                com.qiniu.util.Auth auth = com.qiniu.util.Auth.create(ak, sk);
                com.qiniu.storage.BucketManager bucketManager = new com.qiniu.storage.BucketManager(auth, cfg);

                bucketManager.delete(bucketName, fileName);
                return SaResult.ok("云端文件删除成功");
            } else if ("minio".equalsIgnoreCase(type)) {
                String ep = getConfig("storage.minio.endpoint", "http://localhost:9000");
                String ak = getConfig("storage.minio.accessKey", "minioadmin");
                String sk = getConfig("storage.minio.secretKey", "minioadmin");
                String bucketName = getConfig("storage.minio.bucketName", "my-house");

                io.minio.MinioClient minioClient = io.minio.MinioClient.builder()
                        .endpoint(ep)
                        .credentials(ak, sk)
                        .build();

                minioClient.removeObject(
                        io.minio.RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(fileName)
                                .build()
                );
                return SaResult.ok("云端对象删除成功");
            } else {
                // 本地存储模式
                File fileToDelete = new File("uploads", fileName).getAbsoluteFile();
                if (fileToDelete.exists() && fileToDelete.isFile()) {
                    boolean deleted = fileToDelete.delete();
                    if (deleted) {
                        return SaResult.ok("本地文件删除成功");
                    } else {
                        return SaResult.error("本地文件删除失败");
                    }
                } else {
                    return SaResult.error("文件不存在，或已被删除");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return SaResult.error("删除文件失败: " + e.getMessage());
        }
    }
}
