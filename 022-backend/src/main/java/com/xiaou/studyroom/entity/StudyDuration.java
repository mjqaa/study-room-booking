package com.xiaou.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_duration")
public class StudyDuration {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long reservationId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration; // 学习时长（分钟）
    private LocalDateTime date; // 学习日期
    private LocalDateTime createTime;

    // 计算学习时长，设置上限为24小时
    public void calculateDuration() {
        if (startTime != null && endTime != null) {
            // 处理跨天情况，如果结束时间早于开始时间，加上24小时
            LocalDateTime adjustedEndTime = endTime;
            if (endTime.isBefore(startTime)) {
                adjustedEndTime = endTime.plusDays(1);
            }
            
            // 计算时长（分钟）
            long durationMinutes = java.time.Duration.between(startTime, adjustedEndTime).toMinutes();
            
            // 设置单次自习时间上限为24小时（1440分钟）
            if (durationMinutes > 1440) {
                durationMinutes = 1440;
                // 自动调整结束时间为开始时间+24小时
                this.endTime = startTime.plusHours(24);
            }
            
            this.duration = (int) durationMinutes;
        }
    }
}
