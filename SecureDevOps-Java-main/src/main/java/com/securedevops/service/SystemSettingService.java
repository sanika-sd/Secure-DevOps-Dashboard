package com.securedevops.service;

import com.securedevops.entity.SystemSetting;
import com.securedevops.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SystemSettingService {

    private final SystemSettingRepository settingRepository;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public SystemSettingService(SystemSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public String getSetting(String key, String defaultValue) {
        return cache.computeIfAbsent(key, k ->
                settingRepository.findBySettingKey(k)
                        .map(SystemSetting::getSettingValue)
                        .orElse(defaultValue));
    }

    @Transactional
    public void updateSetting(String key, String value, String category, String description) {
        SystemSetting setting = settingRepository.findBySettingKey(key)
                .orElse(new SystemSetting(key, value, category, description));
        setting.setSettingValue(value);
        settingRepository.save(setting);
        cache.put(key, value != null ? value : "");
    }

    public Map<String, String> getAllSettings() {
        Map<String, String> map = new HashMap<>();
        settingRepository.findAll().forEach(s -> {
            map.put(s.getSettingKey(), s.getSettingValue());
            cache.put(s.getSettingKey(), s.getSettingValue());
        });
        return map;
    }

    public List<SystemSetting> getSettingsByCategory(String category) {
        return settingRepository.findByCategoryOrderBySettingKeyAsc(category);
    }

    @Transactional
    public void updateAll(Map<String, String> newSettings) {
        newSettings.forEach((key, val) -> {
            settingRepository.findBySettingKey(key).ifPresent(s -> {
                s.setSettingValue(val);
                settingRepository.save(s);
                cache.put(key, val);
            });
        });
    }
}
