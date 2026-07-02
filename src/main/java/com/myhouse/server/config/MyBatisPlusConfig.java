package com.myhouse.server.config;
 
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myhouse.server.entity.Blog;
import com.myhouse.server.entity.LoveEntry;
import com.myhouse.server.entity.GalleryPhoto;
import com.myhouse.server.entity.LoveBucketItem;
import com.myhouse.server.entity.LoveTimeCapsule;
import com.myhouse.server.entity.TimeLetter;
import com.myhouse.server.entity.Achievement;
import com.myhouse.server.entity.AchievementMeta;
import com.myhouse.server.mapper.BlogMapper;
import com.myhouse.server.mapper.AchievementMapper;
import com.myhouse.server.mapper.AchievementMetaMapper;
import com.myhouse.server.mapper.LoveEntryMapper;
import com.myhouse.server.mapper.GalleryPhotoMapper;
import com.myhouse.server.mapper.LoveBucketItemMapper;
import com.myhouse.server.mapper.LoveTimeCapsuleMapper;
import com.myhouse.server.mapper.TimeLetterMapper;
import com.myhouse.server.mapper.DbInitMapper;
import jakarta.annotation.PostConstruct;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
 
import javax.sql.DataSource;
import java.io.InputStream;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
 
@Configuration
@MapperScan("com.myhouse.server.mapper")
public class MyBatisPlusConfig {
 
    @Autowired
    private BlogMapper blogMapper;

    @Autowired
    private LoveEntryMapper loveEntryMapper;

    @Autowired
    private GalleryPhotoMapper galleryPhotoMapper;

    @Autowired
    private LoveBucketItemMapper loveBucketItemMapper;

    @Autowired
    private LoveTimeCapsuleMapper loveTimeCapsuleMapper;

    @Autowired
    private TimeLetterMapper timeLetterMapper;

    @Autowired
    private AchievementMapper achievementMapper;

    @Autowired
    private AchievementMetaMapper achievementMetaMapper;

    @Autowired
    private DbInitMapper dbInitMapper;
 
    @Autowired
    private DataSource dataSource;
 
    private static boolean dbAvailable = false;
 
    public static boolean isDbAvailable() {
        return dbAvailable;
    }

    private boolean checkTableExists(String tableName) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            java.sql.DatabaseMetaData metaData = conn.getMetaData();
            try (java.sql.ResultSet rs = metaData.getTables(null, null, tableName, null)) {
                return rs.next();
            }
        } catch (Exception e) {
            try (java.sql.Connection conn = dataSource.getConnection();
                 java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute("SELECT 1 FROM " + tableName + " LIMIT 1");
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    private boolean checkColumnExists(String tableName, String columnName) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            java.sql.DatabaseMetaData metaData = conn.getMetaData();
            try (java.sql.ResultSet rs = metaData.getColumns(null, null, tableName, columnName)) {
                return rs.next();
            }
        } catch (Exception e) {
            try (java.sql.Connection conn = dataSource.getConnection();
                 java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute("SELECT " + columnName + " FROM " + tableName + " LIMIT 1");
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    private void upgradeSchemaIfNeeded() {
        try {
            if (!checkColumnExists("note", "mood")) {
                dbInitMapper.upgradeNoteTableMood();
                System.out.println("[Database Upgrade] Added column 'mood' to 'note' table.");
            }
            if (!checkColumnExists("love_entry", "longitude")) {
                dbInitMapper.upgradeLoveEntryTableCoordinates();
                System.out.println("[Database Upgrade] Added columns 'longitude/latitude' to 'love_entry' table.");
            }
            if (!checkColumnExists("gallery_photo", "longitude")) {
                dbInitMapper.upgradeGalleryPhotoTableCoordinates();
                System.out.println("[Database Upgrade] Added columns 'longitude/latitude' to 'gallery_photo' table.");
            }
            if (!checkColumnExists("love_entry", "footprint_type")) {
                dbInitMapper.upgradeLoveEntryTableFootprintType();
                System.out.println("[Database Upgrade] Added column 'footprint_type' to 'love_entry' table.");
            }
            if (!checkColumnExists("gallery_photo", "footprint_type")) {
                dbInitMapper.upgradeGalleryPhotoTableFootprintType();
                System.out.println("[Database Upgrade] Added column 'footprint_type' to 'gallery_photo' table.");
            }
            if (!checkColumnExists("love_time_capsule", "bypass_code")) {
                dbInitMapper.upgradeLoveTimeCapsuleTableBypassCodeAndPrompt();
                System.out.println("[Database Upgrade] Added columns 'bypass_code/prompt' to 'love_time_capsule' table.");
            }
            if (!checkColumnExists("time_letter", "images")) {
                dbInitMapper.upgradeTimeLetterTableImages();
                System.out.println("[Database Upgrade] Added column 'images' to 'time_letter' table.");
            }
        } catch (Exception e) {
            System.err.println("[Database Warning] Check or upgrade schema failed: " + e.getMessage());
        }
    }
 
    @PostConstruct
    public void initDatabase() {
        try {
            // 如果 sys_config 或 blog 表已经存在，则认为数据库已经初始化过，检测并补充创建 note 表
            if (checkTableExists("sys_config") || checkTableExists("blog")) {
                System.out.println("[Database] Database tables already exist. Checking for missing tables...");
                if (!checkTableExists("note")) {
                    dbInitMapper.createNoteTable();
                    System.out.println("[Database] Note table created dynamically for upgrade.");
                }
                if (!checkTableExists("love_bucket_item")) {
                    dbInitMapper.createLoveBucketItemTable();
                    System.out.println("[Database] Love bucket item table created dynamically.");
                }
                if (!checkTableExists("love_time_capsule")) {
                    dbInitMapper.createLoveTimeCapsuleTable();
                    System.out.println("[Database] Love time capsule table created dynamically.");
                }
                if (!checkTableExists("time_letter")) {
                    dbInitMapper.createTimeLetterTable();
                    System.out.println("[Database] Time letter table created dynamically.");
                }
                if (!checkTableExists("footprint_category")) {
                    dbInitMapper.createFootprintCategoryTable();
                    dbInitMapper.insertDefaultFootprintCategories();
                    System.out.println("[Database] Footprint category table created and seeded dynamically.");
                }
                if (!checkTableExists("achievement")) {
                    dbInitMapper.createAchievementTable();
                    System.out.println("[Database] Achievement table created dynamically.");
                }
                if (!checkTableExists("achievement_meta")) {
                    dbInitMapper.createAchievementMetaTable();
                    dbInitMapper.insertDefaultAchievementMetas();
                    System.out.println("[Database] Achievement meta table created and seeded dynamically.");
                }
                boolean needSeed = false;
                if (!checkTableExists("pond_feedback")) {
                    dbInitMapper.createPondFeedbackTable();
                    needSeed = true;
                    System.out.println("[Database] Pond feedback table created dynamically.");
                }
                if (!checkTableExists("pond_feedback_reply")) {
                    dbInitMapper.createPondFeedbackReplyTable();
                    System.out.println("[Database] Pond feedback reply table created dynamically.");
                }
                if (!checkTableExists("pond_feedback_like")) {
                    dbInitMapper.createPondFeedbackLikeTable();
                    System.out.println("[Database] Pond feedback like table created dynamically.");
                }
                if (!checkTableExists("pond_tag")) {
                    dbInitMapper.createPondTagTable();
                    dbInitMapper.insertDefaultPondTags();
                    System.out.println("[Database] Pond tag table created and seeded dynamically.");
                }
                if (!checkTableExists("pond_feedback_type")) {
                    dbInitMapper.createPondFeedbackTypeTable();
                    dbInitMapper.insertDefaultPondFeedbackTypes();
                    System.out.println("[Database] Pond feedback type table created and seeded dynamically.");
                }
                if (!checkTableExists("pond_feedback_tag")) {
                    dbInitMapper.createPondFeedbackTagTable();
                    System.out.println("[Database] Pond feedback tag table created dynamically.");
                }
                if (!checkTableExists("friend_link")) {
                    dbInitMapper.createFriendLinkTable();
                    dbInitMapper.insertDefaultFriendLinks();
                    System.out.println("[Database] Friend link table created and seeded dynamically.");
                }
                if (!needSeed) {
                    try (java.sql.Connection conn = dataSource.getConnection();
                         java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM pond_feedback")) {
                        if (rs.next() && rs.getInt(1) == 0) {
                            needSeed = true;
                            System.out.println("[Database] Pond feedback table is empty. Forcing seed data insertion.");
                        }
                    } catch (Exception e) {
                        System.err.println("[Database Warning] Check empty pond_feedback table failed: " + e.getMessage());
                    }
                }
                if (needSeed) {
                    try {
                        dbInitMapper.insertDefaultPondFeedbacks();
                        dbInitMapper.insertDefaultPondReplies();
                        dbInitMapper.insertDefaultPondFeedbackTags();
                        System.out.println("[Database] Seeded default feedback dataset.");
                    } catch (Exception e) {
                        System.err.println("Seeding default feedbacks failed: " + e.getMessage());
                    }
                }
                upgradeSchemaIfNeeded();
                normalizeLegacyLocalAssetUrls();
                syncMissingSeedData();
                dbAvailable = true;
                return;
            }

            System.out.println("[Database] Tables not found. Initializing database schema...");
            
            // Invoke SQL mapping methods defined in Mapper XML (No drop table call)
            dbInitMapper.createCategoryTable();
            dbInitMapper.createBlogTable();
            dbInitMapper.createLoveEntryTable();
            dbInitMapper.createGalleryPhotoTable();
            dbInitMapper.createSysConfigTable();
            dbInitMapper.createNoteTable();
            dbInitMapper.createLoveBucketItemTable();
            dbInitMapper.createLoveTimeCapsuleTable();
            dbInitMapper.createTimeLetterTable();
            dbInitMapper.createFootprintCategoryTable();
            dbInitMapper.createAchievementTable();
            dbInitMapper.createAchievementMetaTable();
            dbInitMapper.createPondFeedbackTable();
            dbInitMapper.createPondFeedbackReplyTable();
            dbInitMapper.createPondFeedbackLikeTable();
            dbInitMapper.createPondTagTable();
            dbInitMapper.createPondFeedbackTypeTable();
            dbInitMapper.createPondFeedbackTagTable();
            dbInitMapper.createFriendLinkTable();
            System.out.println("[Database] All tables created successfully.");
  
            dbInitMapper.insertDefaultCategories();
            dbInitMapper.insertDefaultSysConfigs();
            dbInitMapper.insertDefaultFootprintCategories();
            dbInitMapper.insertDefaultAchievementMetas();
            dbInitMapper.insertDefaultPondTags();
            dbInitMapper.insertDefaultPondFeedbackTypes();
            dbInitMapper.insertDefaultPondFeedbacks();
            dbInitMapper.insertDefaultPondReplies();
            dbInitMapper.insertDefaultPondFeedbackTags();
            dbInitMapper.insertDefaultFriendLinks();
            System.out.println("[Database] Categories, configs, and pond feedback seeds created.");
  
            dbAvailable = true;
  
            System.out.println("[Database] Loading seed articles and photos from seeds.json...");
            loadSeedData();
  
        } catch (Exception e) {
            dbAvailable = false;
            System.err.println("[Database Warning] Database initialization failed. Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void normalizeLegacyLocalAssetUrls() {
        try {
            dbInitMapper.normalizeBlogAssetUrls();
            dbInitMapper.normalizeLoveEntryAssetUrls();
            dbInitMapper.normalizeGalleryAssetUrls();
            if (checkTableExists("love_bucket_item")) {
                dbInitMapper.normalizeLoveBucketAssetUrls();
            }
            System.out.println("[Database Upgrade] Legacy localhost asset URLs normalized.");
        } catch (Exception e) {
            System.err.println("[Database Warning] Normalize legacy asset URLs failed: " + e.getMessage());
        }
    }
 
    private void loadSeedData() {
        try (InputStream is = getClass().getResourceAsStream("/seeds.json")) {
            if (is == null) {
                System.err.println("[Database Warning] seeds.json not found in resources!");
                return;
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(is);

            // 1. Seed Articles
            JsonNode articles = root.get("articles");
            if (articles != null && articles.isArray()) {
                for (JsonNode node : articles) {
                    Blog b = new Blog();
                    b.setSlug(node.get("slug").asText());
                    b.setTitle(node.get("title").asText());
                    b.setSummary(node.get("summary").asText());
                    b.setContent(node.get("content").asText());
                    b.setCategoryId(node.get("categoryId").asLong());
                    b.setMood(node.get("mood").asText());
                    b.setTags(node.get("tags").asText());
                    b.setCover(node.get("cover").asText());
                    b.setAuthor(node.get("author").asText());
                    b.setVisibility(node.get("visibility").asText());
                    b.setViews(node.get("views").asInt());
                    b.setCreateTime(LocalDateTime.now().minusDays(5));
                    b.setUpdateTime(LocalDateTime.now().minusDays(5));
                    blogMapper.insert(b);
                }
                System.out.println("[Database] Articles seeded successfully.");
            }

            // 2. Seed Love Entries
            JsonNode loveEntries = root.get("loveEntries");
            if (loveEntries != null && loveEntries.isArray()) {
                for (JsonNode node : loveEntries) {
                    LoveEntry le = new LoveEntry();
                    le.setSlug(node.get("slug").asText());
                    le.setTitle(node.get("title").asText());
                    le.setDate(LocalDateTime.parse(node.get("date").asText()));
                    le.setLocation(node.get("location").asText());
                    le.setMood(node.get("mood").asText());
                    le.setVisibility(node.get("visibility").asText());
                    le.setCover(node.get("cover").asText());
                    le.setContent(node.get("content").asText());
                    if (node.has("longitude") && !node.get("longitude").isNull()) {
                        le.setLongitude(node.get("longitude").asDouble());
                    }
                    if (node.has("latitude") && !node.get("latitude").isNull()) {
                        le.setLatitude(node.get("latitude").asDouble());
                    }
                    le.setCreateTime(LocalDateTime.now());
                    le.setUpdateTime(LocalDateTime.now());
                    loveEntryMapper.insert(le);
                }
                System.out.println("[Database] Love entries seeded successfully.");
            }

            // 3. Seed Gallery Photos
            JsonNode galleryPhotos = root.get("galleryPhotos");
            if (galleryPhotos != null && galleryPhotos.isArray()) {
                for (JsonNode node : galleryPhotos) {
                    GalleryPhoto p = new GalleryPhoto();
                    p.setSlug(node.get("slug").asText());
                    p.setTitle(node.get("title").asText());
                    p.setDate(LocalDateTime.parse(node.get("date").asText()));
                    p.setCamera(node.get("camera").asText());
                    p.setLens(node.get("lens").asText());
                    p.setFilmStock(node.get("filmStock").asText());
                    p.setSettings(node.get("settings").asText());
                    p.setLocation(node.get("location").asText());
                    p.setSrc(node.get("src").asText());
                    p.setDescription(node.get("description").asText());
                    p.setType(node.get("type").asText());
                    if (node.has("longitude") && !node.get("longitude").isNull()) {
                        p.setLongitude(node.get("longitude").asDouble());
                    }
                    if (node.has("latitude") && !node.get("latitude").isNull()) {
                        p.setLatitude(node.get("latitude").asDouble());
                    }
                    p.setCreateTime(LocalDateTime.now());
                    p.setUpdateTime(LocalDateTime.now());
                    galleryPhotoMapper.insert(p);
                }
                System.out.println("[Database] Gallery photos seeded successfully.");
            }

            // 4. Seed Love Bucket Items
            JsonNode loveBucketItems = root.get("loveBucketItems");
            if (loveBucketItems != null && loveBucketItems.isArray()) {
                for (JsonNode node : loveBucketItems) {
                    LoveBucketItem item = new LoveBucketItem();
                    item.setTitle(node.get("title").asText());
                    item.setCompleted(node.get("completed").asBoolean());
                    if (node.has("completedDate") && !node.get("completedDate").isNull()) {
                        item.setCompletedDate(node.get("completedDate").asText());
                    }
                    if (node.has("cover") && !node.get("cover").isNull()) {
                        item.setCover(node.get("cover").asText());
                    }
                    if (node.has("thoughts") && !node.get("thoughts").isNull()) {
                        item.setThoughts(node.get("thoughts").asText());
                    }
                    item.setCategory(node.get("category").asText());
                    item.setCreateTime(LocalDateTime.now());
                    item.setUpdateTime(LocalDateTime.now());
                    loveBucketItemMapper.insert(item);
                }
                System.out.println("[Database] Love bucket items seeded successfully.");
            }

            // 5. Seed Love Time Capsules
            JsonNode loveTimeCapsules = root.get("loveTimeCapsules");
            if (loveTimeCapsules != null && loveTimeCapsules.isArray()) {
                for (JsonNode node : loveTimeCapsules) {
                    LoveTimeCapsule capsule = new LoveTimeCapsule();
                    capsule.setTitle(node.get("title").asText());
                    capsule.setSender(node.get("sender").asText());
                    capsule.setReceiver(node.get("receiver").asText());
                    capsule.setWriteDate(node.get("writeDate").asText());
                    capsule.setOpenDate(node.get("openDate").asText());
                    capsule.setContent(node.get("content").asText());
                    if (node.has("bypassCode") && !node.get("bypassCode").isNull()) {
                        capsule.setBypassCode(node.get("bypassCode").asText());
                    }
                    if (node.has("prompt") && !node.get("prompt").isNull()) {
                        capsule.setPrompt(node.get("prompt").asText());
                    }
                    capsule.setCreateTime(LocalDateTime.now());
                    capsule.setUpdateTime(LocalDateTime.now());
                    loveTimeCapsuleMapper.insert(capsule);
                }
                System.out.println("[Database] Love time capsules seeded successfully.");
            }

            // 5b. Seed Time Letters
            JsonNode timeLetters = root.get("timeLetters");
            if (timeLetters != null && timeLetters.isArray()) {
                for (JsonNode node : timeLetters) {
                    TimeLetter letter = new TimeLetter();
                    letter.setTitle(node.get("title").asText());
                    letter.setTargetDate(node.get("targetDate").asText());
                    letter.setBypassCode(node.has("bypassCode") && !node.get("bypassCode").isNull() ? node.get("bypassCode").asText() : "");
                    letter.setPrompt(node.has("prompt") && !node.get("prompt").isNull() ? node.get("prompt").asText() : "");
                    letter.setContent(node.get("content").asText());
                    letter.setCreateTime(LocalDateTime.now());
                    letter.setUpdateTime(LocalDateTime.now());
                    timeLetterMapper.insert(letter);
                }
                System.out.println("[Database] Time letters seeded successfully.");
            }

            // 6. Seed Achievements
            JsonNode achievements = root.get("achievements");
            if (achievements != null && achievements.isArray()) {
                for (JsonNode node : achievements) {
                    Achievement a = new Achievement();
                    a.setTitle(node.get("title").asText());
                    a.setDescription(node.get("description").asText());
                    a.setCategory(node.get("category").asText());
                    a.setLevel(node.get("level").asText());
                    a.setAchieveDate(LocalDateTime.parse(node.get("achieveDate").asText()));
                    a.setCover(node.has("cover") ? node.get("cover").asText() : "");
                    a.setIcon(node.has("icon") ? node.get("icon").asText() : "");
                    a.setCreateTime(LocalDateTime.now());
                    a.setUpdateTime(LocalDateTime.now());
                    achievementMapper.insert(a);
                }
                System.out.println("[Database] Achievements seeded successfully.");
            }
        } catch (Exception e) {
            System.err.println("[Database Error] Seeding failed: " + e.getMessage());
        }
    }

    private void syncMissingSeedData() {
        try (InputStream is = getClass().getResourceAsStream("/seeds.json")) {
            if (is == null) {
                System.err.println("[Database Warning] seeds.json not found in resources for sync!");
                return;
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(is);

            // 同步新增文章 (根据 slug)
            JsonNode articles = root.get("articles");
            if (articles != null && articles.isArray()) {
                for (JsonNode node : articles) {
                    String slug = node.get("slug").asText();
                    Long count = blogMapper.selectCount(new QueryWrapper<Blog>().eq("slug", slug));
                    if (count == null || count == 0) {
                        Blog b = new Blog();
                        b.setSlug(slug);
                        b.setTitle(node.get("title").asText());
                        b.setSummary(node.get("summary").asText());
                        b.setContent(node.get("content").asText());
                        b.setCategoryId(node.get("categoryId").asLong());
                        b.setMood(node.get("mood").asText());
                        b.setTags(node.get("tags").asText());
                        b.setCover(node.get("cover").asText());
                        b.setAuthor(node.get("author").asText());
                        b.setVisibility(node.get("visibility").asText());
                        b.setViews(node.get("views").asInt());
                        b.setCreateTime(LocalDateTime.now().minusDays(5));
                        b.setUpdateTime(LocalDateTime.now().minusDays(5));
                        blogMapper.insert(b);
                        System.out.println("[Database Sync] Injected missing seed article: " + slug);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Database Warning] Sync missing seed data failed: " + e.getMessage());
        }
    }
}
