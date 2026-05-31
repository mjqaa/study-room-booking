-- 反馈表
CREATE TABLE `feedback` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `room_id` bigint(20) NOT NULL COMMENT '自习室ID',
  `type` varchar(50) NOT NULL COMMENT '反馈类型（如：设备损坏、环境问题等）',
  `content` text NOT NULL COMMENT '反馈内容',
  `image_path` varchar(255) COMMENT '图片路径',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '反馈时间',
  `status` varchar(20) COMMENT '处理状态（待处理、处理中、已处理）',
  `handler_id` bigint(20) COMMENT '处理人ID',
  `handle_time` datetime COMMENT '处理时间',
  `handle_result` text COMMENT '处理结果',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自习室反馈表';