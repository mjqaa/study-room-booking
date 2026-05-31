package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.entity.Feedback;
import com.xiaou.studyroom.service.FeedbackService;
import com.xiaou.studyroom.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 根据自习室ID获取反馈列表
     */
    @GetMapping("/room/{roomId}")
    public Result<List<Feedback>> getFeedbacksByRoomId(@PathVariable Long roomId) {
        List<Feedback> feedbacks = feedbackService.getFeedbacksByRoomId(roomId);
        return Result.success(feedbacks);
    }

    /**
     * 分页获取反馈列表
     */
    @GetMapping("/page")
    public Result<Page<Feedback>> getFeedbackPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        Page<Feedback> page = feedbackService.getFeedbackPage(current, size, roomId, status, type);
        return Result.success(page);
    }

    /**
     * 创建反馈
     */
    @PostMapping("/create")
    public Result<String> createFeedback(@RequestBody Feedback feedback, HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        feedback.setUserId(userId);

        if (feedbackService.createFeedback(feedback)) {
            return Result.success("反馈成功");
        } else {
            return Result.error("反馈失败");
        }
    }

    /**
     * 处理反馈
     */
    @PutMapping("/handle/{id}")
    public Result<String> handleFeedback(@PathVariable Long id, @RequestBody Feedback feedback, HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long handlerId = jwtUtil.getUserIdFromToken(token);

        if (feedbackService.handleFeedback(id, handlerId, feedback.getStatus(), feedback.getHandleResult())) {
            return Result.success("处理成功");
        } else {
            return Result.error("处理失败");
        }
    }

    /**
     * 根据用户ID获取反馈列表
     */
    @GetMapping("/user")
    public Result<List<Feedback>> getFeedbacksByUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        List<Feedback> feedbacks = feedbackService.getFeedbacksByUserId(userId);
        return Result.success(feedbacks);
    }
}