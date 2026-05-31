package com.xiaou.studyroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaou.studyroom.entity.Evaluation;

import java.util.List;

public interface EvaluationService extends IService<Evaluation> {

    /**
     * 根据自习室ID获取评价列表
     */
    List<Evaluation> getEvaluationsByRoomId(Long roomId);

    /**
     * 获取自习室的平均评分
     */
    Double getAverageScoreByRoomId(Long roomId);

    /**
     * 分页获取评价列表
     */
    Page<Evaluation> getEvaluationPage(int current, int size, Long roomId, Integer score);

    /**
     * 创建评价
     */
    boolean createEvaluation(Evaluation evaluation);

    /**
     * 根据用户ID和自习室ID检查是否已经评价过
     */
    boolean hasEvaluated(Long userId, Long roomId);

    /**
     * 获取用户的评价列表
     */
    Page<Evaluation> getUserEvaluations(int current, int size, Long userId);

    /**
     * 删除评价
     */
    boolean deleteEvaluation(Long id, Long userId);
}