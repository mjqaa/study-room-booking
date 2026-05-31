package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaou.studyroom.entity.Evaluation;
import com.xiaou.studyroom.mapper.EvaluationMapper;
import com.xiaou.studyroom.service.EvaluationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Override
    public List<Evaluation> getEvaluationsByRoomId(Long roomId) {
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId)
                .eq("status", 1)
                .orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public Double getAverageScoreByRoomId(Long roomId) {
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId)
                .eq("status", 1);
        List<Evaluation> evaluations = list(queryWrapper);
        if (evaluations.isEmpty()) {
            return 0.0;
        }
        int sum = evaluations.stream().mapToInt(Evaluation::getScore).sum();
        return (double) sum / evaluations.size();
    }

    @Override
    public Page<Evaluation> getEvaluationPage(int current, int size, Long roomId, Integer score) {
        Page<Evaluation> page = new Page<>(current, size);
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        if (roomId != null) {
            queryWrapper.eq("room_id", roomId);
        }
        if (score != null) {
            queryWrapper.eq("score", score);
        }
        queryWrapper.eq("status", 1)
                .orderByDesc("create_time");
        return page(page, queryWrapper);
    }

    @Override
    public boolean createEvaluation(Evaluation evaluation) {
        evaluation.setStatus(1); // 默认已审核
        return save(evaluation);
    }

    @Override
    public boolean hasEvaluated(Long userId, Long roomId) {
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("room_id", roomId)
                .eq("status", 1);
        return count(queryWrapper) > 0;
    }

    @Override
    public Page<Evaluation> getUserEvaluations(int current, int size, Long userId) {
        Page<Evaluation> page = new Page<>(current, size);
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("status", 1)
                .orderByDesc("create_time");
        return page(page, queryWrapper);
    }

    @Override
    public boolean deleteEvaluation(Long id, Long userId) {
        Evaluation evaluation = getById(id);
        if (evaluation == null || !evaluation.getUserId().equals(userId)) {
            return false;
        }
        return removeById(id);
    }
}