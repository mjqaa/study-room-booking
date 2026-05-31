package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaou.studyroom.entity.Feedback;
import com.xiaou.studyroom.mapper.FeedbackMapper;
import com.xiaou.studyroom.service.FeedbackService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    @Override
    public List<Feedback> getFeedbacksByRoomId(Long roomId) {
        QueryWrapper<Feedback> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId)
                .orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public Page<Feedback> getFeedbackPage(int current, int size, Long roomId, String status, String type) {
        Page<Feedback> page = new Page<>(current, size);
        QueryWrapper<Feedback> queryWrapper = new QueryWrapper<>();
        if (roomId != null) {
            queryWrapper.eq("room_id", roomId);
        }
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }
        queryWrapper.orderByDesc("create_time");
        return page(page, queryWrapper);
    }

    @Override
    public boolean createFeedback(Feedback feedback) {
        feedback.setStatus("待处理"); // 默认待处理
        return save(feedback);
    }

    @Override
    public boolean handleFeedback(Long id, Long handlerId, String status, String handleResult) {
        Feedback feedback = getById(id);
        if (feedback == null) {
            return false;
        }
        feedback.setHandlerId(handlerId);
        feedback.setStatus(status);
        feedback.setHandleTime(LocalDateTime.now());
        feedback.setHandleResult(handleResult);
        return updateById(feedback);
    }

    @Override
    public List<Feedback> getFeedbacksByUserId(Long userId) {
        QueryWrapper<Feedback> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .orderByDesc("create_time");
        return list(queryWrapper);
    }
}