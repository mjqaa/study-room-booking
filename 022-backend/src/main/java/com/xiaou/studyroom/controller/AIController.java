package com.xiaou.studyroom.controller;

import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AIController {

    @Autowired
    private AIService aiService;

    /**
     * 发送消息给AI助手
     */
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        Map<String, Object> response = aiService.chat(message);
        return Result.success(response);
    }

    /**
     * 发送消息给管理员AI助手
     */
    @PostMapping("/admin/chat")
    public Result<Map<String, Object>> adminChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        Map<String, Object> response = aiService.adminChat(message);
        return Result.success(response);
    }

    /**
     * 获取AI助手的功能介绍
     */
    @GetMapping("/features")
    public Result<List<Map<String, Object>>> getFeatures() {
        List<Map<String, Object>> features = aiService.getFeatures();
        return Result.success(features);
    }

    /**
     * 获取管理员AI助手的功能介绍
     */
    @GetMapping("/admin/features")
    public Result<List<Map<String, Object>>> getAdminFeatures() {
        List<Map<String, Object>> features = aiService.getAdminFeatures();
        return Result.success(features);
    }

    /**
     * 获取快捷统计数据
     */
    @GetMapping("/admin/quick-stats")
    public Result<List<Map<String, Object>>> getQuickStats() {
        List<Map<String, Object>> stats = aiService.getQuickStats();
        return Result.success(stats);
    }

    /**
     * 获取学习建议
     */
    @GetMapping("/study-tips")
    public Result<Map<String, Object>> getStudyTips() {
        Map<String, Object> tips = aiService.getStudyTips();
        return Result.success(tips);
    }
}
