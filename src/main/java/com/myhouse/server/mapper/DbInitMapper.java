package com.myhouse.server.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DbInitMapper {
    void dropOldTables();
    void createCategoryTable();
    void createBlogTable();
    void createLoveEntryTable();
    void createGalleryPhotoTable();
    void createSysConfigTable();
    void createNoteTable();
    void insertDefaultCategories();
    void insertDefaultSysConfigs();
    void upgradeNoteTableMood();
    void upgradeLoveEntryTableCoordinates();
    void upgradeGalleryPhotoTableCoordinates();
    void createLoveBucketItemTable();
    void createLoveTimeCapsuleTable();
    void upgradeLoveEntryTableFootprintType();
    void upgradeGalleryPhotoTableFootprintType();
    void normalizeBlogAssetUrls();
    void normalizeLoveEntryAssetUrls();
    void normalizeGalleryAssetUrls();
    void normalizeLoveBucketAssetUrls();
    void createFootprintCategoryTable();
    void insertDefaultFootprintCategories();
    void createAchievementTable();
    void createAchievementMetaTable();
    void insertDefaultAchievementMetas();

    void createPondFeedbackTable();
    void createPondFeedbackReplyTable();
    void createPondFeedbackLikeTable();
    void createPondTagTable();
    void createPondFeedbackTagTable();
    void insertDefaultPondTags();
    void insertDefaultPondFeedbacks();
    void insertDefaultPondReplies();
    void insertDefaultPondFeedbackTags();

    void createPondFeedbackTypeTable();
    void insertDefaultPondFeedbackTypes();

    void createFriendLinkTable();
    void insertDefaultFriendLinks();
    void upgradeLoveTimeCapsuleTableBypassCodeAndPrompt();
    void createTimeLetterTable();
    void upgradeTimeLetterTableImages();
}
