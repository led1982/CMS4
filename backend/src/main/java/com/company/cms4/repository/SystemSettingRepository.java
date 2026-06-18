package com.company.cms4.repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class SystemSettingRepository {
    private final Map<String, SystemSetting> settings = new ConcurrentHashMap<>();

    public SystemSettingRepository() {
        save("file.maxSingleFileMb", "10", false, "seed");
        save("file.maxRequestMb", "20", false, "seed");
        save("security.secretToken", "local-development-secret", true, "seed");
        save("cors.devOrigins", "http://localhost:5173,http://localhost:8080", false, "seed");
    }

    public SystemSetting save(String key, String value, boolean secret, String actor) {
        var setting = new SystemSetting(key, value, secret, Instant.now(), actor);
        settings.put(key, setting);
        return setting;
    }

    public List<SystemSetting> list() {
        return settings.values().stream().sorted(Comparator.comparing(SystemSetting::key)).toList();
    }

    public record SystemSetting(String key, String value, boolean secret, Instant updatedAt, String updatedBy) {
    }
}
