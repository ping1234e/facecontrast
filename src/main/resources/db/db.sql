-- labor.t_event_log definition

CREATE TABLE `t_event_log` (
                               `id` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '0' COMMENT '主键id',
                               `project_code` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `project_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `event_content` longtext CHARACTER SET utf8 COMMENT '事件报文',
                               `del_flag` tinyint(1) unsigned DEFAULT '0' COMMENT '删除状态(0-正常,1-已删除)',
                               `create_by` varchar(32) CHARACTER SET utf8 DEFAULT NULL COMMENT '创建人',
                               `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                               `update_by` varchar(32) CHARACTER SET utf8 DEFAULT NULL COMMENT '更新人',
                               `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               `remark` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `birthday` datetime DEFAULT NULL,
                               `contrast_result` tinyint(4) NOT NULL,
                               `face_id` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL,
                               `face_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `id_number` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `realname` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `sex` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `similarity` float NOT NULL,
                               `snap_face_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `snap_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
                               `labor_status` tinyint(4) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;