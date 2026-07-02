package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.SysConfig;

import java.util.List;

public interface SysConfigService {
    SaResult list();
    SaResult getPublicConfigs();
    SaResult saveConfig(SysConfig config);
    SaResult batchSaveConfigs(List<SysConfig> configs);
    String getConfigValue(String key, String defaultValue);
    SaResult getDatabaseConfig();

    public static class DatabaseConfig {
        private String url;
        private String username;
        private String password;
        private String driverClassName;

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getDriverClassName() { return driverClassName; }
        public void setDriverClassName(String driverClassName) { this.driverClassName = driverClassName; }
    }

    SaResult updateDatabaseConfig(DatabaseConfig config);
}
