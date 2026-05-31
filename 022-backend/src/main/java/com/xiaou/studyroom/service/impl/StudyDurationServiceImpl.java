package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaou.studyroom.entity.StudyDuration;
import com.xiaou.studyroom.mapper.StudyDurationMapper;
import com.xiaou.studyroom.service.StudyDurationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudyDurationServiceImpl extends ServiceImpl<StudyDurationMapper, StudyDuration> implements StudyDurationService {

    @Override
    public boolean saveStudyDuration(StudyDuration studyDuration) {
        studyDuration.calculateDuration();
        studyDuration.setCreateTime(LocalDateTime.now());
        return save(studyDuration);
    }

    @Override
    public Map<String, Object> getStudyStatistics(Long userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 总学习时长
        QueryWrapper<StudyDuration> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("user_id", userId);
        List<StudyDuration> totalList = list(totalWrapper);
        int totalDuration = totalList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("totalDuration", totalDuration);

        // 今日学习时长
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        QueryWrapper<StudyDuration> todayWrapper = new QueryWrapper<>();
        todayWrapper.eq("user_id", userId)
                   .ge("start_time", startOfDay)
                   .lt("start_time", endOfDay);
        List<StudyDuration> todayList = list(todayWrapper);
        int todayDuration = todayList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("todayDuration", todayDuration);

        // 本周学习时长
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDateTime startOfWeekTime = startOfWeek.atStartOfDay();

        QueryWrapper<StudyDuration> weekWrapper = new QueryWrapper<>();
        weekWrapper.eq("user_id", userId)
                  .ge("start_time", startOfWeekTime);
        List<StudyDuration> weekList = list(weekWrapper);
        int weekDuration = weekList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("weekDuration", weekDuration);

        // 本月学习时长
        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDateTime startOfMonthTime = startOfMonth.atStartOfDay();

        QueryWrapper<StudyDuration> monthWrapper = new QueryWrapper<>();
        monthWrapper.eq("user_id", userId)
                   .ge("start_time", startOfMonthTime);
        List<StudyDuration> monthList = list(monthWrapper);
        int monthDuration = monthList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("monthDuration", monthDuration);

        // 学习次数
        int studyCount = totalList.size();
        statistics.put("studyCount", studyCount);

        return statistics;
    }

    @Override
    public List<Map<String, Object>> getDailyStudyDuration(Long userId, int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            QueryWrapper<StudyDuration> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                   .ge("start_time", startOfDay)
                   .lt("start_time", endOfDay);
            List<StudyDuration> list = list(wrapper);
            int duration = list.stream().mapToInt(StudyDuration::getDuration).sum();

            Map<String, Object> map = new HashMap<>();
            map.put("date", date.format(DateTimeFormatter.ofPattern("MM-dd")));
            map.put("duration", duration);
            result.add(map);
        }

        return result;
    }

    @Override
    public Page<Map<String, Object>> getUserStudyRecords(Long userId, int current, int size) {
        Page<StudyDuration> page = new Page<>(current, size);
        QueryWrapper<StudyDuration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("start_time");

        Page<StudyDuration> studyDurationPage = page(page, queryWrapper);

        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(studyDurationPage.getTotal());
        resultPage.setRecords(studyDurationPage.getRecords().stream().map(studyDuration -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", studyDuration.getId());
            map.put("reservationId", studyDuration.getReservationId());
            map.put("startTime", studyDuration.getStartTime());
            map.put("endTime", studyDuration.getEndTime());
            map.put("duration", studyDuration.getDuration());
            map.put("date", studyDuration.getDate());
            return map;
        }).collect(java.util.stream.Collectors.toList()));

        return resultPage;
    }

    @Override
    public Page<Map<String, Object>> getAllStudyRecords(int current, int size, Long userId, LocalDate startDate, LocalDate endDate) {
        Page<StudyDuration> page = new Page<>(current, size);
        QueryWrapper<StudyDuration> queryWrapper = new QueryWrapper<>();

        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }

        if (startDate != null) {
            queryWrapper.ge("start_time", startDate.atStartOfDay());
        }

        if (endDate != null) {
            queryWrapper.lt("start_time", endDate.plusDays(1).atStartOfDay());
        }

        queryWrapper.orderByDesc("start_time");

        Page<StudyDuration> studyDurationPage = page(page, queryWrapper);

        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(studyDurationPage.getTotal());
        resultPage.setRecords(studyDurationPage.getRecords().stream().map(studyDuration -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", studyDuration.getId());
            map.put("userId", studyDuration.getUserId());
            map.put("reservationId", studyDuration.getReservationId());
            map.put("startTime", studyDuration.getStartTime());
            map.put("endTime", studyDuration.getEndTime());
            map.put("duration", studyDuration.getDuration());
            map.put("date", studyDuration.getDate());
            return map;
        }).collect(java.util.stream.Collectors.toList()));

        return resultPage;
    }

    @Override
    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 总学习时长
        QueryWrapper<StudyDuration> totalWrapper = new QueryWrapper<>();
        List<StudyDuration> totalList = list(totalWrapper);
        int totalDuration = totalList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("totalDuration", totalDuration);

        // 总学习次数
        int totalCount = totalList.size();
        statistics.put("totalCount", totalCount);

        // 今日学习时长
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        QueryWrapper<StudyDuration> todayWrapper = new QueryWrapper<>();
        todayWrapper.ge("start_time", startOfDay)
                   .lt("start_time", endOfDay);
        List<StudyDuration> todayList = list(todayWrapper);
        int todayDuration = todayList.stream().mapToInt(StudyDuration::getDuration).sum();
        statistics.put("todayDuration", todayDuration);

        // 今日学习次数
        int todayCount = todayList.size();
        statistics.put("todayCount", todayCount);

        // 活跃用户数
        long activeUsers = totalList.stream().map(StudyDuration::getUserId).distinct().count();
        statistics.put("activeUsers", activeUsers);

        return statistics;
    }
}
