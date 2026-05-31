package com.xiaou.studyroom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("feedback")
public class Feedback {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("room_id")
    private Long roomId;

    @TableField("type")
    private String type;

    @TableField("content")
    private String content;

    @TableField("image_path")
    private String imagePath;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField("status")
    private String status;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handle_time")
    private LocalDateTime handleTime;

    @TableField("handle_result")
    private String handleResult;

    // 关联的用户信息
    @TableField(exist = false)
    private User user;

    // 关联的自习室信息
    @TableField(exist = false)
    private StudyRoom studyRoom;

    // 关联的处理人信息
    @TableField(exist = false)
    private User handler;
}