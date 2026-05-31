package com.xiaou.studyroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaou.studyroom.entity.Feedback;

import java.util.List;

public interface FeedbackService extends IService<Feedback> {

    /**
     * 根据自习室ID获取反馈列表
     */
    List<Feedback> getFeedbacksByRoomId(Long roomId);

    /**
     * 分页获取反馈列表
     */
    Page<Feedback> getFeedbackPage(int current, int size, Long roomId, String status, String type);

    /**
     * 创建反馈
     */
    boolean createFeedback(Feedback feedback);

    /**
     * 处理反馈
     */
    boolean handleFeedback(Long id, Long handlerId, String status, String handleResult);

    /**
     * 根据用户ID获取反馈列表
     */
    List<Feedback> getFeedbacksByUserId(Long userId);
}