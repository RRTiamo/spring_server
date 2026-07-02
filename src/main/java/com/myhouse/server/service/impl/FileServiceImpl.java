package com.myhouse.server.service.impl;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.service.FileService;
import com.myhouse.server.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private SysConfigService sysConfigService;

    private String getConfig(String key, String defaultValue) {
        if (sysConfigService != null) {
            return sysConfigService.getConfigValue(key, defaultValue);
        }
        return defaultValue;
    }

    @Override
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

    @Override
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
                File destDir = new File("uploads").getAbsoluteFile();
                if (destDir.exists() && destDir.isDirectory()) {
                    scanDirectory(destDir, destDir, fileList);
                }
            }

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

    @Override
    public SaResult deleteFile(String fileName) {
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
                File uploadsDir = new File("uploads").getAbsoluteFile();
                File fileToDelete = new File(uploadsDir, fileName).getAbsoluteFile();

                if (fileToDelete.exists() && fileToDelete.isFile() && fileToDelete.getPath().startsWith(uploadsDir.getPath())) {
                    boolean deleted = fileToDelete.delete();
                    if (deleted) {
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
                        return SaResult.ok("本地文件及空目录清理成功");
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

    private void scanDirectory(File dir, File baseDir, List<Map<String, Object>> fileList) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                scanDirectory(f, baseDir, fileList);
            } else if (f.isFile()) {
                Map<String, Object> fileMap = new HashMap<>();
                String relativePath = baseDir.toURI().relativize(f.toURI()).getPath();
                relativePath = relativePath.replace('\\', '/');
                fileMap.put("fileName", relativePath);
                fileMap.put("url", "/api/uploads/" + relativePath);
                fileMap.put("size", f.length());
                fileMap.put("updateTime", f.lastModified());
                fileMap.put("storageType", "local");
                fileList.add(fileMap);
            }
        }
    }
}
