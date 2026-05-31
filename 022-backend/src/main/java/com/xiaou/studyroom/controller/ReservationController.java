package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.entity.Reservation;
import com.xiaou.studyroom.entity.Seat;
import com.xiaou.studyroom.entity.StudyDuration;
import com.xiaou.studyroom.service.ReservationService;
import com.xiaou.studyroom.service.StudyDurationService;
import com.xiaou.studyroom.utils.JwtUtil;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservation")
@CrossOrigin
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private com.xiaou.studyroom.service.SeatService seatService;

    @Autowired
    private com.xiaou.studyroom.service.StudyRoomService studyRoomService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StudyDurationService studyDurationService;

    @PostMapping
    public Result<String> createReservation(@RequestHeader("Authorization") String token,
                                          @RequestBody Map<String, Object> requestMap) {
        try {
            Long userId = getUserIdFromToken(token);
            Long seatId = Long.valueOf(requestMap.get("seatId").toString());
            String startTimeStr = requestMap.get("startTime").toString();
            String endTimeStr = requestMap.get("endTime").toString();

            // 处理本地时间格式
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            java.time.LocalDateTime startTime = java.time.LocalDateTime.parse(startTimeStr, formatter);
            java.time.LocalDateTime endTime = java.time.LocalDateTime.parse(endTimeStr, formatter);

            if (reservationService.createReservation(userId, seatId, startTime, endTime)) {
                return Result.success("预约成功");
            }
            return Result.error("预约失败，请检查预约时间或座位状态");
        } catch (Exception e) {
            return Result.error("预约失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<String> cancelReservation(@RequestHeader("Authorization") String token,
                                           @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        if (reservationService.cancelReservation(id, userId)) {
            return Result.success("预约取消成功");
        }
        return Result.error("取消失败，只能取消预约开始前1小时的预约");
    }

    @PostMapping("/checkin")
    public Result<String> checkIn(@RequestHeader("Authorization") String token,
                                 @RequestBody Map<String, Object> requestMap) {
        try {
            Long userId = getUserIdFromToken(token);
            Object qrcodeContentObj = requestMap.get("qrcodeContent");
            String qrcodeContent = null;
            Long reservationId = null;

            // 尝试解析为Long类型的reservationId
            if (qrcodeContentObj instanceof Number) {
                reservationId = ((Number) qrcodeContentObj).longValue();
            } else if (qrcodeContentObj instanceof String) {
                qrcodeContent = (String) qrcodeContentObj;
                try {
                    reservationId = Long.parseLong(qrcodeContent);
                } catch (NumberFormatException e) {
                    // 不是数字，作为qrcodeContent处理
                }
            }

            if (reservationService.checkIn(qrcodeContent, reservationId, userId)) {
                return Result.success("签到成功");
            }
            return Result.error("签到失败，请检查签到时间");
        } catch (Exception e) {
            return Result.error("签到失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/end")
    public Result<String> endReservation(@RequestHeader("Authorization") String token,
                                        @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        if (reservationService.endReservation(id, userId)) {
            // 保存学习时长记录
            Reservation reservation = reservationService.getById(id);
            if (reservation != null && reservation.getCheckInTime() != null && reservation.getActualEndTime() != null) {
                StudyDuration studyDuration = new StudyDuration();
                studyDuration.setUserId(userId);
                studyDuration.setReservationId(id);
                studyDuration.setStartTime(reservation.getCheckInTime());
                studyDuration.setEndTime(reservation.getActualEndTime());
                studyDuration.setDate(reservation.getCheckInTime());
                studyDurationService.saveStudyDuration(studyDuration);
            }
            return Result.success("使用结束");
        }
        return Result.error("结束失败");
    }

    @GetMapping("/my")
    public Result<Page<java.util.Map<String, Object>>> getMyReservations(@RequestHeader("Authorization") String token,
                                                      @RequestParam(defaultValue = "1") int current,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(required = false) String status) {
        Long userId = getUserIdFromToken(token);
        Integer statusInt = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusInt = Integer.parseInt(status);
            } catch (NumberFormatException e) {
                // 如果是逗号分隔的多个状态，我们暂时只处理单个状态
                // 或者忽略status参数，返回所有状态
            }
        }
        Page<java.util.Map<String, Object>> page = reservationService.getUserReservations(userId, current, size, statusInt);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<java.util.Map<String, Object>> getReservationById(@RequestHeader("Authorization") String token,
                                                 @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        Reservation reservation = reservationService.getById(id);
        if (reservation != null && reservation.getUserId().equals(userId)) {
            // 转换为包含roomName和seatNumber的Map
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", reservation.getId());
            map.put("userId", reservation.getUserId());
            map.put("seatId", reservation.getSeatId());
            map.put("reservationTime", reservation.getReservationTime());
            map.put("startTime", reservation.getStartTime());
            map.put("endTime", reservation.getEndTime());
            map.put("checkInTime", reservation.getCheckInTime());
            map.put("actualEndTime", reservation.getActualEndTime());
            map.put("status", reservation.getStatus());
            map.put("qrcodeContent", reservation.getQrcodeContent());
            
            // 添加roomName和seatNumber
            Seat seat = seatService.getById(reservation.getSeatId());
            if (seat != null) {
                map.put("seatNumber", seat.getSeatNumber());
                // 根据seat的roomId获取roomName
                com.xiaou.studyroom.entity.StudyRoom studyRoom = studyRoomService.getById(seat.getRoomId());
                if (studyRoom != null) {
                    map.put("roomName", studyRoom.getRoomName());
                }
            }
            
            return Result.success(map);
        }
        return Result.error("预约记录不存在或无权访问");
    }

    @GetMapping("/{id}/qrcode")
    public Result<Map<String, Object>> getReservationQRCode(@RequestHeader("Authorization") String token,
                                                           @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        Reservation reservation = reservationService.getById(id);

        if (reservation == null || !reservation.getUserId().equals(userId)) {
            return Result.error("预约记录不存在或无权访问");
        }

        if (reservation.getStatus() != 1) {
            return Result.error("只能为已预约状态的记录生成二维码");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("qrcodeContent", reservation.getQrcodeContent());
        result.put("reservation", reservation);

        return Result.success(result);
    }

    @GetMapping("/seat/{seatId}/current")
    public Result<Object> getCurrentReservation(@PathVariable Long seatId) {
        List<Reservation> currentReservations = reservationService.getCurrentReservations(seatId);
        return Result.success(currentReservations);
    }

    @GetMapping("/admin/list")
    public Result<Page<java.util.Map<String, Object>>> getAllReservations(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Integer status) {
        // 验证用户身份
        getUserIdFromToken(token);
        
        Page<java.util.Map<String, Object>> page = reservationService.getAllReservations(current, size, username, roomId, status);
        return Result.success(page);
    }

    private Long getUserIdFromToken(String token) {
        try {
            String actualToken = token.replace("Bearer ", "");
            return jwtUtil.getUserIdFromToken(actualToken);
        } catch (Exception e) {
            throw new RuntimeException("Token解析失败", e);
        }
    }
}