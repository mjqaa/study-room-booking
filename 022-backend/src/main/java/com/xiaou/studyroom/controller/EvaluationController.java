package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.entity.Evaluation;
import com.xiaou.studyroom.service.EvaluationService;
import com.xiaou.studyroom.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/evaluation")
@CrossOrigin
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 根据自习室ID获取评价列表
     */
    @GetMapping("/room/{roomId}")
    public Result<List<Evaluation>> getEvaluationsByRoomId(@PathVariable Long roomId) {
        List<Evaluation> evaluations = evaluationService.getEvaluationsByRoomId(roomId);
        return Result.success(evaluations);
    }

    /**
     * 获取自习室的平均评分
     */
    @GetMapping("/room/{roomId}/average-score")
    public Result<Double> getAverageScoreByRoomId(@PathVariable Long roomId) {
        Double averageScore = evaluationService.getAverageScoreByRoomId(roomId);
        return Result.success(averageScore);
    }

    /**
     * 分页获取评价列表
     */
    @GetMapping("/page")
    public Result<Page<Evaluation>> getEvaluationPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Integer score) {
        Page<Evaluation> page = evaluationService.getEvaluationPage(current, size, roomId, score);
        return Result.success(page);
    }

    /**
     * 创建评价
     */
    @PostMapping("/create")
    public Result<String> createEvaluation(@RequestBody Evaluation evaluation, HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        evaluation.setUserId(userId);

        // 检查是否已经评价过
        if (evaluationService.hasEvaluated(userId, evaluation.getRoomId())) {
            return Result.error("您已经评价过该自习室了");
        }

        if (evaluationService.createEvaluation(evaluation)) {
            return Result.success("评价成功");
        } else {
            return Result.error("评价失败");
        }
    }

    /**
     * 检查是否已经评价过
     */
    @GetMapping("/check")
    public Result<Boolean> checkEvaluation(@RequestParam Long roomId, HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        boolean hasEvaluated = evaluationService.hasEvaluated(userId, roomId);
        return Result.success(hasEvaluated);
    }

    /**
     * 获取当前用户的评价列表
     */
    @GetMapping("/my")
    public Result<Page<Evaluation>> getMyEvaluations(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        Page<Evaluation> page = evaluationService.getUserEvaluations(current, size, userId);
        return Result.success(page);
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteEvaluation(@PathVariable Long id, HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        boolean success = evaluationService.deleteEvaluation(id, userId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}