-- 创建物流信息表
CREATE TABLE `logistics` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint(20) NOT NULL COMMENT '关联订单ID',
  `logistics_company` varchar(50) DEFAULT NULL COMMENT '物流公司',
  `logistics_no` varchar(50) DEFAULT NULL COMMENT '物流单号',
  `logistics_status` int(11) DEFAULT 0 COMMENT '物流状态：0-待发货，1-已发货，2-运输中，3-已送达',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  CONSTRAINT `fk_logistics_order` FOREIGN KEY (`order_id`) REFERENCES `heritage_order` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流信息表';

-- 创建物流轨迹表
CREATE TABLE `logistics_track` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `logistics_id` int(11) NOT NULL COMMENT '关联物流ID',
  `status` int(11) NOT NULL COMMENT '状态码',
  `description` varchar(255) DEFAULT NULL COMMENT '状态描述',
  `location` varchar(100) DEFAULT NULL COMMENT '所在位置',
  `time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  PRIMARY KEY (`id`),
  KEY `idx_logistics_id` (`logistics_id`),
  CONSTRAINT `fk_track_logistics` FOREIGN KEY (`logistics_id`) REFERENCES `logistics` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流轨迹表';
