package com.myhouse.server.service.impl;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myhouse.server.config.MyBatisPlusConfig;
import com.myhouse.server.entity.SysConfig;
import com.myhouse.server.mapper.SysConfigMapper;
import com.myhouse.server.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Autowired(required = false)
    private SysConfigMapper sysConfigMapper;

    public static final List<SysConfig> mockConfigs = new CopyOnWriteArrayList<>();

    static {
        // Fallback mock seeds
        addMockConfig("storage.type", "local", "存储方式: local, minio, qiniu");
        addMockConfig("storage.minio.endpoint", "http://localhost:9000", "MinIO服务访问端点");
        addMockConfig("storage.minio.accessKey", "minioadmin", "MinIO Access Key");
        addMockConfig("storage.minio.secretKey", "minioadmin", "MinIO Secret Key");
        addMockConfig("storage.minio.bucketName", "my-house", "MinIO 存储空间桶名");
        addMockConfig("storage.qiniu.domain", "http://your-qiniu-cdn.com/", "七牛云加速域名");
        addMockConfig("storage.qiniu.accessKey", "your-access-key", "七牛云 Access Key");
        addMockConfig("storage.qiniu.secretKey", "your-secret-key", "七牛云 Secret Key");
        addMockConfig("storage.qiniu.bucketName", "my-house", "七牛云 存储空间名");
        addMockConfig("page.love.enable", "true", "是否开启“恋爱纪实”页面及导航入口");
        addMockConfig("page.letter.enable", "true", "是否开启“岁月信件”页面及导航入口");
        addMockConfig("page.now.enable", "true", "是否开启“目前状态”页面及导航入口");
        addMockConfig("page.about.enable", "true", "是否开启“关于作者”页面及导航入口");
        addMockConfig("page.footprints.enable", "true", "是否开启“岁月足迹”页面及导航入口");
        addMockConfig("page.pond.enable", "true", "是否开启“鱼塘反馈”页面及导航入口");
        addMockConfig("love.stats.startDate", "2023-05-20", "恋爱开始日期");
        addMockConfig("love.stats.citiesCount", "5", "共同走过的城市数");
        addMockConfig("love.stats.flightDistance", "12400", "共同飞行的公里数");
        addMockConfig("love.stats.movieCount", "48", "一起看过的电影数");
        addMockConfig("love.stats.mealCount", "99", "一起吃过的火锅/大餐数");
        addMockConfig("site.beian.icp", "滇ICP备2025004561号-1", "工信部ICP备案号");
        addMockConfig("site.beian.icpUrl", "https://beian.miit.gov.cn/", "工信部ICP备案跳转链接");
        addMockConfig("site.beian.police", "滇公网安备 53090202000123号", "公安联网备案号");
        addMockConfig("site.beian.policeUrl", "http://www.beian.gov.cn/portal/registerSystemInfo?recordcode=53090202000123", "公安联网备案跳转链接");
        addMockConfig("site.access.passcode", "2026", "全站随笔及恋爱私密档案全局访问口令");
        addMockConfig("site.logo.url", "", "全站 LOGO 自定义图片链接（留空使用默认 SVG 齿轮）");
        addMockConfig("site.logo.text", "RRTiamo", "网站 LOGO 旁边的展示文字（如 RRTiamo）");
        addMockConfig("site.favicon.url", "", "浏览器 Tab 标签 Favicon 图片链接（留空使用默认彩色小花）");
        addMockConfig("site.title.default", "此间主人 | RRTiamo", "全站默认浏览器标题");
        addMockConfig("site.title.about", "春风不解别离意，今日方知我是春。", "关于作者页面浏览器标题");
        addMockConfig("page.home.welcomeText", "spring", "主页开屏大字文本（例如 spring）");
        addMockConfig("page.home.welcomeSubtitle", "此间主人", "开屏打字机底部的副标题文本");
        addMockConfig("page.home.heroBgUrl", "/assets/bg-video.mp4", "主页开屏顶端大图/视频背景 URL");
        addMockConfig("deepseek.api-key", "", "DeepSeek API 密钥");
        addMockConfig("deepseek.base-url", "https://ark.cn-beijing.volces.com/api/v3", "DeepSeek API 基础地址");
        addMockConfig("deepseek.model-name", "deepseek-v3-2-251201", "DeepSeek 模型名称");
        addMockConfig("now.content.json", "{\n" +
                "  \"location\": {\n" +
                "    \"name\": \"中国 · 江苏南京\",\n" +
                "    \"coordinates\": \"32.0603° N, 118.7969° E · Alt: 35m\",\n" +
                "    \"mapText\": \"南京 NJ.SYS\",\n" +
                "    \"desc\": \"暂别申城的梧桐微风，回归金陵古城的山水形胜。在秦淮河畔与玄武湖光里，寻回更沉静的生活韵律，专注以代码和银盐记录此时此刻。\"\n" +
                "  },\n" +
                "  \"mood\": {\n" +
                "    \"title\": \"Quiet / 静谧而专注\",\n" +
                "    \"status\": \"Concentrating · Digital Detox\",\n" +
                "    \"desc\": \"屏蔽外界大部分杂乱信息，专注在编辑器逻辑与黑白暗房冲洗里，在日常生活的细微叙事中建立物理秩序。\"\n" +
                "  },\n" +
                "  \"focus\": {\n" +
                "    \"title\": \"春风不解别离\",\n" +
                "    \"subtitle\": \"Front-end Micro-Interactions\",\n" +
                "    \"desc\": \"调试精细的 GSAP 滚动裁剪层和 Lenis 触控摩擦物理模型，探寻屏幕里如同杂志纸页的沉稳质感。\",\n" +
                "    \"code\": \"gsap.to(\\\".viewport\\\", { ease: \\\"power4.out\\\" })\"\n" +
                "  },\n" +
                "  \"reading\": {\n" +
                "    \"title\": \"The Order of Time\",\n" +
                "    \"author\": \"ROVELLI\",\n" +
                "    \"quote\": \"“世界不是物体的集合，而是事件的集合。从时间跨度来看，世界在流动。”\",\n" +
                "    \"progress\": 68,\n" +
                "    \"pageDesc\": \"Page 204/300\"\n" +
                "  },\n" +
                "  \"listening\": {\n" +
                "    \"title\": \"You Must Believe in Spring\",\n" +
                "    \"subtitle\": \"Bill Evans Trio (1977) · Jazz\",\n" +
                "    \"vinylText\": \"BILL EVANS\",\n" +
                "    \"desc\": \"忧郁而明亮的小调钢琴旋律，黑胶唱片特有的静电微噪点与琴音，极其契合江南的阴雨黄昏。\"\n" +
                "  },\n" +
                "  \"setup\": {\n" +
                "    \"descText\": \"在数字比特的严密逻辑与感光溴化银的物理颗粒之间，探寻并记录生活的两面。\",\n" +
                "    \"devices\": [\n" +
                "      {\n" +
                "        \"name\": \"MacBook Pro\",\n" +
                "        \"spec\": \"14-inch / M-Series\",\n" +
                "        \"type\": \"Digital Base / 调试终端\",\n" +
                "        \"badge\": \"TS · NEXT.JS\",\n" +
                "        \"lightColor\": \"bg-emerald-500 shadow-emerald-500/50\",\n" +
                "        \"desc\": \"运行与调试 TypeScript 逻辑，打磨像素交互细节\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Leica M6\",\n" +
                "        \"spec\": \"Classic Rangefinder\",\n" +
                "        \"type\": \"Analog Soul / 银盐旁轴\",\n" +
                "        \"badge\": \"35MM FILM\",\n" +
                "        \"lightColor\": \"bg-red-500 shadow-red-500/50\",\n" +
                "        \"desc\": \"装填 35mm 银盐反转片，以物理快门对焦城市叙事\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Contax T2\",\n" +
                "        \"spec\": \"Carl Zeiss Sonnar 38mm\",\n" +
                "        \"type\": \"Compact Pocket / 随身行纪\",\n" +
                "        \"badge\": \"ZEISS T*\",\n" +
                "        \"lightColor\": \"bg-amber-500 shadow-amber-500/50\",\n" +
                "        \"desc\": \"袖珍钛合金机身，记录生活日常的无声切片\"\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "}", "前台此时此刻(Now)页面内容数据配置JSON");
    }

    private static void addMockConfig(String key, String val, String desc) {
        SysConfig c = new SysConfig();
        c.setConfigKey(key);
        c.setConfigValue(val);
        c.setDescription(desc);
        c.setCreateTime(LocalDateTime.now());
        c.setUpdateTime(LocalDateTime.now());
        mockConfigs.add(c);
    }

    public static boolean isSensitiveKey(String key) {
        if (key == null) return false;
        String lower = key.toLowerCase();
        return lower.contains("password")
                || lower.contains("secretkey")
                || lower.contains("api-key")
                || lower.contains("apikey");
    }

    @Override
    public String getConfigValue(String key, String defaultValue) {
        String val = null;
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            try {
                SysConfig cfg = sysConfigMapper.selectOne(new QueryWrapper<SysConfig>().eq("config_key", key));
                if (cfg != null) {
                    val = cfg.getConfigValue();
                }
            } catch (Exception e) {
                System.err.println("Query config failed: " + e.getMessage());
            }
        }
        if (val == null) {
            val = mockConfigs.stream()
                    .filter(c -> key.equals(c.getConfigKey()))
                    .map(SysConfig::getConfigValue)
                    .findFirst()
                    .orElse(defaultValue);
        }
        if (val != null && isSensitiveKey(key)) {
            val = com.myhouse.server.util.SecurityUtil.decrypt(val);
        }
        return val;
    }

    private void checkAndInsertConfig(String key, String defaultValue, String description) {
        try {
            SysConfig cfg = sysConfigMapper.selectOne(new QueryWrapper<SysConfig>().eq("config_key", key));
            if (cfg == null) {
                SysConfig newCfg = new SysConfig();
                newCfg.setConfigKey(key);
                newCfg.setConfigValue(defaultValue);
                newCfg.setDescription(description);
                newCfg.setCreateTime(LocalDateTime.now());
                newCfg.setUpdateTime(LocalDateTime.now());
                sysConfigMapper.insert(newCfg);
                System.out.println("Auto inserted missing config key to DB: " + key);
            }
        } catch (Exception e) {
            System.err.println("Auto insert config failed: " + e.getMessage());
        }
    }

    @Override
    public SaResult getPublicConfigs() {
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            checkAndInsertConfig("site.logo.url", "", "全站 LOGO 自定义图片链接");
            checkAndInsertConfig("site.logo.text", "RRTiamo", "网站 LOGO 旁边的展示文字");
            checkAndInsertConfig("site.favicon.url", "", "浏览器 Tab 标签 Favicon 图片链接");
            checkAndInsertConfig("site.title.default", "此间主人 | RRTiamo", "全站默认网页 Title 标题");
            checkAndInsertConfig("site.title.about", "春风不解别离意，今日方知我是春。", "关于作者页专属网页 Title 标题");
            checkAndInsertConfig("page.home.welcomeText", "spring", "主页开屏大字文案");
            checkAndInsertConfig("page.home.welcomeSubtitle", "此间主人", "主页开屏副标题/打字机小字");
            checkAndInsertConfig("page.home.heroBgUrl", "/assets/bg-video.mp4", "主页开屏背景图/视频 URL");
        }
        List<SysConfig> publicConfigs = new java.util.ArrayList<>();
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            try {
                publicConfigs = sysConfigMapper.selectList(
                        new QueryWrapper<SysConfig>()
                                .likeRight("config_key", "page.")
                                .or().eq("config_key", "now.content.json")
                                .or().likeRight("config_key", "love.stats.")
                                .or().likeRight("config_key", "site.")
                );
            } catch (Exception e) {
                System.err.println("Query public configs failed: " + e.getMessage());
            }
        }

        if (publicConfigs.isEmpty()) {
            mockConfigs.stream()
                    .filter(c -> c.getConfigKey() != null && (c.getConfigKey().startsWith("page.") || c.getConfigKey().startsWith("love.stats.") || c.getConfigKey().startsWith("site.") || "now.content.json".equals(c.getConfigKey())))
                    .forEach(publicConfigs::add);
        } else {
            String[] requiredKeys = {
                    "page.love.enable",
                    "page.letter.enable",
                    "page.now.enable",
                    "page.about.enable",
                    "page.footprints.enable",
                    "page.pond.enable",
                    "now.content.json",
                    "love.stats.startDate",
                    "love.stats.citiesCount",
                    "love.stats.flightDistance",
                    "love.stats.movieCount",
                    "love.stats.mealCount",
                    "site.beian.icp",
                    "site.beian.icpUrl",
                    "site.beian.police",
                    "site.beian.policeUrl"
            };
            for (String key : requiredKeys) {
                boolean exists = publicConfigs.stream().anyMatch(c -> key.equals(c.getConfigKey()));
                if (!exists) {
                    SysConfig fallback = mockConfigs.stream()
                            .filter(c -> key.equals(c.getConfigKey()))
                            .findFirst()
                            .orElse(null);
                    if (fallback != null) {
                        publicConfigs.add(fallback);
                    }
                }
            }
        }

        return SaResult.data(publicConfigs);
    }

    @Override
    public SaResult list() {
        List<SysConfig> resList = new java.util.ArrayList<>();
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            try {
                List<SysConfig> list = sysConfigMapper.selectList(null);
                for (SysConfig cfg : list) {
                    SysConfig copy = new SysConfig();
                    copy.setId(cfg.getId());
                    copy.setConfigKey(cfg.getConfigKey());
                    copy.setConfigValue(cfg.getConfigValue());
                    copy.setDescription(cfg.getDescription());
                    copy.setCreateTime(cfg.getCreateTime());
                    copy.setUpdateTime(cfg.getUpdateTime());

                    if (copy.getConfigKey() != null && isSensitiveKey(copy.getConfigKey())) {
                        copy.setConfigValue(com.myhouse.server.util.SecurityUtil.decrypt(copy.getConfigValue()));
                    }
                    resList.add(copy);
                }
                return SaResult.data(resList);
            } catch (Exception e) {
                System.err.println("Database config query failed, checking memory mock list. " + e.getMessage());
            }
        }

        for (SysConfig cfg : mockConfigs) {
            SysConfig copy = new SysConfig();
            copy.setConfigKey(cfg.getConfigKey());
            copy.setConfigValue(cfg.getConfigValue());
            copy.setDescription(cfg.getDescription());
            copy.setCreateTime(cfg.getCreateTime());
            copy.setUpdateTime(cfg.getUpdateTime());

            if (copy.getConfigKey() != null && isSensitiveKey(copy.getConfigKey())) {
                copy.setConfigValue(com.myhouse.server.util.SecurityUtil.decrypt(copy.getConfigValue()));
            }
            resList.add(copy);
        }
        return SaResult.data(resList);
    }

    @Override
    public SaResult saveConfig(SysConfig config) {
        // Fallback default save helper
        if (config == null || config.getConfigKey() == null) {
            return SaResult.error("配置项无效");
        }
        String val = config.getConfigValue();
        if (isSensitiveKey(config.getConfigKey())) {
            val = com.myhouse.server.util.SecurityUtil.encrypt(val);
        }

        boolean dbSuccess = false;
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            try {
                SysConfig dbCfg = sysConfigMapper.selectOne(new QueryWrapper<SysConfig>().eq("config_key", config.getConfigKey()));
                if (dbCfg != null) {
                    dbCfg.setConfigValue(val);
                    dbCfg.setUpdateTime(LocalDateTime.now());
                    sysConfigMapper.updateById(dbCfg);
                } else {
                    config.setConfigValue(val);
                    config.setCreateTime(LocalDateTime.now());
                    config.setUpdateTime(LocalDateTime.now());
                    sysConfigMapper.insert(config);
                }
                dbSuccess = true;
            } catch (Exception e) {
                System.err.println("Database config save failed. " + e.getMessage());
            }
        }

        // Sync to mockConfigs
        Optional<SysConfig> opt = mockConfigs.stream()
                .filter(c -> config.getConfigKey().equals(c.getConfigKey()))
                .findFirst();
        if (opt.isPresent()) {
            SysConfig target = opt.get();
            target.setConfigValue(val);
            target.setUpdateTime(LocalDateTime.now());
        } else {
            SysConfig n = new SysConfig();
            n.setConfigKey(config.getConfigKey());
            n.setConfigValue(val);
            n.setDescription(config.getDescription());
            n.setCreateTime(LocalDateTime.now());
            n.setUpdateTime(LocalDateTime.now());
            mockConfigs.add(n);
        }

        return SaResult.ok(dbSuccess ? "配置保存成功（已写入数据库）" : "配置保存成功（临时写入内存）");
    }

    @Override
    public SaResult batchSaveConfigs(List<SysConfig> configList) {
        if (configList == null || configList.isEmpty()) {
            return SaResult.error("配置项列表不能为空");
        }

        List<SysConfig> encryptedList = new java.util.ArrayList<>();
        for (SysConfig cfg : configList) {
            SysConfig encCfg = new SysConfig();
            encCfg.setConfigKey(cfg.getConfigKey());
            encCfg.setDescription(cfg.getDescription());

            String val = cfg.getConfigValue();
            if (cfg.getConfigKey() != null && isSensitiveKey(cfg.getConfigKey())) {
                val = com.myhouse.server.util.SecurityUtil.encrypt(val);
            }
            encCfg.setConfigValue(val);
            encryptedList.add(encCfg);
        }

        boolean dbSuccess = false;
        if (MyBatisPlusConfig.isDbAvailable() && sysConfigMapper != null) {
            try {
                for (SysConfig cfg : encryptedList) {
                    if (cfg.getConfigKey() == null) continue;
                    SysConfig dbCfg = sysConfigMapper.selectOne(new QueryWrapper<SysConfig>().eq("config_key", cfg.getConfigKey()));
                    if (dbCfg != null) {
                        dbCfg.setConfigValue(cfg.getConfigValue());
                        dbCfg.setUpdateTime(LocalDateTime.now());
                        sysConfigMapper.updateById(dbCfg);
                    } else {
                        cfg.setCreateTime(LocalDateTime.now());
                        cfg.setUpdateTime(LocalDateTime.now());
                        sysConfigMapper.insert(cfg);
                    }
                }
                dbSuccess = true;
            } catch (Exception e) {
                System.err.println("Database config batch update failed. " + e.getMessage());
            }
        }

        for (SysConfig cfg : encryptedList) {
            if (cfg.getConfigKey() == null) continue;
            Optional<SysConfig> opt = mockConfigs.stream()
                    .filter(c -> cfg.getConfigKey().equals(c.getConfigKey()))
                    .findFirst();
            if (opt.isPresent()) {
                SysConfig target = opt.get();
                target.setConfigValue(cfg.getConfigValue());
                target.setUpdateTime(LocalDateTime.now());
            } else {
                SysConfig n = new SysConfig();
                n.setConfigKey(cfg.getConfigKey());
                n.setConfigValue(cfg.getConfigValue());
                n.setDescription(cfg.getDescription());
                n.setCreateTime(LocalDateTime.now());
                n.setUpdateTime(LocalDateTime.now());
                mockConfigs.add(n);
            }
        }

        return SaResult.ok(dbSuccess ? "配置更新成功（数据库已同步）" : "配置更新成功（本地内存缓存同步）");
    }

    private java.io.File getApplicationYmlFile(String path) {
        java.io.File file = new java.io.File(path);
        if (file.exists()) {
            return file;
        }
        return null;
    }

    @Override
    public SaResult getDatabaseConfig() {
        DatabaseConfig config = null;
        try {
            String[] paths = {
                    "src/main/resources/application.yml",
                    "server/src/main/resources/application.yml",
                    "target/classes/application.yml",
                    "server/target/classes/application.yml"
            };
            for (String p : paths) {
                java.io.File f = getApplicationYmlFile(p);
                if (f != null) {
                    config = readDatabaseConfig(f);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to read database config: " + e.getMessage());
        }
        if (config == null) {
            config = new DatabaseConfig();
            config.setUrl("jdbc:mysql://localhost:3306/my_house?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&allowMultiQueries=true");
            config.setUsername("root");
            config.setPassword("root");
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        }
        return SaResult.data(config);
    }

    @Override
    public SaResult updateDatabaseConfig(DatabaseConfig config) {
        if (config == null || config.getUrl() == null || config.getUsername() == null || config.getPassword() == null) {
            return SaResult.error("数据库配置参数不完整");
        }

        if (config.getUrl().startsWith("jdbc:mysql:")) {
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        } else if (config.getUrl().startsWith("jdbc:postgresql:")) {
            config.setDriverClassName("org.postgresql.Driver");
        }

        boolean updated = false;
        String[] paths = {
                "src/main/resources/application.yml",
                "server/src/main/resources/application.yml",
                "target/classes/application.yml",
                "server/target/classes/application.yml"
        };
        for (String p : paths) {
            java.io.File f = getApplicationYmlFile(p);
            if (f != null) {
                try {
                    writeDatabaseConfig(f, config);
                    updated = true;
                } catch (Exception e) {
                    System.err.println("Failed to write database config to " + p + ": " + e.getMessage());
                }
            }
        }

        if (updated) {
            return SaResult.ok("数据库配置已保存到配置文件，重启后端服务即可生效！");
        } else {
            return SaResult.error("未找到本地的配置文件 application.yml，修改失败");
        }
    }

    private DatabaseConfig readDatabaseConfig(java.io.File ymlFile) throws Exception {
        DatabaseConfig config = new DatabaseConfig();
        if (ymlFile == null || !ymlFile.exists()) {
            return config;
        }
        List<String> lines = java.nio.file.Files.readAllLines(ymlFile.toPath(), java.nio.charset.StandardCharsets.UTF_8);
        boolean inDatasource = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("datasource:")) {
                inDatasource = true;
                continue;
            }
            if (inDatasource) {
                if (!line.isEmpty() && !line.startsWith("   ") && !trimmed.startsWith("#")) {
                    inDatasource = false;
                    continue;
                }
                if (trimmed.startsWith("driver-class-name:")) {
                    config.setDriverClassName(trimmed.substring("driver-class-name:".length()).trim());
                } else if (trimmed.startsWith("url:")) {
                    config.setUrl(trimmed.substring("url:".length()).trim());
                } else if (trimmed.startsWith("username:")) {
                    config.setUsername(trimmed.substring("username:".length()).trim());
                } else if (trimmed.startsWith("password:")) {
                    config.setPassword(trimmed.substring("password:".length()).trim());
                }
            }
        }
        return config;
    }

    private void writeDatabaseConfig(java.io.File ymlFile, DatabaseConfig config) throws Exception {
        if (ymlFile == null || !ymlFile.exists()) {
            return;
        }
        List<String> lines = java.nio.file.Files.readAllLines(ymlFile.toPath(), java.nio.charset.StandardCharsets.UTF_8);
        List<String> newLines = new java.util.ArrayList<>();
        boolean inDatasource = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("datasource:")) {
                inDatasource = true;
                newLines.add(line);
                continue;
            }
            if (inDatasource) {
                if (!line.isEmpty() && !line.startsWith("   ") && !trimmed.startsWith("#")) {
                    inDatasource = false;
                    newLines.add(line);
                    continue;
                }
                if (trimmed.startsWith("driver-class-name:")) {
                    int indent = line.indexOf("driver-class-name:");
                    String spaces = line.substring(0, indent);
                    newLines.add(spaces + "driver-class-name: " + config.getDriverClassName());
                } else if (trimmed.startsWith("url:")) {
                    int indent = line.indexOf("url:");
                    String spaces = line.substring(0, indent);
                    newLines.add(spaces + "url: " + config.getUrl());
                } else if (trimmed.startsWith("username:")) {
                    int indent = line.indexOf("username:");
                    String spaces = line.substring(0, indent);
                    newLines.add(spaces + "username: " + config.getUsername());
                } else if (trimmed.startsWith("password:")) {
                    int indent = line.indexOf("password:");
                    String spaces = line.substring(0, indent);
                    newLines.add(spaces + "password: " + config.getPassword());
                } else {
                    newLines.add(line);
                }
            } else {
                newLines.add(line);
            }
        }
        java.nio.file.Files.write(ymlFile.toPath(), newLines, java.nio.charset.StandardCharsets.UTF_8);
    }
}
