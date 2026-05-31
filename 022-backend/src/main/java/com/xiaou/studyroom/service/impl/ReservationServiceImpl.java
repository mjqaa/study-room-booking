package com.xiaou.studyroom.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaou.studyroom.entity.Reservation;
import com.xiaou.studyroom.entity.Seat;
import com.xiaou.studyroom.entity.User;
import com.xiaou.studyroom.mapper.ReservationMapper;
import com.xiaou.studyroom.service.ReservationService;
import com.xiaou.studyroom.service.SeatService;
import com.xiaou.studyroom.service.UserService;
import com.xiaou.studyroom.utils.QRCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private UserService userService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private com.xiaou.studyroom.service.StudyRoomService studyRoomService;

    @Autowired
    private QRCodeUtil qrCodeUtil;

    @Override
    @Transactional
    public boolean createReservation(Long userId, Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        // 检查用户是否存在且可用
        User user = userService.getById(userId);
        if (user == null || user.getStatus() != 1) {
            return false;
        }

        // 检查用户是否可以预约
        if (!checkUserCanReserve(userId, startTime, endTime)) {
            return false;
        }

        // 检查座位是否存在且可用
        Seat seat = seatService.getById(seatId);
        if (seat == null || seat.getSeatStatus() != 1) {
            return false;
        }

        // 检查座位在预约时间段是否可用
        if (!checkSeatAvailable(seatId, startTime, endTime)) {
            return false;
        }

        // 检查预约时间是否合理
        LocalDateTime now = LocalDateTime.now();
        if (startTime.isBefore(now.plusHours(1))) {
            return false; // 提前最少1小时预约
        }
        if (startTime.isAfter(now.plusDays(2))) {
            return false; // 提前最多2天预约
        }
        // 检查预约时长（最长8小时）
        long durationMinutes = Duration.between(startTime, endTime).toMinutes();
        if (durationMinutes > 8 * 60) {
            return false; // 单次预约最长8小时
        }

        // 创建预约记录
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSeatId(seatId);
        reservation.setReservationTime(now);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(1); // 已预约状态

        // 生成二维码内容
        String qrcodeContent = generateQRCode(null, userId, seat.getSeatNumber());
        reservation.setQrcodeContent(qrcodeContent);

        // 保存预约记录
        boolean result = save(reservation);

        if (result) {
            // 更新二维码内容，包含预约ID
            qrcodeContent = generateQRCode(reservation.getId(), userId, seat.getSeatNumber());
            reservation.setQrcodeContent(qrcodeContent);
            updateById(reservation);

            // 更新座位状态
            seatService.updateSeatStatus(seatId, 2); // 设置为占用状态
        }

        return result;
    }

    @Override
    @Transactional
    public boolean cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = getById(reservationId);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            return false;
        }

        if (reservation.getStatus() != 1) {
            return false; // 只能取消已预约状态的记录
        }

        // 检查是否可以取消（预约开始前都可以取消）
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(reservation.getStartTime())) {
            return false;
        }

        reservation.setStatus(4); // 已取消
        boolean result = updateById(reservation);

        if (result) {
            // 释放座位
            seatService.updateSeatStatus(reservation.getSeatId(), 1);

            // 扣除信用分
            userService.updateUserCredit(userId, -1, "取消预约");
        }

        return result;
    }

    @Override
    @Transactional
    public boolean checkIn(String qrcodeContent, Long reservationId, Long userId) {
        Reservation reservation = null;
        
        if (reservationId != null) {
            // 通过预约ID查找
            reservation = getById(reservationId);
            if (reservation == null || !reservation.getUserId().equals(userId)) {
                return false;
            }
        } else if (StrUtil.isNotBlank(qrcodeContent)) {
            // 通过二维码内容查找
            QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("qrcode_content", qrcodeContent)
                       .eq("user_id", userId);
            reservation = getOne(queryWrapper);
            if (reservation == null) {
                return false;
            }
        } else {
            return false;
        }

        // 检查预约状态
        if (reservation.getStatus() != 1) {
            return false; // 只能签到已预约状态的记录
        }

        LocalDateTime now = LocalDateTime.now();

        // 检查签到时间是否合理（预约开始前2小时到预约开始后30分钟内，方便测试）
        if (now.isBefore(reservation.getStartTime().minusHours(2)) ||
            now.isAfter(reservation.getStartTime().plusMinutes(30))) {
            return false;
        }

        // 更新签到时间
        reservation.setCheckInTime(now);
        reservation.setStatus(2); // 已签到

        boolean result = updateById(reservation);

        if (result) {
            // 增加信用分
            userService.updateUserCredit(userId, 2, "正常签到");
        }

        return result;
    }

    @Override
    @Transactional
    public boolean endReservation(Long reservationId, Long userId) {
        Reservation reservation = getById(reservationId);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            return false;
        }

        if (reservation.getStatus() != 2) {
            return false; // 只能结束已签到的预约
        }

        LocalDateTime now = LocalDateTime.now();
        reservation.setActualEndTime(now);
        reservation.setStatus(3); // 已完成

        boolean result = updateById(reservation);

        if (result) {
            // 释放座位
            seatService.updateSeatStatus(reservation.getSeatId(), 1);

            // 计算信用分奖励
            long usedMinutes = Duration.between(reservation.getCheckInTime(), now).toMinutes();
            long expectedMinutes = Duration.between(reservation.getStartTime(), reservation.getEndTime()).toMinutes();

            if (usedMinutes >= expectedMinutes * 0.8) {
                // 使用时长超过80%，给予额外奖励
                userService.updateUserCredit(userId, 1, "提前结束使用");
            }
        }

        return result;
    }

    @Override
    public Page<Map<String, Object>> getUserReservations(Long userId, int current, int size, Integer status) {
        Page<Reservation> page = new Page<>(current, size);
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("reservation_time");

        if (status != null) {
            queryWrapper.eq("status", status);
        }

        Page<Reservation> reservationPage = page(page, queryWrapper);
        
        // 转换为包含roomName和seatNumber的Map
        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(reservationPage.getTotal());
        resultPage.setRecords(reservationPage.getRecords().stream().map(reservation -> {
            Map<String, Object> map = new java.util.HashMap<>();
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
            
            return map;
        }).collect(java.util.stream.Collectors.toList()));
        
        return resultPage;
    }

    @Override
    public List<Reservation> getCurrentReservations(Long seatId) {
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seat_id", seatId)
                   .eq("status", 2) // 已签到状态
                   .le("start_time", now)
                   .ge("end_time", now);

        return list(queryWrapper);
    }

    @Override
    public List<Reservation> getReservationsByTimeRange(Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seat_id", seatId)
                   .in("status", 1, 2) // 已预约或已签到
                   .and(wrapper -> wrapper
                       .and(w -> w.le("start_time", endTime).ge("end_time", startTime))
                       .or(w -> w.le("start_time", startTime).ge("end_time", startTime))
                       .or(w -> w.ge("start_time", startTime).le("end_time", endTime))
                   );

        return list(queryWrapper);
    }

    @Override
    public boolean checkSeatAvailable(Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflictingReservations = getReservationsByTimeRange(seatId, startTime, endTime);
        return conflictingReservations.isEmpty();
    }

    @Override
    public boolean checkUserCanReserve(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        User user = userService.getById(userId);
        if (user == null || user.getStatus() != 1) {
            return false;
        }

        // 检查信用分限制
        if (user.getCreditScore() < 30) {
            return false; // 信用分太低，禁止预约
        }

        // 检查是否有时间冲突的有效预约
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .in("status", 1, 2) // 已预约或已签到
                   .ge("end_time", now)
                   .and(wrapper -> wrapper
                       .and(w -> w.le("start_time", endTime).ge("end_time", startTime))
                       .or(w -> w.le("start_time", startTime).ge("end_time", startTime))
                       .or(w -> w.ge("start_time", startTime).le("end_time", endTime))
                   );

        long conflictingReservationCount = count(queryWrapper);
        if (conflictingReservationCount > 0) {
            return false; // 有时间冲突的预约
        }

        // 检查当天预约次数限制（信用分低的情况下）
        if (user.getCreditScore() < 60) {
            LocalDateTime dayStart = startTime.toLocalDate().atStartOfDay();
            LocalDateTime dayEnd = startTime.toLocalDate().atTime(23, 59, 59);

            QueryWrapper<Reservation> dailyQuery = new QueryWrapper<>();
            dailyQuery.eq("user_id", userId)
                     .eq("status", 1)
                     .between("start_time", dayStart, dayEnd);

            long dailyReservationCount = count(dailyQuery);
            if (dailyReservationCount >= 1) {
                return false; // 信用分低时每天只能预约1次
            }
        }

        return true;
    }

    @Override
    @Transactional
    public void releaseExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime timeoutThreshold = now.minusMinutes(15);

        // 查找超时未签到的预约
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1) // 已预约状态
                   .lt("start_time", timeoutThreshold);

        List<Reservation> expiredReservations = list(queryWrapper);

        for (Reservation reservation : expiredReservations) {
            // 标记为违约
            reservation.setStatus(5); // 违约
            updateById(reservation);

            // 释放座位
            seatService.updateSeatStatus(reservation.getSeatId(), 1);

            // 扣除信用分
            userService.updateUserCredit(reservation.getUserId(), -5, "超时未签到");
        }
    }

    @Override
    public String generateQRCode(Long reservationId, Long userId, String seatNumber) {
        if (reservationId == null) {
            return qrCodeUtil.generateQRCodeContent(System.currentTimeMillis(), userId, seatNumber);
        }
        return qrCodeUtil.generateQRCodeContent(reservationId, userId, seatNumber);
    }

    @Override
    public boolean validateQRCode(String qrcodeContent, Long reservationId, Long userId) {
        return qrCodeUtil.validateQRCodeContent(qrcodeContent, reservationId, userId);
    }

    @Override
    public Page<Map<String, Object>> getAllReservations(int current, int size, String username, Long roomId, Integer status) {
        // 首先获取所有座位，用于后续的roomId过滤
        List<Seat> allSeats = seatService.list();
        
        // 如果指定了roomId，收集所有属于该自习室的座位ID
        List<Long> seatIds = null;
        if (roomId != null) {
            seatIds = allSeats.stream()
                .filter(seat -> seat.getRoomId() != null && seat.getRoomId().equals(roomId))
                .map(Seat::getId)
                .collect(java.util.stream.Collectors.toList());
        }
        
        // 如果指定了username，收集所有匹配的用户ID
        List<Long> userIds = null;
        if (username != null && !username.isEmpty()) {
            QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
            userQueryWrapper.and(wrapper -> wrapper
                .like("username", username)
                .or()
                .like("real_name", username)
            );
            List<User> users = userService.list(userQueryWrapper);
            userIds = users.stream()
                .map(User::getId)
                .collect(java.util.stream.Collectors.toList());
        }
        
        Page<Reservation> page = new Page<>(current, size);
        QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("reservation_time");

        if (status != null) {
            queryWrapper.eq("status", status);
        } else {
            // 默认只查询有效预约（已预约、已签到、已完成），不包含取消和违约
            queryWrapper.in("status", 1, 2, 3);
        }
        
        // 如果有座位ID列表，筛选这些座位的预约
        if (seatIds != null) {
            if (!seatIds.isEmpty()) {
                queryWrapper.in("seat_id", seatIds);
            } else {
                // 如果没有座位属于该自习室，返回空结果
                queryWrapper.in("seat_id", -1); // 使用一个不存在的座位ID
            }
        }
        
        // 如果有用户ID列表，筛选这些用户的预约
        if (userIds != null && !userIds.isEmpty()) {
            queryWrapper.in("user_id", userIds);
        }

        // 执行分页查询
        Page<Reservation> reservationPage = page(page, queryWrapper);
        
        // 转换为包含roomName、seatNumber和userName的Map
        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(reservationPage.getTotal());
        resultPage.setRecords(reservationPage.getRecords().stream().map(reservation -> {
            Map<String, Object> map = new java.util.HashMap<>();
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
            
            // 添加userName
            User user = userService.getById(reservation.getUserId());
            if (user != null) {
                map.put("userName", user.getRealName() != null && !user.getRealName().isEmpty() ? user.getRealName() : user.getUsername());
            }
            
            // 添加roomName和seatNumber
            String roomName = "未知自习室";
            String seatNumber = "未知座位";
            Long roomIdValue = null;
            
            Seat seat = seatService.getById(reservation.getSeatId());
            if (seat != null) {
                seatNumber = seat.getSeatNumber();
                roomIdValue = seat.getRoomId();
                // 根据seat的roomId获取roomName
                com.xiaou.studyroom.entity.StudyRoom studyRoom = studyRoomService.getById(seat.getRoomId());
                if (studyRoom != null) {
                    roomName = studyRoom.getRoomName();
                }
            }
            
            map.put("roomName", roomName);
            map.put("seatNumber", seatNumber);
            map.put("roomId", roomIdValue);
            
            return map;
        }).collect(java.util.stream.Collectors.toList()));
        
        return resultPage;
    }
}