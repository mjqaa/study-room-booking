package com.xiaou.studyroom.service;

import java.util.List;
import java.util.Map;

public interface AIService {

    /**
     * 与AI助手对话
     */
    Map<String, Object> chat(String message);

    /**
     * 与管理员AI助手对话
     */
    Map<String, Object> adminChat(String message);

    /**
     * 获取AI助手功能列表
     */
    List<Map<String, Object>> getFeatures();

    /**
     * 获取管理员AI助手功能列表
     */
    List<Map<String, Object>> getAdminFeatures();

    /**
     * 获取学习建议
     */
    Map<String, Object> getStudyTips();

    /**
     * 获取快捷统计数据
     */
    List<Map<String, Object>> getQuickStats();
}
