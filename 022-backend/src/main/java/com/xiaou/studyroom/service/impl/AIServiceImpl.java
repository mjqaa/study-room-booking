package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xiaou.studyroom.config.AIConfig;
import com.xiaou.studyroom.entity.Reservation;
import com.xiaou.studyroom.entity.StudyDuration;
import com.xiaou.studyroom.entity.User;
import com.xiaou.studyroom.mapper.ReservationMapper;
import com.xiaou.studyroom.mapper.StudyDurationMapper;
import com.xiaou.studyroom.mapper.UserMapper;
import com.xiaou.studyroom.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
public class AIServiceImpl implements AIService {

    @Autowired
    private AIConfig aiConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private StudyDurationMapper studyDurationMapper;

    private static final String SYSTEM_PROMPT = "你是一个学习助手AI，专门为自习室预约系统的用户提供帮助。请用友好、专业的语言回答用户的问题。";

    private static final String ADMIN_SYSTEM_PROMPT = "你是一个管理员助手AI，专门为自习室预约系统的管理员提供数据分析和管理建议。请用专业、简洁的语言回答问题。";

    private static final Map<String, String> FAQ_ANSWERS = new HashMap<>();
    private static final Map<String, String> ADMIN_FAQ_ANSWERS = new HashMap<>();

    static {
        FAQ_ANSWERS.put("预约", "您可以在首页选择自习室和座位进行预约，请确保提前预约并按时签到。");
        FAQ_ANSWERS.put("座位", "系统提供多种座位类型，包括普通座位、双人座位和VIP座位，您可以根据需求选择。");
        FAQ_ANSWERS.put("签到", "请在预约开始时间前15分钟内进行签到，超时未签到将扣除信用分。");
        FAQ_ANSWERS.put("取消", "预约可以在开始前30分钟取消，频繁取消会影响信用分。");
        FAQ_ANSWERS.put("信用分", "信用分用于评估用户行为，按时签到可获得加分，违规将扣分。");
        FAQ_ANSWERS.put("评价", "您可以对使用过的自习室进行评价，帮助其他用户了解情况。");

        ADMIN_FAQ_ANSWERS.put("用户管理", "用户管理功能可以查看和管理所有注册用户的信息和状态。");
        ADMIN_FAQ_ANSWERS.put("预约管理", "预约管理功能可以查看所有预约记录，支持筛选和统计。");
        ADMIN_FAQ_ANSWERS.put("自习室管理", "自习室管理功能可以添加、编辑和删除自习室及座位信息。");
        ADMIN_FAQ_ANSWERS.put("数据统计", "数据统计功能提供预约趋势、使用分析等可视化数据。");
    }

    @Override
    public Map<String, Object> chat(String message) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("\n=== User AI Chat Debug ===");
        System.out.println("Message: " + message);

        if (message == null || message.trim().isEmpty()) {
            response.put("reply", "请问有什么可以帮助您的？");
            response.put("type", "text");
            return response;
        }

        String lowerMessage = message.toLowerCase().trim();

        String faqReply = matchFAQ(lowerMessage);
        if (faqReply != null) {
            System.out.println("FAQ matched");
            response.put("reply", faqReply);
            response.put("type", "text");
            return response;
        }

        String apiKey = aiConfig.getApiKey();
        if (apiKey != null && !apiKey.isEmpty()) {
            try {
                String aiReply = callAI(message, SYSTEM_PROMPT);
                response.put("reply", aiReply);
                response.put("type", "text");
                response.put("source", "external_ai");
                return response;
            } catch (Exception e) {
                System.err.println("AI call failed: " + e.getMessage());
            }
        }

        String defaultReply = generateDefaultReply(lowerMessage);
        response.put("reply", defaultReply);
        response.put("type", "text");
        response.put("source", "default");

        return response;
    }

    @Override
    public Map<String, Object> adminChat(String message) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("\n=== Admin AI Chat Debug ===");
        System.out.println("Message: " + message);

        if (message == null || message.trim().isEmpty()) {
            response.put("reply", "请问有什么可以帮助您的？");
            response.put("type", "text");
            return response;
        }

        String lowerMessage = message.toLowerCase().trim();

        String faqReply = matchAdminFAQ(lowerMessage);
        if (faqReply != null) {
            System.out.println("Admin FAQ matched");
            response.put("reply", faqReply);
            response.put("type", "text");
            return response;
        }

        String apiKey = aiConfig.getApiKey();
        if (apiKey != null && !apiKey.isEmpty()) {
            try {
                String aiReply = callAdminAI(message);
                response.put("reply", aiReply);
                response.put("type", "text");
                response.put("source", "external_ai");
                return response;
            } catch (Exception e) {
                System.err.println("Admin AI call failed: " + e.getMessage());
            }
        }

        String defaultReply = generateAdminDefaultReply(lowerMessage);
        response.put("reply", defaultReply);
        response.put("type", "text");
        response.put("source", "default");

        return response;
    }

    private String matchFAQ(String message) {
        for (Map.Entry<String, String> entry : FAQ_ANSWERS.entrySet()) {
            if (message.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String matchAdminFAQ(String message) {
        for (Map.Entry<String, String> entry : ADMIN_FAQ_ANSWERS.entrySet()) {
            if (message.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String callAI(String message, String systemPrompt) throws Exception {
        String url = aiConfig.getBaseUrl() + "/services/aigc/text-generation/generation";

        System.out.println("\n=== AI API Call Debug ===");
        System.out.println("URL: " + url);
        System.out.println("Model: " + aiConfig.getModel());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiConfig.getApiKey());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModel());

        Map<String, Object> input = new HashMap<>();
        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message);
        messages.add(userMessage);

        input.put("messages", messages);
        requestBody.put("input", input);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("temperature", 0.5);
        parameters.put("max_tokens", 1000);
        requestBody.put("parameters", parameters);

        System.out.println("Request Body: " + requestBody.toString());

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            request,
            Map.class
        );

        System.out.println("Response Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody());

        Map<String, Object> responseBody = response.getBody();

        if (responseBody != null) {
            if (responseBody.containsKey("output")) {
                Map<String, Object> output = (Map<String, Object>) responseBody.get("output");
                if (output != null && output.containsKey("text")) {
                    String result = (String) output.get("text");
                    System.out.println("Success! Got response from AI: " + result.substring(0, Math.min(result.length(), 50)) + "...");
                    return result;
                }
            }
            if (responseBody.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, Object> messageObj = (Map<String, Object>) firstChoice.get("message");
                    if (messageObj != null && messageObj.containsKey("content")) {
                        String result = (String) messageObj.get("content");
                        System.out.println("Success! Got response from AI (OpenAI format): " + result.substring(0, Math.min(result.length(), 50)) + "...");
                        return result;
                    }
                }
            }
            if (responseBody.containsKey("text")) {
                String result = (String) responseBody.get("text");
                System.out.println("Success! Got response from AI (text format): " + result.substring(0, Math.min(result.length(), 50)) + "...");
                return result;
            }
        }

        throw new Exception("Invalid response from AI API: " + (responseBody != null ? responseBody.toString() : "null"));
    }

    private String callAdminAI(String message) throws Exception {
        return callAI(message, ADMIN_SYSTEM_PROMPT);
    }

    private String generateDefaultReply(String message) {
        if (message.contains("预约") || message.contains("座位")) {
            return "您可以在首页选择自习室和座位进行预约。系统支持提前预约，请合理安排时间。";
        }
        if (message.contains("签到") || message.contains("签退")) {
            return "请在预约开始时间前15分钟内签到，离开时请签退。超时未签到将影响信用分。";
        }
        if (message.contains("评价")) {
            return "您可以在预约完成后对自习室进行评价，您的反馈对其他用户很有帮助。";
        }
        if (message.contains("信用分") || message.contains("积分")) {
            return "信用分系统用于维护良好的预约秩序，按时签到可获得加分，违规将扣除信用分。";
        }

        return "我是您的学习助手AI，很高兴为您服务！如果您有任何关于自习室预约系统的问题，都可以问我。";
    }

    private String generateAdminDefaultReply(String message) {
        if (message.contains("用户") || message.contains("注册")) {
            return "系统用户统计功能正在开发中，您可以在用户管理页面查看详细数据。";
        }
        if (message.contains("预约") || message.contains("统计")) {
            return "预约统计功能正在开发中，您可以在统计页面查看详细数据。";
        }
        if (message.contains("自习室") || message.contains("座位")) {
            return "自习室管理功能正在开发中，您可以在自习室管理页面查看详细数据。";
        }
        if (message.contains("信用") || message.contains("积分")) {
            return "信用分统计功能正在开发中，您可以在统计页面查看详细数据。";
        }

        return "我是管理员AI助手，我可以帮助您解答各种问题。如果您有关于自习室管理系统的问题，或者其他任何问题，都可以问我！";
    }

    @Override
    public List<Map<String, Object>> getFeatures() {
        List<Map<String, Object>> features = new ArrayList<>();

        Map<String, Object> feature1 = new HashMap<>();
        feature1.put("title", "学习建议");
        feature1.put("description", "根据您的学习习惯提供个性化建议");
        feature1.put("icon", "lightbulb");
        features.add(feature1);

        Map<String, Object> feature2 = new HashMap<>();
        feature2.put("title", "预约助手");
        feature2.put("description", "帮助您选择最佳的学习时间和座位");
        feature2.put("icon", "calendar");
        features.add(feature2);

        Map<String, Object> feature3 = new HashMap<>();
        feature3.put("title", "问题解答");
        feature3.put("description", "解答关于系统使用的各种问题");
        feature3.put("icon", "help-circle");
        features.add(feature3);

        Map<String, Object> feature4 = new HashMap<>();
        feature4.put("title", "学习统计");
        feature4.put("description", "分析您的学习数据和进步");
        feature4.put("icon", "bar-chart");
        features.add(feature4);

        return features;
    }

    @Override
    public List<Map<String, Object>> getAdminFeatures() {
        List<Map<String, Object>> features = new ArrayList<>();

        Map<String, Object> feature1 = new HashMap<>();
        feature1.put("title", "数据统计");
        feature1.put("description", "分析用户预约数据和使用情况");
        feature1.put("icon", "pie-chart");
        features.add(feature1);

        Map<String, Object> feature2 = new HashMap<>();
        feature2.put("title", "用户分析");
        feature2.put("description", "分析用户行为和学习习惯");
        feature2.put("icon", "users");
        features.add(feature2);

        Map<String, Object> feature3 = new HashMap<>();
        feature3.put("title", "运营报告");
        feature3.put("description", "生成运营数据分析报告");
        feature3.put("icon", "file-text");
        features.add(feature3);

        Map<String, Object> feature4 = new HashMap<>();
        feature4.put("title", "趋势预测");
        feature4.put("description", "预测未来使用趋势和需求");
        feature4.put("icon", "trending-up");
        features.add(feature4);

        return features;
    }

    @Override
    public Map<String, Object> getStudyTips() {
        Map<String, Object> tips = new HashMap<>();
        
        List<String> tipList = Arrays.asList(
            "建议每天固定时间学习，形成规律",
            "学习前制定计划，提高效率",
            "适当休息，保持良好状态",
            "选择安静的座位有助于集中注意力",
            "定期复习，巩固所学知识"
        );
        
        Random random = new Random();
        String randomTip = tipList.get(random.nextInt(tipList.size()));
        
        tips.put("tip", randomTip);
        tips.put("type", "daily_tip");
        
        return tips;
    }

    @Override
    public List<Map<String, Object>> getQuickStats() {
        List<Map<String, Object>> stats = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 1. 注册用户 — count all non-deleted users
        Long userCount = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));

        Map<String, Object> stat1 = new HashMap<>();
        stat1.put("label", "注册用户");
        stat1.put("value", String.valueOf(userCount));
        stat1.put("icon", "users");
        stats.add(stat1);

        // 2. 今日预约 — count reservations created today
        Long todayReservations = reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getDeleted, 0)
                .ge(Reservation::getReservationTime, today.atStartOfDay())
                .lt(Reservation::getReservationTime, today.plusDays(1).atStartOfDay()));

        Map<String, Object> stat2 = new HashMap<>();
        stat2.put("label", "今日预约");
        stat2.put("value", String.valueOf(todayReservations));
        stat2.put("icon", "calendar");
        stats.add(stat2);

        // 3. 活跃用户 — distinct users who checked in today
        QueryWrapper<Reservation> activeUsersQuery = new QueryWrapper<>();
        activeUsersQuery.select("DISTINCT user_id")
            .eq("deleted", 0)
            .ge("check_in_time", today.atStartOfDay())
            .lt("check_in_time", today.plusDays(1).atStartOfDay());
        long activeUsers = reservationMapper.selectMaps(activeUsersQuery).size();

        Map<String, Object> stat3 = new HashMap<>();
        stat3.put("label", "活跃用户");
        stat3.put("value", String.valueOf(activeUsers));
        stat3.put("icon", "activity");
        stats.add(stat3);

        // 4. 平均时长 — average study duration for today (in hours)
        List<StudyDuration> todayDurations = studyDurationMapper.selectList(
            new LambdaQueryWrapper<StudyDuration>()
                .ge(StudyDuration::getDate, today.atStartOfDay())
                .lt(StudyDuration::getDate, today.plusDays(1).atStartOfDay()));

        double avgMinutes = todayDurations.stream()
            .mapToInt(s -> s.getDuration() != null ? s.getDuration() : 0)
            .average()
            .orElse(0);
        String avgDurationStr = String.format("%.1fh", avgMinutes / 60);

        Map<String, Object> stat4 = new HashMap<>();
        stat4.put("label", "平均时长");
        stat4.put("value", avgDurationStr);
        stat4.put("icon", "clock");
        stats.add(stat4);

        return stats;
    }
}
