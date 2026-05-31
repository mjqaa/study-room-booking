package com.xiaou.studyroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaou.studyroom.entity.StudyDuration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyDurationService extends IService<StudyDuration> {

    boolean saveStudyDuration(StudyDuration studyDuration);

    Map<String, Object> getStudyStatistics(Long userId);

    List<Map<String, Object>> getDailyStudyDuration(Long userId, int days);

    Page<Map<String, Object>> getUserStudyRecords(Long userId, int current, int size);

    Page<Map<String, Object>> getAllStudyRecords(int current, int size, Long userId, LocalDate startDate, LocalDate endDate);

    Map<String, Object> getOverallStatistics();
}
