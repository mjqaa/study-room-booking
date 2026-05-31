package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.service.StudyDurationService;
import com.xiaou.studyroom.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-duration")
@CrossOrigin
public class StudyDurationController {

    @Autowired
    private StudyDurationService studyDurationService;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromToken(String token) {
        String actualToken = token.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(actualToken);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStudyStatistics(@RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        Map<String, Object> statistics = studyDurationService.getStudyStatistics(userId);
        return Result.success(statistics);
    }

    @GetMapping("/daily")
    public Result<List<Map<String, Object>>> getDailyStudyDuration(@RequestHeader("Authorization") String token, 
                                                                   @RequestParam(defaultValue = "7") int days) {
        Long userId = getUserIdFromToken(token);
        List<Map<String, Object>> dailyDuration = studyDurationService.getDailyStudyDuration(userId, days);
        return Result.success(dailyDuration);
    }

    @GetMapping("/records")
    public Result<Page<Map<String, Object>>> getUserStudyRecords(@RequestHeader("Authorization") String token, 
                                                                 @RequestParam(defaultValue = "1") int current, 
                                                                 @RequestParam(defaultValue = "10") int size) {
        Long userId = getUserIdFromToken(token);
        Page<Map<String, Object>> records = studyDurationService.getUserStudyRecords(userId, current, size);
        return Result.success(records);
    }

    @GetMapping("/admin/records")
    public Result<Page<Map<String, Object>>> getAllStudyRecords(@RequestParam(defaultValue = "1") int current, 
                                                                @RequestParam(defaultValue = "10") int size, 
                                                                @RequestParam(required = false) Long userId, 
                                                                @RequestParam(required = false) LocalDate startDate, 
                                                                @RequestParam(required = false) LocalDate endDate) {
        Page<Map<String, Object>> records = studyDurationService.getAllStudyRecords(current, size, userId, startDate, endDate);
        return Result.success(records);
    }

    @GetMapping("/admin/statistics")
    public Result<Map<String, Object>> getOverallStatistics() {
        Map<String, Object> statistics = studyDurationService.getOverallStatistics();
        return Result.success(statistics);
    }
}
