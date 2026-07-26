-- ----------------------------------------------------------------------------
-- 律师事务所 OA 管理系统 —— 建表脚本（MySQL 5.7+ / 8.0）
--
-- 架构说明：单库多租户 + 租户内分所隔离
--   tenant_id  一个租户 = 一家律师事务所（含其全部分所），由框架强制隔离
--   office_id  租户内的分所维度，由 LawOfficeDataPermissionRule 隔离
--              总所可见全所数据，分所仅见本所，分所相对独立运营
--
-- 执行顺序：先执行本脚本建表，再执行 law-oa-menu.sql 初始化菜单权限与字典
-- ----------------------------------------------------------------------------

-- ============================================================================
-- 一、总分所组织与人事
-- ============================================================================

DROP TABLE IF EXISTS `law_office`;
CREATE TABLE `law_office` (
  `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '分所编号',
  `parent_id`      bigint       NOT NULL DEFAULT 0 COMMENT '上级分所编号，总所为 0',
  `name`           varchar(64)  NOT NULL COMMENT '分所名称',
  `code`           varchar(32)  DEFAULT NULL COMMENT '分所编码，用作案件与单据编号前缀',
  `type`           tinyint      NOT NULL DEFAULT 2 COMMENT '类型：1-总所 2-分所 3-办公室/团队',
  `leader_user_id` bigint       DEFAULT NULL COMMENT '分所主任的用户编号',
  `license_no`     varchar(64)  DEFAULT NULL COMMENT '执业许可证号',
  `credit_code`    varchar(64)  DEFAULT NULL COMMENT '统一社会信用代码',
  `phone`          varchar(32)  DEFAULT NULL COMMENT '联系电话',
  `address`        varchar(255) DEFAULT NULL COMMENT '通讯地址',
  `city`           varchar(64)  DEFAULT NULL COMMENT '所在城市',
  `establish_date` date         DEFAULT NULL COMMENT '成立日期',
  `sort`           int          NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status`         tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-开启 1-关闭',
  `remark`         varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`        varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`        varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`      bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_parent` (`tenant_id`, `parent_id`),
  KEY `idx_tenant_code` (`tenant_id`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所分所（总分所组织架构）';

DROP TABLE IF EXISTS `law_staff`;
CREATE TABLE `law_staff` (
  `id`                      bigint        NOT NULL AUTO_INCREMENT COMMENT '档案编号',
  `user_id`                 bigint        NOT NULL COMMENT '系统用户编号',
  `office_id`               bigint        NOT NULL COMMENT '所属分所编号',
  `staff_no`                varchar(32)   DEFAULT NULL COMMENT '工号',
  `name`                    varchar(64)   NOT NULL COMMENT '姓名',
  `sex`                     tinyint       DEFAULT NULL COMMENT '性别：1-男 2-女',
  `birthday`                date          DEFAULT NULL COMMENT '出生日期',
  `id_number`               varchar(64)   DEFAULT NULL COMMENT '身份证号',
  `mobile`                  varchar(32)   DEFAULT NULL COMMENT '手机号',
  `email`                   varchar(128)  DEFAULT NULL COMMENT '邮箱',
  `title`                   tinyint       DEFAULT NULL COMMENT '职级，见 LawStaffTitleEnum',
  `license_no`              varchar(64)   DEFAULT NULL COMMENT '律师执业证号',
  `license_date`            date          DEFAULT NULL COMMENT '执业证发证日期',
  `practice_years`          int           DEFAULT NULL COMMENT '执业年限',
  `practice_areas`          varchar(255)  DEFAULT NULL COMMENT '专业领域，逗号分隔',
  `education`               varchar(64)   DEFAULT NULL COMMENT '学历',
  `school`                  varchar(128)  DEFAULT NULL COMMENT '毕业院校',
  `entry_date`              date          DEFAULT NULL COMMENT '入所日期',
  `regular_date`            date          DEFAULT NULL COMMENT '转正日期',
  `resign_date`             date          DEFAULT NULL COMMENT '离职日期',
  `staff_status`            tinyint       NOT NULL DEFAULT 2 COMMENT '在职状态：1-试用 2-正式 3-停薪留职 4-离职',
  `data_scope`              tinyint       NOT NULL DEFAULT 3 COMMENT '数据范围：1-全所 2-本所及下属 3-本分所 4-仅本人',
  `commission_ratio`        decimal(10,2) DEFAULT NULL COMMENT '办案提成比例（%）',
  `source_commission_ratio` decimal(10,2) DEFAULT NULL COMMENT '案源提成比例（%）',
  `base_salary`             decimal(18,2) DEFAULT NULL COMMENT '基本工资',
  `year_target`             decimal(18,2) DEFAULT NULL COMMENT '年度创收目标',
  `avatar`                  varchar(512)  DEFAULT NULL COMMENT '头像',
  `introduction`            text          COMMENT '个人简介',
  `emergency_contact`       varchar(64)   DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone`         varchar(32)   DEFAULT NULL COMMENT '紧急联系电话',
  `remark`                  varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`                 varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`                 varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`                 bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`               bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  -- 数据权限解析的入口，必须高效
  KEY `idx_tenant_user` (`tenant_id`, `user_id`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`),
  KEY `idx_license_no` (`license_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所人事档案（分所归属与数据范围的唯一来源）';

-- ============================================================================
-- 二、审批流程引擎（标准化可自定义）
-- ============================================================================

DROP TABLE IF EXISTS `law_flow_definition`;
CREATE TABLE `law_flow_definition` (
  `id`                 bigint       NOT NULL AUTO_INCREMENT COMMENT '流程编号',
  `code`               varchar(64)  NOT NULL COMMENT '流程标识，租户内唯一',
  `name`               varchar(128) NOT NULL COMMENT '流程名称',
  `biz_type`           tinyint      NOT NULL COMMENT '业务类型，见 LawFlowBizTypeEnum',
  `office_ids`         varchar(512) DEFAULT NULL COMMENT '适用分所编号数组，为空表示全所通用',
  `priority`           int          NOT NULL DEFAULT 100 COMMENT '匹配优先级，越小越优先',
  `description`        varchar(500) DEFAULT NULL COMMENT '流程说明',
  `allow_withdraw`     bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否允许发起人撤回',
  `allow_add_sign`     bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否允许加签',
  `allow_transfer`     bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否允许转办',
  `reject_handle_type` tinyint      NOT NULL DEFAULT 1 COMMENT '驳回处理：1-回到发起人 2-回到上一节点',
  `status`             tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-开启 1-关闭',
  `version`            int          NOT NULL DEFAULT 1 COMMENT '版本号',
  `creator`            varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_biz_status` (`tenant_id`, `biz_type`, `status`, `priority`),
  KEY `idx_tenant_code` (`tenant_id`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程定义';

DROP TABLE IF EXISTS `law_flow_node`;
CREATE TABLE `law_flow_node` (
  `id`                   bigint        NOT NULL AUTO_INCREMENT COMMENT '节点编号',
  `definition_id`        bigint        NOT NULL COMMENT '流程定义编号',
  `name`                 varchar(128)  NOT NULL COMMENT '节点名称',
  `sort`                 int           NOT NULL COMMENT '节点顺序',
  `node_type`            tinyint       NOT NULL DEFAULT 1 COMMENT '节点类型：1-单人 2-会签 3-或签 4-依次 5-抄送',
  `approver_type`        tinyint       NOT NULL COMMENT '审批人类型，见 LawFlowApproverTypeEnum',
  `approver_ids`         varchar(512)  DEFAULT NULL COMMENT '审批人编号数组（用户/角色/岗位）',
  `condition_type`       tinyint       NOT NULL DEFAULT 0 COMMENT '条件类型：0-始终 1-金额区间 2-表达式',
  `amount_min`           decimal(18,2) DEFAULT NULL COMMENT '金额下限（含）',
  `amount_max`           decimal(18,2) DEFAULT NULL COMMENT '金额上限（不含），为空不限',
  `condition_expression` varchar(500)  DEFAULT NULL COMMENT '条件表达式（Spring EL）',
  `empty_handle_type`    tinyint       NOT NULL DEFAULT 1 COMMENT '审批人为空：1-自动通过 2-转分所主任 3-中止',
  `timeout_hours`        int           DEFAULT NULL COMMENT '超时小时数',
  `timeout_handle_type`  tinyint       DEFAULT NULL COMMENT '超时处理：1-提醒 2-自动通过 3-转上级',
  `allow_reject`         bit(1)        NOT NULL DEFAULT b'1' COMMENT '是否允许驳回',
  `remark`               varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`              varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`              varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`              bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`            bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_definition_sort` (`definition_id`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程节点';

DROP TABLE IF EXISTS `law_flow_instance`;
CREATE TABLE `law_flow_instance` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '实例编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `definition_id`      bigint        NOT NULL COMMENT '流程定义编号',
  `definition_name`    varchar(128)  DEFAULT NULL COMMENT '流程定义名称（快照）',
  `definition_version` int           DEFAULT NULL COMMENT '流程定义版本（快照）',
  `biz_type`           tinyint       NOT NULL COMMENT '业务类型',
  `biz_id`             bigint        NOT NULL COMMENT '业务单据编号',
  `biz_title`          varchar(255)  DEFAULT NULL COMMENT '业务单据标题',
  `amount`             decimal(18,2) DEFAULT NULL COMMENT '业务金额',
  `start_user_id`      bigint        NOT NULL COMMENT '发起人用户编号',
  `start_dept_id`      bigint        DEFAULT NULL COMMENT '发起人部门编号',
  `current_node_id`    bigint        DEFAULT NULL COMMENT '当前节点编号',
  `current_node_name`  varchar(128)  DEFAULT NULL COMMENT '当前节点名称',
  `current_node_sort`  int           DEFAULT NULL COMMENT '当前节点顺序',
  `status`             tinyint       NOT NULL DEFAULT 1 COMMENT '审批状态：0-草稿 1-审批中 2-通过 3-不通过 4-已撤销',
  `variables`          text          COMMENT '流程变量（JSON）',
  `reason`             varchar(500)  DEFAULT NULL COMMENT '结束原因',
  `end_time`           datetime      DEFAULT NULL COMMENT '结束时间',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_biz` (`tenant_id`, `biz_type`, `biz_id`),
  KEY `idx_tenant_start_user` (`tenant_id`, `start_user_id`, `status`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程实例';

DROP TABLE IF EXISTS `law_flow_task`;
CREATE TABLE `law_flow_task` (
  `id`                    bigint       NOT NULL AUTO_INCREMENT COMMENT '任务编号',
  `instance_id`           bigint       NOT NULL COMMENT '流程实例编号',
  `node_id`               bigint       NOT NULL COMMENT '节点编号',
  `node_name`             varchar(128) DEFAULT NULL COMMENT '节点名称（快照）',
  `node_sort`             int          DEFAULT NULL COMMENT '节点顺序（快照）',
  `assignee_user_id`      bigint       NOT NULL COMMENT '审批人用户编号',
  `result`                tinyint      NOT NULL DEFAULT 1 COMMENT '结果：1-待审批 2-同意 3-驳回 4-取消 5-转办 6-加签 7-抄送',
  `opinion`               varchar(1000) DEFAULT NULL COMMENT '审批意见',
  `attachments`           varchar(2000) DEFAULT NULL COMMENT '审批附件 URL',
  `signature_url`         varchar(512) DEFAULT NULL COMMENT '电子签名图片 URL',
  `create_time_real`      datetime     DEFAULT NULL COMMENT '任务送达时间',
  `end_time`              datetime     DEFAULT NULL COMMENT '审批完成时间',
  `timeout_time`          datetime     DEFAULT NULL COMMENT '超时时间点',
  `transfer_from_user_id` bigint       DEFAULT NULL COMMENT '转办来源用户编号',
  `add_sign_from_task_id` bigint       DEFAULT NULL COMMENT '加签来源任务编号',
  `sequence_order`        int          DEFAULT NULL COMMENT '依次审批时的序号',
  `creator`               varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`               varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`               bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`             bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  -- 我的待办查询的核心索引
  KEY `idx_tenant_assignee_result` (`tenant_id`, `assignee_user_id`, `result`),
  KEY `idx_instance_node` (`instance_id`, `node_id`),
  KEY `idx_timeout` (`result`, `timeout_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务';

DROP TABLE IF EXISTS `law_flow_record`;
CREATE TABLE `law_flow_record` (
  `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '记录编号',
  `instance_id`       bigint        NOT NULL COMMENT '流程实例编号',
  `task_id`           bigint        DEFAULT NULL COMMENT '任务编号',
  `node_name`         varchar(128)  DEFAULT NULL COMMENT '节点名称',
  `operate_user_id`   bigint        DEFAULT NULL COMMENT '操作人用户编号',
  `operate_user_name` varchar(64)   DEFAULT NULL COMMENT '操作人姓名（快照）',
  `operate_type`      tinyint       NOT NULL COMMENT '动作：1-发起 2-同意 3-驳回 4-撤回 5-转办 6-加签 7-抄送 8-自动通过 9-超时',
  `operate_name`      varchar(64)   DEFAULT NULL COMMENT '动作说明',
  `opinion`           varchar(1000) DEFAULT NULL COMMENT '审批意见',
  `creator`           varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`           varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_instance` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流转记录（合规留痕）';

DROP TABLE IF EXISTS `law_flow_cc`;
CREATE TABLE `law_flow_cc` (
  `id`          bigint   NOT NULL AUTO_INCREMENT COMMENT '抄送编号',
  `instance_id` bigint   NOT NULL COMMENT '流程实例编号',
  `node_id`     bigint   DEFAULT NULL COMMENT '节点编号',
  `user_id`     bigint   NOT NULL COMMENT '被抄送人用户编号',
  `read_status` bit(1)   NOT NULL DEFAULT b'0' COMMENT '是否已读',
  `read_time`   datetime DEFAULT NULL COMMENT '阅读时间',
  `creator`     varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`     varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     bit(1)   NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`   bigint   NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_user_read` (`tenant_id`, `user_id`, `read_status`),
  KEY `idx_instance` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批抄送';

-- ============================================================================
-- 三、客户管理
-- ============================================================================

DROP TABLE IF EXISTS `law_client`;
CREATE TABLE `law_client` (
  `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '客户编号',
  `office_id`             bigint        DEFAULT NULL COMMENT '分所编号',
  `client_no`             varchar(64)   DEFAULT NULL COMMENT '客户编码',
  `name`                  varchar(128)  NOT NULL COMMENT '客户名称',
  `name_normalized`       varchar(128)  DEFAULT NULL COMMENT '归一化名称，用于利冲与查重',
  `client_type`           tinyint       NOT NULL DEFAULT 1 COMMENT '类型：1-个人 2-企业 3-社会组织 4-政府',
  `level`                 tinyint       DEFAULT NULL COMMENT '客户等级',
  `source`                tinyint       DEFAULT NULL COMMENT '客户来源',
  `referrer`              varchar(128)  DEFAULT NULL COMMENT '介绍人',
  `industry`              varchar(64)   DEFAULT NULL COMMENT '所属行业',
  `id_type`               tinyint       DEFAULT NULL COMMENT '证件类型',
  `id_number`             varchar(64)   DEFAULT NULL COMMENT '证件号码',
  `credit_code`           varchar(64)   DEFAULT NULL COMMENT '统一社会信用代码',
  `legal_person`          varchar(64)   DEFAULT NULL COMMENT '法定代表人',
  `phone`                 varchar(32)   DEFAULT NULL COMMENT '联系电话',
  `email`                 varchar(128)  DEFAULT NULL COMMENT '电子邮箱',
  `address`               varchar(255)  DEFAULT NULL COMMENT '地址',
  `owner_user_id`         bigint        DEFAULT NULL COMMENT '负责人用户编号',
  `case_count`            int           NOT NULL DEFAULT 0 COMMENT '累计案件数',
  `total_contract_amount` decimal(18,2) NOT NULL DEFAULT 0 COMMENT '累计合同金额',
  `total_received_amount` decimal(18,2) NOT NULL DEFAULT 0 COMMENT '累计已收金额',
  `last_follow_time`      datetime      DEFAULT NULL COMMENT '最后跟进时间',
  `blacklist`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否黑名单',
  `blacklist_reason`      varchar(500)  DEFAULT NULL COMMENT '黑名单原因',
  `credit_level`          tinyint       DEFAULT NULL COMMENT '信用评级：1-优 2-良 3-中 4-差',
  `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '状态',
  `remark`                varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`               varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`               varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`),
  KEY `idx_tenant_owner` (`tenant_id`, `owner_user_id`),
  -- 利冲黑名单检索
  KEY `idx_tenant_normalized_black` (`tenant_id`, `name_normalized`, `blacklist`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户';

DROP TABLE IF EXISTS `law_client_contact`;
CREATE TABLE `law_client_contact` (
  `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '联系人编号',
  `client_id`    bigint       NOT NULL COMMENT '客户编号',
  `name`         varchar(64)  NOT NULL COMMENT '姓名',
  `post`         varchar(64)  DEFAULT NULL COMMENT '职务',
  `dept`         varchar(64)  DEFAULT NULL COMMENT '部门',
  `mobile`       varchar(32)  DEFAULT NULL COMMENT '手机号',
  `telephone`    varchar(32)  DEFAULT NULL COMMENT '座机',
  `email`        varchar(128) DEFAULT NULL COMMENT '邮箱',
  `wechat`       varchar(64)  DEFAULT NULL COMMENT '微信',
  `primary_flag` bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否主要联系人',
  `remark`       varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`      varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`      varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`    bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_client` (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户联系人';

DROP TABLE IF EXISTS `law_client_follow`;
CREATE TABLE `law_client_follow` (
  `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '跟进编号',
  `client_id`   bigint        NOT NULL COMMENT '客户编号',
  `case_id`     bigint        DEFAULT NULL COMMENT '关联案件编号',
  `follow_type` tinyint       DEFAULT NULL COMMENT '跟进方式：1-电话 2-微信 3-邮件 4-来访 5-拜访 6-会议',
  `content`     varchar(2000) DEFAULT NULL COMMENT '跟进内容',
  `follow_time` datetime      DEFAULT NULL COMMENT '跟进时间',
  `user_id`     bigint        DEFAULT NULL COMMENT '跟进人用户编号',
  `next_time`   datetime      DEFAULT NULL COMMENT '下次跟进时间',
  `attachments` varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `creator`     varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`     varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`   bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_client` (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户跟进记录';

-- ============================================================================
-- 四、案件管理
-- ============================================================================

DROP TABLE IF EXISTS `law_case`;
CREATE TABLE `law_case` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '案件编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `case_no`            varchar(64)   NOT NULL COMMENT '案件流水号',
  `name`               varchar(255)  NOT NULL COMMENT '案件名称',
  `client_id`          bigint        DEFAULT NULL COMMENT '客户编号',
  `case_type`          tinyint       DEFAULT NULL COMMENT '案件类型',
  `cause`              varchar(128)  DEFAULT NULL COMMENT '案由',
  `stage`              varchar(64)   DEFAULT NULL COMMENT '诉讼阶段',
  `court_name`         varchar(128)  DEFAULT NULL COMMENT '法院/仲裁机构',
  `court_case_no`      varchar(128)  DEFAULT NULL COMMENT '法院案号',
  `judge_name`         varchar(64)   DEFAULT NULL COMMENT '承办法官',
  `leader_user_id`     bigint        DEFAULT NULL COMMENT '主办律师用户编号',
  `source_user_id`     bigint        DEFAULT NULL COMMENT '案源律师用户编号',
  `source_type`        tinyint       DEFAULT NULL COMMENT '案源来源',
  `target_amount`      decimal(18,2) DEFAULT NULL COMMENT '标的额',
  `charge_type`        tinyint       DEFAULT NULL COMMENT '收费方式',
  `contract_amount`    decimal(18,2) DEFAULT NULL COMMENT '合同约定律师费',
  `received_amount`    decimal(18,2) NOT NULL DEFAULT 0 COMMENT '已收律师费',
  `risk_ratio`         decimal(10,2) DEFAULT NULL COMMENT '风险代理比例（%）',
  `hourly_rate`        decimal(18,2) DEFAULT NULL COMMENT '计时单价',
  `entrust_date`       date          DEFAULT NULL COMMENT '委托日期',
  `contract_no`        varchar(64)   DEFAULT NULL COMMENT '委托合同编号',
  `filing_date`        date          DEFAULT NULL COMMENT '立案日期',
  `close_date`         date          DEFAULT NULL COMMENT '结案日期',
  `close_type`         varchar(64)   DEFAULT NULL COMMENT '结案方式',
  `close_result`       varchar(1000) DEFAULT NULL COMMENT '结案结果说明',
  `status`             tinyint       NOT NULL DEFAULT 0 COMMENT '案件状态，见 LawCaseStatusEnum',
  `conflict_check_id`  bigint        DEFAULT NULL COMMENT '利冲审查单编号',
  `conflict_result`    tinyint       DEFAULT NULL COMMENT '利冲审查结论',
  `flow_instance_id`   bigint        DEFAULT NULL COMMENT '立案审批流程实例编号',
  `secret_level`       tinyint       DEFAULT NULL COMMENT '保密等级',
  `important`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否重大疑难案件',
  `last_progress_time` datetime      DEFAULT NULL COMMENT '最后进展时间',
  `archive_no`         varchar(64)   DEFAULT NULL COMMENT '归档号',
  `archive_time`       datetime      DEFAULT NULL COMMENT '归档时间',
  `description`        text          COMMENT '案件简介',
  `remark`             varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `status`),
  KEY `idx_tenant_leader` (`tenant_id`, `leader_user_id`),
  KEY `idx_tenant_client` (`tenant_id`, `client_id`),
  KEY `idx_tenant_case_no` (`tenant_id`, `case_no`),
  -- "同案双方代理"利冲检索
  KEY `idx_tenant_court_case_no` (`tenant_id`, `court_case_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件';

DROP TABLE IF EXISTS `law_case_party`;
CREATE TABLE `law_case_party` (
  `id`                 bigint       NOT NULL AUTO_INCREMENT COMMENT '当事人编号',
  `case_id`            bigint       DEFAULT NULL COMMENT '案件编号',
  `conflict_check_id`  bigint       DEFAULT NULL COMMENT '利冲审查单编号',
  `office_id`          bigint       DEFAULT NULL COMMENT '来源分所编号（仅记录，不参与权限过滤）',
  `party_role`         tinyint      NOT NULL COMMENT '角色：1-我方 2-对方 3-第三人 4-关联方',
  `party_type`         tinyint      DEFAULT NULL COMMENT '主体类型：1-自然人 2-法人 3-非法人组织 4-机关',
  `name`               varchar(128) NOT NULL COMMENT '名称/姓名',
  `name_normalized`    varchar(128) DEFAULT NULL COMMENT '归一化名称（利冲匹配键）',
  `id_type`            tinyint      DEFAULT NULL COMMENT '证件类型',
  `id_number`          varchar(64)  DEFAULT NULL COMMENT '证件号码（利冲强匹配）',
  `credit_code`        varchar(64)  DEFAULT NULL COMMENT '统一社会信用代码（利冲强匹配）',
  `legal_person`       varchar(64)  DEFAULT NULL COMMENT '法定代表人',
  `phone`              varchar(32)  DEFAULT NULL COMMENT '联系电话',
  `address`            varchar(255) DEFAULT NULL COMMENT '地址',
  `litigation_status`  varchar(64)  DEFAULT NULL COMMENT '诉讼地位',
  `related_party_id`   bigint       DEFAULT NULL COMMENT '关联主体的当事人编号',
  `relationship`       varchar(128) DEFAULT NULL COMMENT '关联关系说明',
  `remark`             varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_case` (`case_id`),
  KEY `idx_conflict_check` (`conflict_check_id`),
  -- 以下三个索引直接决定利益冲突检索的性能，务必保留
  KEY `idx_tenant_normalized` (`tenant_id`, `name_normalized`),
  KEY `idx_tenant_id_number` (`tenant_id`, `id_number`),
  KEY `idx_tenant_credit_code` (`tenant_id`, `credit_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件当事人（利益冲突检索的数据基石）';

DROP TABLE IF EXISTS `law_case_member`;
CREATE TABLE `law_case_member` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
  `case_id`          bigint        NOT NULL COMMENT '案件编号',
  `user_id`          bigint        NOT NULL COMMENT '成员用户编号',
  `member_role`      tinyint       NOT NULL COMMENT '办案角色：1-主办 2-协办 3-助理 4-实习 5-督办 6-行政',
  `write_permission` bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否可编辑案件',
  `share_ratio`      decimal(10,2) DEFAULT NULL COMMENT '创收分配比例（%）',
  `work_hours`       decimal(10,2) NOT NULL DEFAULT 0 COMMENT '累计投入工时',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_case_user` (`case_id`, `user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件团队成员（案件级协作权限）';

DROP TABLE IF EXISTS `law_case_progress`;
CREATE TABLE `law_case_progress` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '进展编号',
  `case_id`          bigint        NOT NULL COMMENT '案件编号',
  `progress_type`    tinyint       NOT NULL DEFAULT 1 COMMENT '类型：1-办案进展 2-团队讨论 3-系统事件',
  `node`             varchar(128)  DEFAULT NULL COMMENT '进展节点',
  `content`          text          COMMENT '进展内容',
  `happen_time`      datetime      DEFAULT NULL COMMENT '发生时间',
  `user_id`          bigint        DEFAULT NULL COMMENT '记录人用户编号',
  `attachments`      varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `mention_user_ids` varchar(512)  DEFAULT NULL COMMENT '@ 提醒的用户编号',
  `parent_id`        bigint        DEFAULT NULL COMMENT '父级进展编号（回复）',
  `client_visible`   bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否对客户可见',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_case` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办案进展（时间轴与在线协作）';

DROP TABLE IF EXISTS `law_case_task`;
CREATE TABLE `law_case_task` (
  `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '任务编号',
  `office_id`         bigint        DEFAULT NULL COMMENT '分所编号',
  `case_id`           bigint        NOT NULL COMMENT '案件编号',
  `title`             varchar(255)  NOT NULL COMMENT '任务标题',
  `content`           text          COMMENT '任务内容',
  `assignee_user_id`  bigint        DEFAULT NULL COMMENT '负责人用户编号',
  `assigner_user_id`  bigint        DEFAULT NULL COMMENT '指派人用户编号',
  `priority`          tinyint       DEFAULT NULL COMMENT '优先级：1-低 2-中 3-高 4-紧急',
  `plan_end_time`     datetime      DEFAULT NULL COMMENT '计划完成时间',
  `finish_time`       datetime      DEFAULT NULL COMMENT '实际完成时间',
  `status`            tinyint       NOT NULL DEFAULT 1 COMMENT '状态：1-待处理 2-进行中 3-已完成 4-已取消',
  `result`            varchar(1000) DEFAULT NULL COMMENT '完成说明',
  `attachments`       varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `creator`           varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`           varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_case` (`case_id`),
  KEY `idx_tenant_assignee_status` (`tenant_id`, `assignee_user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件任务';

DROP TABLE IF EXISTS `law_case_schedule`;
CREATE TABLE `law_case_schedule` (
  `id`                   bigint        NOT NULL AUTO_INCREMENT COMMENT '日程编号',
  `office_id`            bigint        DEFAULT NULL COMMENT '分所编号',
  `case_id`              bigint        DEFAULT NULL COMMENT '案件编号',
  `schedule_type`        tinyint       NOT NULL COMMENT '类型：1-开庭 2-举证期限 3-上诉期限 4-答辩期限 5-诉讼时效 6-执行期限 7-会见 8-立案 99-其他',
  `title`                varchar(255)  NOT NULL COMMENT '标题',
  `content`              text          COMMENT '内容说明',
  `location`             varchar(255)  DEFAULT NULL COMMENT '地点',
  `start_time`           datetime      DEFAULT NULL COMMENT '开始时间/截止时间',
  `end_time`             datetime      DEFAULT NULL COMMENT '结束时间',
  `owner_user_id`        bigint        DEFAULT NULL COMMENT '负责人用户编号',
  `participant_user_ids` varchar(512)  DEFAULT NULL COMMENT '参与人用户编号',
  `remind_days`          int           DEFAULT NULL COMMENT '提前提醒天数',
  `remind_status`        bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已提醒',
  `critical`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否关键期限（逾期丧失实体权利）',
  `status`               tinyint       NOT NULL DEFAULT 1 COMMENT '状态：1-待办 2-已完成 3-已取消',
  `finish_time`          datetime      DEFAULT NULL COMMENT '完成时间',
  `creator`              varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`              varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`              bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`            bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_case` (`case_id`),
  KEY `idx_tenant_owner_start` (`tenant_id`, `owner_user_id`, `start_time`),
  -- 到期提醒定时任务的扫描索引
  KEY `idx_remind` (`status`, `remind_status`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件日程与法定期限';

-- ============================================================================
-- 五、利益冲突审查
-- ============================================================================

DROP TABLE IF EXISTS `law_conflict_check`;
CREATE TABLE `law_conflict_check` (
  `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '审查单编号',
  `office_id`         bigint        DEFAULT NULL COMMENT '分所编号',
  `check_no`          varchar(64)   DEFAULT NULL COMMENT '审查单号',
  `case_name`         varchar(255)  NOT NULL COMMENT '拟承办案件名称',
  `case_type`         tinyint       DEFAULT NULL COMMENT '案件类型',
  `cause`             varchar(128)  DEFAULT NULL COMMENT '案由',
  `court_case_no`     varchar(128)  DEFAULT NULL COMMENT '法院案号',
  `client_id`         bigint        DEFAULT NULL COMMENT '客户编号',
  `leader_user_id`    bigint        DEFAULT NULL COMMENT '拟主办律师用户编号',
  `target_amount`     decimal(18,2) DEFAULT NULL COMMENT '标的额',
  `description`       text          COMMENT '案件简介',
  `apply_user_id`     bigint        DEFAULT NULL COMMENT '申请人用户编号',
  `apply_time`        datetime      DEFAULT NULL COMMENT '申请时间',
  `risk_level`        tinyint       NOT NULL DEFAULT 0 COMMENT '最高风险等级：0-无 1-低 2-中 3-高 4-禁止',
  `hit_count`         int           NOT NULL DEFAULT 0 COMMENT '命中冲突条数',
  `check_time`        datetime      DEFAULT NULL COMMENT '检索时间',
  `check_cost`        bigint        DEFAULT NULL COMMENT '检索耗时（毫秒）',
  `scan_count`        int           DEFAULT NULL COMMENT '检索覆盖的历史当事人总数',
  `check_result`      tinyint       DEFAULT NULL COMMENT '审查结论：1-通过 2-有条件通过 3-不通过 4-系统拦截',
  `conclusion`        varchar(2000) DEFAULT NULL COMMENT '审批意见/豁免理由',
  `isolation_measure` varchar(1000) DEFAULT NULL COMMENT '信息隔离措施说明',
  `consent_file_url`  varchar(512)  DEFAULT NULL COMMENT '当事人书面同意函 URL',
  `status`            tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id`  bigint        DEFAULT NULL COMMENT '审批流程实例编号',
  `case_id`           bigint        DEFAULT NULL COMMENT '生成的案件编号',
  `creator`           varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`           varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `status`),
  KEY `idx_tenant_risk` (`tenant_id`, `risk_level`),
  KEY `idx_tenant_apply_user` (`tenant_id`, `apply_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='利益冲突审查单';

DROP TABLE IF EXISTS `law_conflict_check_item`;
CREATE TABLE `law_conflict_check_item` (
  `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '明细编号',
  `check_id`              bigint        NOT NULL COMMENT '利冲审查单编号',
  `rule_type`             tinyint       NOT NULL COMMENT '命中规则类型，见 LawConflictRuleTypeEnum',
  `rule_name`             varchar(128)  DEFAULT NULL COMMENT '规则名称（快照）',
  `risk_level`            tinyint       NOT NULL COMMENT '风险等级',
  `match_type`            tinyint       DEFAULT NULL COMMENT '匹配方式：1-证件号 2-名称完全一致 3-归一化名称 4-法院案号',
  `match_score`           int           DEFAULT NULL COMMENT '匹配度（0-100）',
  `source_name`           varchar(128)  DEFAULT NULL COMMENT '本次主体名称',
  `source_role`           tinyint       DEFAULT NULL COMMENT '本次主体角色',
  `source_party_id`       bigint        DEFAULT NULL COMMENT '本次主体的当事人编号',
  `target_party_id`       bigint        DEFAULT NULL COMMENT '命中的历史当事人编号',
  `target_name`           varchar(128)  DEFAULT NULL COMMENT '命中的历史主体名称',
  `target_role`           tinyint       DEFAULT NULL COMMENT '命中的历史主体角色',
  `target_case_id`        bigint        DEFAULT NULL COMMENT '命中的历史案件编号',
  `target_case_no`        varchar(64)   DEFAULT NULL COMMENT '命中的历史案件流水号',
  `target_case_name`      varchar(255)  DEFAULT NULL COMMENT '命中的历史案件名称',
  `target_case_status`    tinyint       DEFAULT NULL COMMENT '命中的历史案件状态',
  `target_office_id`      bigint        DEFAULT NULL COMMENT '命中的历史案件所属分所',
  `target_office_name`    varchar(64)   DEFAULT NULL COMMENT '命中的历史案件所属分所名称',
  `target_leader_user_id` bigint        DEFAULT NULL COMMENT '命中的历史案件主办律师',
  `description`           varchar(1000) DEFAULT NULL COMMENT '冲突说明',
  `review_result`         tinyint       DEFAULT NULL COMMENT '人工复核：1-确认冲突 2-排除 3-已豁免',
  `review_remark`         varchar(500)  DEFAULT NULL COMMENT '人工复核说明',
  `review_user_id`        bigint        DEFAULT NULL COMMENT '复核人用户编号',
  `creator`               varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`               varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_check` (`check_id`, `risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='利益冲突命中明细';

DROP TABLE IF EXISTS `law_conflict_rule`;
CREATE TABLE `law_conflict_rule` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '规则编号',
  `rule_type`       tinyint      NOT NULL COMMENT '规则类型',
  `name`            varchar(128) NOT NULL COMMENT '规则名称',
  `description`     varchar(1000) DEFAULT NULL COMMENT '规则说明/依据条款',
  `risk_level`      tinyint      NOT NULL COMMENT '风险等级',
  `blocking`        bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否强制拦截',
  `allow_exempt`    bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否允许豁免',
  `scan_months`     int          DEFAULT NULL COMMENT '检索时间范围（月），为空不限',
  `include_closed`  bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否检索已结案案件',
  `min_name_length` int          DEFAULT 2 COMMENT '名称最小匹配长度',
  `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-开启 1-关闭',
  `sort`            int          NOT NULL DEFAULT 0 COMMENT '排序',
  `creator`         varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_type` (`tenant_id`, `rule_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='利益冲突规则配置';

-- ============================================================================
-- 六、卷宗文档与知识库
-- ============================================================================

DROP TABLE IF EXISTS `law_doc_folder`;
CREATE TABLE `law_doc_folder` (
  `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '目录编号',
  `office_id`    bigint       DEFAULT NULL COMMENT '分所编号',
  `parent_id`    bigint       NOT NULL DEFAULT 0 COMMENT '上级目录编号',
  `name`         varchar(128) NOT NULL COMMENT '目录名称',
  `path`         varchar(512) DEFAULT NULL COMMENT '目录全路径',
  `biz_type`     tinyint      DEFAULT NULL COMMENT '归属类型：1-案件卷宗 2-客户档案 3-公共文档 4-个人文档',
  `biz_id`       bigint       DEFAULT NULL COMMENT '归属业务编号',
  `secret_level` tinyint      DEFAULT NULL COMMENT '密级：1-公开 2-内部 3-秘密 4-机密',
  `system_flag`  bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否系统内置目录',
  `sort`         int          NOT NULL DEFAULT 0 COMMENT '排序',
  `remark`       varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`      varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`      varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`    bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_parent` (`tenant_id`, `parent_id`),
  KEY `idx_tenant_biz` (`tenant_id`, `biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卷宗目录';

DROP TABLE IF EXISTS `law_doc_file`;
CREATE TABLE `law_doc_file` (
  `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '文档编号',
  `office_id`      bigint       DEFAULT NULL COMMENT '分所编号',
  `folder_id`      bigint       NOT NULL COMMENT '所属目录编号',
  `biz_type`       tinyint      DEFAULT NULL COMMENT '归属类型',
  `biz_id`         bigint       DEFAULT NULL COMMENT '归属业务编号',
  `name`           varchar(255) NOT NULL COMMENT '文档名称',
  `doc_type`       tinyint      DEFAULT NULL COMMENT '文档类型',
  `suffix`         varchar(32)  DEFAULT NULL COMMENT '文件后缀',
  `size`           bigint       DEFAULT NULL COMMENT '文件大小（字节）',
  `url`            varchar(1024) DEFAULT NULL COMMENT '文件访问 URL',
  `file_hash`      varchar(64)  DEFAULT NULL COMMENT '文件 MD5',
  `version`        int          NOT NULL DEFAULT 1 COMMENT '当前版本号',
  `secret_level`   tinyint      DEFAULT NULL COMMENT '密级',
  `owner_user_id`  bigint       DEFAULT NULL COMMENT '归属人用户编号',
  `lock_user_id`   bigint       DEFAULT NULL COMMENT '锁定人用户编号',
  `lock_time`      datetime     DEFAULT NULL COMMENT '锁定时间',
  `download_count` int          NOT NULL DEFAULT 0 COMMENT '下载次数',
  `view_count`     int          NOT NULL DEFAULT 0 COMMENT '查看次数',
  `archived`       bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否已归档',
  `tags`           varchar(512) DEFAULT NULL COMMENT '标签',
  `remark`         varchar(500) DEFAULT NULL COMMENT '备注/摘要',
  `creator`        varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`        varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`      bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_folder` (`folder_id`),
  KEY `idx_tenant_biz` (`tenant_id`, `biz_type`, `biz_id`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卷宗文档';

DROP TABLE IF EXISTS `law_doc_version`;
CREATE TABLE `law_doc_version` (
  `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '版本编号',
  `file_id`     bigint        NOT NULL COMMENT '文档编号',
  `version`     int           NOT NULL COMMENT '版本号',
  `name`        varchar(255)  DEFAULT NULL COMMENT '文件名称',
  `url`         varchar(1024) DEFAULT NULL COMMENT '文件访问 URL',
  `size`        bigint        DEFAULT NULL COMMENT '文件大小',
  `file_hash`   varchar(64)   DEFAULT NULL COMMENT '文件 MD5',
  `user_id`     bigint        DEFAULT NULL COMMENT '上传人用户编号',
  `change_log`  varchar(500)  DEFAULT NULL COMMENT '版本说明',
  `creator`     varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`     varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`   bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_file_version` (`file_id`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档版本';

DROP TABLE IF EXISTS `law_doc_share`;
CREATE TABLE `law_doc_share` (
  `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '授权编号',
  `target_type`    tinyint      NOT NULL COMMENT '授权对象类型：1-文档 2-目录',
  `target_id`      bigint       NOT NULL COMMENT '授权对象编号',
  `principal_type` tinyint      NOT NULL COMMENT '被授权主体类型：1-用户 2-角色 3-分所 4-部门',
  `principal_id`   bigint       NOT NULL COMMENT '被授权主体编号',
  `permission`     tinyint      NOT NULL COMMENT '权限：1-只读 2-可下载 3-可编辑 4-完全控制',
  `expire_time`    datetime     DEFAULT NULL COMMENT '授权到期时间',
  `grant_user_id`  bigint       DEFAULT NULL COMMENT '授权人用户编号',
  `remark`         varchar(500) DEFAULT NULL COMMENT '授权说明',
  `creator`        varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`        varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`      bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_target_principal` (`target_type`, `target_id`, `principal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档授权共享';

DROP TABLE IF EXISTS `law_doc_log`;
CREATE TABLE `law_doc_log` (
  `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `file_id`      bigint       DEFAULT NULL COMMENT '文档编号',
  `file_name`    varchar(255) DEFAULT NULL COMMENT '文档名称（快照）',
  `operate_type` tinyint      NOT NULL COMMENT '操作类型，见 LawDocOperateTypeEnum',
  `user_id`      bigint       DEFAULT NULL COMMENT '操作人用户编号',
  `user_name`    varchar(64)  DEFAULT NULL COMMENT '操作人姓名（快照）',
  `user_ip`      varchar(64)  DEFAULT NULL COMMENT '操作 IP',
  `remark`       varchar(500) DEFAULT NULL COMMENT '操作说明',
  `creator`      varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`      varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`    bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_file` (`file_id`),
  KEY `idx_tenant_user` (`tenant_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档操作日志（卷宗借阅留痕）';

DROP TABLE IF EXISTS `law_knowledge_category`;
CREATE TABLE `law_knowledge_category` (
  `id`            bigint      NOT NULL AUTO_INCREMENT COMMENT '分类编号',
  `parent_id`     bigint      NOT NULL DEFAULT 0 COMMENT '上级分类编号',
  `name`          varchar(64) NOT NULL COMMENT '分类名称',
  `code`          varchar(64) DEFAULT NULL COMMENT '分类编码',
  `icon`          varchar(128) DEFAULT NULL COMMENT '图标',
  `article_count` int         NOT NULL DEFAULT 0 COMMENT '文章数量',
  `sort`          int         NOT NULL DEFAULT 0 COMMENT '排序',
  `status`        tinyint     NOT NULL DEFAULT 0 COMMENT '状态',
  `creator`       varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time`   datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`       varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time`   datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`     bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_parent` (`tenant_id`, `parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所知识库分类';

DROP TABLE IF EXISTS `law_knowledge_article`;
CREATE TABLE `law_knowledge_article` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '文章编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `category_id`      bigint        NOT NULL COMMENT '分类编号',
  `title`            varchar(255)  NOT NULL COMMENT '标题',
  `summary`          varchar(1000) DEFAULT NULL COMMENT '摘要',
  `content`          longtext      COMMENT '正文（HTML）',
  `tags`             varchar(512)  DEFAULT NULL COMMENT '关键词/标签',
  `practice_area`    varchar(128)  DEFAULT NULL COMMENT '业务领域',
  `source`           tinyint       DEFAULT NULL COMMENT '来源：1-原创 2-转载 3-内部整理',
  `source_url`       varchar(512)  DEFAULT NULL COMMENT '来源说明/原文链接',
  `attachments`      varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `author_user_id`   bigint        DEFAULT NULL COMMENT '作者用户编号',
  `visible_scope`    tinyint       NOT NULL DEFAULT 1 COMMENT '可见范围：1-全所 2-本分所 3-指定角色',
  `visible_role_ids` varchar(512)  DEFAULT NULL COMMENT '可见角色编号',
  `view_count`       int           NOT NULL DEFAULT 0 COMMENT '浏览量',
  `like_count`       int           NOT NULL DEFAULT 0 COMMENT '点赞数',
  `collect_count`    int           NOT NULL DEFAULT 0 COMMENT '收藏数',
  `top_flag`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否置顶',
  `essence_flag`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否精华',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-已发布 2-已下架',
  `publish_time`     datetime      DEFAULT NULL COMMENT '发布时间',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_category_status` (`tenant_id`, `category_id`, `status`),
  KEY `idx_tenant_author` (`tenant_id`, `author_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所知识库文章';

-- ============================================================================
-- 七、费用报销
-- ============================================================================

DROP TABLE IF EXISTS `law_expense`;
CREATE TABLE `law_expense` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '报销单编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `expense_no`       varchar(64)   DEFAULT NULL COMMENT '报销单号',
  `title`            varchar(255)  NOT NULL COMMENT '报销事由',
  `apply_user_id`    bigint        NOT NULL COMMENT '申请人用户编号',
  `apply_dept_id`    bigint        DEFAULT NULL COMMENT '申请人部门编号',
  `apply_date`       date          DEFAULT NULL COMMENT '申请日期',
  `case_id`          bigint        DEFAULT NULL COMMENT '关联案件编号',
  `client_id`        bigint        DEFAULT NULL COMMENT '关联客户编号',
  `charge_to_client` bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否可向客户转嫁',
  `total_amount`     decimal(18,2) NOT NULL DEFAULT 0 COMMENT '报销总金额',
  `approved_amount`  decimal(18,2) DEFAULT NULL COMMENT '核定金额',
  `payee_name`       varchar(64)   DEFAULT NULL COMMENT '收款账户名',
  `payee_account`    varchar(64)   DEFAULT NULL COMMENT '收款账号',
  `payee_bank`       varchar(128)  DEFAULT NULL COMMENT '开户行',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id` bigint        DEFAULT NULL COMMENT '流程实例编号',
  `paid`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已付款',
  `pay_time`         datetime      DEFAULT NULL COMMENT '付款时间',
  `payment_id`       bigint        DEFAULT NULL COMMENT '付款单编号',
  `voucher_id`       bigint        DEFAULT NULL COMMENT '会计凭证编号',
  `attachments`      varchar(2000) DEFAULT NULL COMMENT '票据附件 URL',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `status`),
  KEY `idx_tenant_apply_user` (`tenant_id`, `apply_user_id`),
  KEY `idx_case` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用报销单';

DROP TABLE IF EXISTS `law_expense_item`;
CREATE TABLE `law_expense_item` (
  `id`            bigint        NOT NULL AUTO_INCREMENT COMMENT '明细编号',
  `expense_id`    bigint        NOT NULL COMMENT '报销单编号',
  `expense_type`  tinyint       NOT NULL COMMENT '费用类型',
  `subject_id`    bigint        DEFAULT NULL COMMENT '会计科目编号',
  `expense_date`  date          DEFAULT NULL COMMENT '费用发生日期',
  `description`   varchar(500)  DEFAULT NULL COMMENT '费用说明',
  `amount`        decimal(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
  `tax_amount`    decimal(18,2) DEFAULT NULL COMMENT '税额',
  `invoice_no`    varchar(64)   DEFAULT NULL COMMENT '发票号码',
  `invoice_count` int           DEFAULT NULL COMMENT '发票张数',
  `attachments`   varchar(2000) DEFAULT NULL COMMENT '票据附件 URL',
  `remark`        varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`       varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`   datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`       varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`   datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`     bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_expense` (`expense_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销明细';

-- ============================================================================
-- 八、印章与用章
-- ============================================================================

DROP TABLE IF EXISTS `law_seal`;
CREATE TABLE `law_seal` (
  `id`                     bigint       NOT NULL AUTO_INCREMENT COMMENT '印章编号',
  `office_id`              bigint       DEFAULT NULL COMMENT '分所编号',
  `name`                   varchar(128) NOT NULL COMMENT '印章名称',
  `code`                   varchar(64)  DEFAULT NULL COMMENT '印章编码',
  `seal_type`              tinyint      NOT NULL COMMENT '印章类型，见 LawSealTypeEnum',
  `image_url`              varchar(512) DEFAULT NULL COMMENT '电子印章图片 URL',
  `keeper_user_id`         bigint       DEFAULT NULL COMMENT '保管人用户编号',
  `backup_keeper_user_id`  bigint       DEFAULT NULL COMMENT '备用保管人用户编号',
  `storage_location`       varchar(255) DEFAULT NULL COMMENT '存放位置',
  `enable_date`            date         DEFAULT NULL COMMENT '启用日期',
  `record_no`              varchar(64)  DEFAULT NULL COMMENT '刻制备案号',
  `allow_online`           bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否允许在线电子盖章',
  `allow_take_out`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否允许外带',
  `use_count`              int          NOT NULL DEFAULT 0 COMMENT '累计用印次数',
  `status`                 tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `remark`                 varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`                varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`                varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`                bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`              bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`),
  KEY `idx_tenant_keeper` (`tenant_id`, `keeper_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='印章台账';

DROP TABLE IF EXISTS `law_seal_apply`;
CREATE TABLE `law_seal_apply` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '申请编号',
  `office_id`        bigint       DEFAULT NULL COMMENT '分所编号',
  `apply_no`         varchar(64)  DEFAULT NULL COMMENT '申请单号',
  `seal_id`          bigint       NOT NULL COMMENT '印章编号',
  `seal_name`        varchar(128) DEFAULT NULL COMMENT '印章名称（快照）',
  `use_type`         tinyint      NOT NULL DEFAULT 1 COMMENT '用章方式：1-现场 2-在线电子 3-外带',
  `apply_user_id`    bigint       NOT NULL COMMENT '申请人用户编号',
  `apply_dept_id`    bigint       DEFAULT NULL COMMENT '申请人部门编号',
  `apply_time`       datetime     DEFAULT NULL COMMENT '申请时间',
  `file_name`        varchar(255) DEFAULT NULL COMMENT '文件名称/用章事项',
  `purpose`          varchar(1000) DEFAULT NULL COMMENT '用章用途说明',
  `case_id`          bigint       DEFAULT NULL COMMENT '关联案件编号',
  `client_id`        bigint       DEFAULT NULL COMMENT '关联客户编号',
  `copies`           int          DEFAULT NULL COMMENT '文件份数',
  `apply_times`      int          NOT NULL DEFAULT 1 COMMENT '用章次数上限',
  `used_times`       int          NOT NULL DEFAULT 0 COMMENT '已用章次数',
  `plan_use_time`    datetime     DEFAULT NULL COMMENT '计划用章时间',
  `plan_return_time` datetime     DEFAULT NULL COMMENT '外带归还时间',
  `take_out_place`   varchar(255) DEFAULT NULL COMMENT '外带去向',
  `urgent`           bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否紧急',
  `status`           tinyint      NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id` bigint       DEFAULT NULL COMMENT '流程实例编号',
  `use_status`       tinyint      NOT NULL DEFAULT 0 COMMENT '用印状态：0-未用印 1-部分 2-已完成 3-已作废',
  `remark`           varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `status`),
  KEY `idx_tenant_apply_user` (`tenant_id`, `apply_user_id`),
  KEY `idx_seal` (`seal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用章申请';

DROP TABLE IF EXISTS `law_seal_apply_file`;
CREATE TABLE `law_seal_apply_file` (
  `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
  `apply_id`    bigint        NOT NULL COMMENT '用章申请编号',
  `name`        varchar(255)  NOT NULL COMMENT '文件名称',
  `url`         varchar(1024) DEFAULT NULL COMMENT '原始文件 URL',
  `size`        bigint        DEFAULT NULL COMMENT '文件大小',
  `sealed_url`  varchar(1024) DEFAULT NULL COMMENT '盖章后的文件 URL',
  `seal_page`   int           DEFAULT NULL COMMENT '盖章页码',
  `seal_x`      decimal(10,2) DEFAULT NULL COMMENT '盖章 X 坐标（页宽百分比）',
  `seal_y`      decimal(10,2) DEFAULT NULL COMMENT '盖章 Y 坐标（页高百分比）',
  `seal_scale`  int           DEFAULT NULL COMMENT '印章缩放比例（%）',
  `across_page` bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否骑缝章',
  `sealed`      bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已盖章',
  `creator`     varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`     varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`   bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用章申请附件（待盖章文件）';

DROP TABLE IF EXISTS `law_seal_usage`;
CREATE TABLE `law_seal_usage` (
  `id`                     bigint        NOT NULL AUTO_INCREMENT COMMENT '用印记录编号',
  `office_id`              bigint        DEFAULT NULL COMMENT '分所编号',
  `apply_id`               bigint        DEFAULT NULL COMMENT '用章申请编号',
  `seal_id`                bigint        NOT NULL COMMENT '印章编号',
  `seal_name`              varchar(128)  DEFAULT NULL COMMENT '印章名称（快照）',
  `use_type`               tinyint       DEFAULT NULL COMMENT '用章方式',
  `file_name`              varchar(255)  DEFAULT NULL COMMENT '用章文件名称',
  `sealed_file_url`        varchar(1024) DEFAULT NULL COMMENT '盖章后文件 URL',
  `copies`                 int           DEFAULT NULL COMMENT '用章份数',
  `use_time`               datetime      DEFAULT NULL COMMENT '用印时间',
  `operator_user_id`       bigint        DEFAULT NULL COMMENT '用印执行人（保管人）',
  `apply_user_id`          bigint        DEFAULT NULL COMMENT '用章人（申请人）',
  `supervisor_user_id`     bigint        DEFAULT NULL COMMENT '监督人用户编号',
  `verify_code`            varchar(64)   DEFAULT NULL COMMENT '防伪校验码，全局唯一',
  `photos`                 varchar(2000) DEFAULT NULL COMMENT '用印现场照片 URL',
  `need_return`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否需归还（外带）',
  `return_time`            datetime      DEFAULT NULL COMMENT '归还时间',
  `return_confirm_user_id` bigint        DEFAULT NULL COMMENT '归还确认人用户编号',
  `remark`                 varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`                varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`            datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`                varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`            datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`                bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`              bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_verify_code` (`verify_code`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_tenant_seal` (`tenant_id`, `seal_id`),
  KEY `idx_return` (`need_return`, `return_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用印记录（含防伪校验码）';

-- ============================================================================
-- 九、行政管理（请假、出差、考勤）
-- ============================================================================

DROP TABLE IF EXISTS `law_leave`;
CREATE TABLE `law_leave` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '请假编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `leave_no`           varchar(64)   DEFAULT NULL COMMENT '单号',
  `apply_user_id`      bigint        NOT NULL COMMENT '申请人用户编号',
  `apply_dept_id`      bigint        DEFAULT NULL COMMENT '申请人部门编号',
  `leave_type`         tinyint       DEFAULT NULL COMMENT '请假类型',
  `start_time`         datetime      DEFAULT NULL COMMENT '开始时间',
  `end_time`           datetime      DEFAULT NULL COMMENT '结束时间',
  `days`               decimal(10,2) DEFAULT NULL COMMENT '请假天数',
  `reason`             varchar(1000) DEFAULT NULL COMMENT '请假事由',
  `handover_user_id`   bigint        DEFAULT NULL COMMENT '工作交接人用户编号',
  `handover_content`   varchar(1000) DEFAULT NULL COMMENT '交接事项说明',
  `running_case_count` int           DEFAULT NULL COMMENT '在办案件数（提交时快照）',
  `status`             tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id`   bigint        DEFAULT NULL COMMENT '流程实例编号',
  `attachments`        varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_apply_user` (`tenant_id`, `apply_user_id`, `status`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请';

DROP TABLE IF EXISTS `law_travel`;
CREATE TABLE `law_travel` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '出差编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `travel_no`          varchar(64)   DEFAULT NULL COMMENT '单号',
  `apply_user_id`      bigint        NOT NULL COMMENT '申请人用户编号',
  `apply_dept_id`      bigint        DEFAULT NULL COMMENT '申请人部门编号',
  `departure`          varchar(128)  DEFAULT NULL COMMENT '出发地',
  `destination`        varchar(128)  DEFAULT NULL COMMENT '目的地',
  `transport`          tinyint       DEFAULT NULL COMMENT '交通工具',
  `start_time`         datetime      DEFAULT NULL COMMENT '开始时间',
  `end_time`           datetime      DEFAULT NULL COMMENT '结束时间',
  `days`               decimal(10,2) DEFAULT NULL COMMENT '出差天数',
  `reason`             varchar(1000) DEFAULT NULL COMMENT '出差事由',
  `case_id`            bigint        DEFAULT NULL COMMENT '关联案件编号',
  `companion_user_ids` varchar(512)  DEFAULT NULL COMMENT '同行人员用户编号',
  `budget_amount`      decimal(18,2) DEFAULT NULL COMMENT '预算金额',
  `actual_amount`      decimal(18,2) DEFAULT NULL COMMENT '实际报销金额',
  `status`             tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id`   bigint        DEFAULT NULL COMMENT '流程实例编号',
  `remark`             varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_apply_user` (`tenant_id`, `apply_user_id`, `status`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出差申请';

DROP TABLE IF EXISTS `law_attendance`;
CREATE TABLE `law_attendance` (
  `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '考勤编号',
  `office_id`         bigint        DEFAULT NULL COMMENT '分所编号',
  `user_id`           bigint        NOT NULL COMMENT '用户编号',
  `attendance_date`   date          NOT NULL COMMENT '考勤日期',
  `sign_in_time`      datetime      DEFAULT NULL COMMENT '上班签到时间',
  `sign_out_time`     datetime      DEFAULT NULL COMMENT '下班签退时间',
  `sign_in_location`  varchar(255)  DEFAULT NULL COMMENT '签到地点',
  `sign_out_location` varchar(255)  DEFAULT NULL COMMENT '签退地点',
  `sign_in_longitude` varchar(32)   DEFAULT NULL COMMENT '签到经度',
  `sign_in_latitude`  varchar(32)   DEFAULT NULL COMMENT '签到纬度',
  `attendance_status` tinyint       DEFAULT NULL COMMENT '状态：1-正常 2-迟到 3-早退 4-缺卡 5-旷工 6-请假 7-出差 8-外勤',
  `late_minutes`      int           DEFAULT NULL COMMENT '迟到分钟数',
  `early_minutes`     int           DEFAULT NULL COMMENT '早退分钟数',
  `work_hours`        decimal(10,2) DEFAULT NULL COMMENT '工作时长（小时）',
  `remark`            varchar(500)  DEFAULT NULL COMMENT '备注/异常说明',
  `creator`           varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`           varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_user_date` (`tenant_id`, `user_id`, `attendance_date`),
  KEY `idx_tenant_office_date` (`tenant_id`, `office_id`, `attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤签到';

-- ============================================================================
-- 十、财务会计
-- ============================================================================

DROP TABLE IF EXISTS `law_fin_account`;
CREATE TABLE `law_fin_account` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '账户编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `account_no`       varchar(64)   DEFAULT NULL COMMENT '账户编码',
  `name`             varchar(128)  NOT NULL COMMENT '账户名称',
  `account_type`     tinyint       NOT NULL COMMENT '类型：1-银行 2-现金 3-支付宝 4-微信 5-当事人款项专户',
  `bank_name`        varchar(128)  DEFAULT NULL COMMENT '开户行',
  `bank_account`     varchar(64)   DEFAULT NULL COMMENT '银行账号',
  `account_holder`   varchar(64)   DEFAULT NULL COMMENT '户名',
  `initial_balance`  decimal(18,2) NOT NULL DEFAULT 0 COMMENT '期初余额',
  `balance`          decimal(18,2) NOT NULL DEFAULT 0 COMMENT '当前余额',
  `cashier_user_id`  bigint        DEFAULT NULL COMMENT '出纳用户编号',
  `default_flag`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否默认账户',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '状态',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office` (`tenant_id`, `office_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务账户（出纳）';

DROP TABLE IF EXISTS `law_fin_subject`;
CREATE TABLE `law_fin_subject` (
  `id`               bigint      NOT NULL AUTO_INCREMENT COMMENT '科目编号',
  `parent_id`        bigint      NOT NULL DEFAULT 0 COMMENT '上级科目编号',
  `code`             varchar(32) NOT NULL COMMENT '科目编码',
  `name`             varchar(128) NOT NULL COMMENT '科目名称',
  `subject_type`     tinyint     NOT NULL COMMENT '类别：1-资产 2-负债 3-权益 4-成本 5-收入 6-费用',
  `debit_direction`  bit(1)      NOT NULL DEFAULT b'1' COMMENT '余额方向：1-借方 0-贷方',
  `level`            int         NOT NULL DEFAULT 1 COMMENT '科目级次',
  `leaf_flag`        bit(1)      NOT NULL DEFAULT b'1' COMMENT '是否末级科目',
  `mnemonic_code`    varchar(32) DEFAULT NULL COMMENT '助记码',
  `sort`             int         NOT NULL DEFAULT 0 COMMENT '排序',
  `status`           tinyint     NOT NULL DEFAULT 0 COMMENT '状态',
  `creator`          varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time`      datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time`      datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_code` (`tenant_id`, `code`),
  KEY `idx_tenant_parent` (`tenant_id`, `parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计科目（全所统一，不做分所隔离）';

DROP TABLE IF EXISTS `law_fin_voucher`;
CREATE TABLE `law_fin_voucher` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '凭证编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `period`             varchar(16)   NOT NULL COMMENT '会计期间 yyyy-MM',
  `voucher_word`       varchar(16)   NOT NULL DEFAULT '记' COMMENT '凭证字',
  `voucher_no`         int           NOT NULL COMMENT '凭证号',
  `voucher_date`       date          DEFAULT NULL COMMENT '记账日期',
  `summary`            varchar(500)  DEFAULT NULL COMMENT '摘要',
  `debit_total`        decimal(18,2) NOT NULL DEFAULT 0 COMMENT '借方合计',
  `credit_total`       decimal(18,2) NOT NULL DEFAULT 0 COMMENT '贷方合计',
  `attachment_count`   int           DEFAULT NULL COMMENT '附单据数',
  `source_type`        tinyint       DEFAULT NULL COMMENT '来源：1-手工 2-报销单 3-收款单 4-付款单 5-结算单',
  `source_id`          bigint        DEFAULT NULL COMMENT '来源单据编号',
  `maker_user_id`      bigint        DEFAULT NULL COMMENT '制单人用户编号',
  `auditor_user_id`    bigint        DEFAULT NULL COMMENT '审核人用户编号',
  `audit_time`         datetime      DEFAULT NULL COMMENT '审核时间',
  `poster_user_id`     bigint        DEFAULT NULL COMMENT '记账人用户编号',
  `post_time`          datetime      DEFAULT NULL COMMENT '记账时间',
  `status`             tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-暂存 1-已审核 2-已入账 3-已红冲',
  `reverse_voucher_id` bigint        DEFAULT NULL COMMENT '红冲的原凭证编号',
  `remark`             varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_period` (`tenant_id`, `period`, `voucher_word`, `voucher_no`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计凭证';

DROP TABLE IF EXISTS `law_fin_voucher_entry`;
CREATE TABLE `law_fin_voucher_entry` (
  `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '分录编号',
  `voucher_id`      bigint        NOT NULL COMMENT '凭证编号',
  `line_no`         int           NOT NULL COMMENT '行号',
  `summary`         varchar(500)  DEFAULT NULL COMMENT '摘要',
  `subject_id`      bigint        DEFAULT NULL COMMENT '会计科目编号',
  `subject_code`    varchar(32)   DEFAULT NULL COMMENT '科目编码（快照）',
  `subject_name`    varchar(128)  DEFAULT NULL COMMENT '科目名称（快照）',
  `debit_amount`    decimal(18,2) DEFAULT NULL COMMENT '借方金额',
  `credit_amount`   decimal(18,2) DEFAULT NULL COMMENT '贷方金额',
  `case_id`         bigint        DEFAULT NULL COMMENT '辅助核算：案件',
  `client_id`       bigint        DEFAULT NULL COMMENT '辅助核算：客户',
  `user_id`         bigint        DEFAULT NULL COMMENT '辅助核算：人员',
  `entry_office_id` bigint        DEFAULT NULL COMMENT '辅助核算：分所（分所损益核算）',
  `creator`         varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`       bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_voucher` (`voucher_id`, `line_no`),
  KEY `idx_subject` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计凭证分录';

DROP TABLE IF EXISTS `law_fin_receipt`;
CREATE TABLE `law_fin_receipt` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '收款单编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `receipt_no`       varchar(64)   DEFAULT NULL COMMENT '单号',
  `bill_type`        tinyint       DEFAULT NULL COMMENT '业务类型',
  `case_id`          bigint        DEFAULT NULL COMMENT '关联案件编号',
  `client_id`        bigint        DEFAULT NULL COMMENT '关联客户编号',
  `payer_name`       varchar(128)  DEFAULT NULL COMMENT '付款方名称',
  `account_id`       bigint        DEFAULT NULL COMMENT '收款账户编号',
  `amount`           decimal(18,2) NOT NULL DEFAULT 0 COMMENT '收款金额',
  `receipt_date`     date          DEFAULT NULL COMMENT '收款日期',
  `pay_method`       tinyint       DEFAULT NULL COMMENT '收款方式',
  `trade_no`         varchar(128)  DEFAULT NULL COMMENT '银行流水号',
  `invoiced`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已开票',
  `invoice_id`       bigint        DEFAULT NULL COMMENT '发票编号',
  `operator_user_id` bigint        DEFAULT NULL COMMENT '经办人用户编号',
  `voucher_id`       bigint        DEFAULT NULL COMMENT '凭证编号',
  `attachments`      varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `summary`          varchar(500)  DEFAULT NULL COMMENT '摘要',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_date` (`tenant_id`, `office_id`, `receipt_date`),
  KEY `idx_case` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收款单';

DROP TABLE IF EXISTS `law_fin_payment`;
CREATE TABLE `law_fin_payment` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '付款单编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `payment_no`       varchar(64)   DEFAULT NULL COMMENT '单号',
  `bill_type`        tinyint       DEFAULT NULL COMMENT '业务类型',
  `source_type`      tinyint       DEFAULT NULL COMMENT '来源：1-手工 2-报销单 3-结算单',
  `source_id`        bigint        DEFAULT NULL COMMENT '来源单据编号',
  `case_id`          bigint        DEFAULT NULL COMMENT '关联案件编号',
  `payee_name`       varchar(128)  DEFAULT NULL COMMENT '收款方名称',
  `payee_account`    varchar(64)   DEFAULT NULL COMMENT '收款方账号',
  `payee_bank`       varchar(128)  DEFAULT NULL COMMENT '收款方开户行',
  `account_id`       bigint        DEFAULT NULL COMMENT '付款账户编号',
  `amount`           decimal(18,2) NOT NULL DEFAULT 0 COMMENT '付款金额',
  `payment_date`     date          DEFAULT NULL COMMENT '付款日期',
  `pay_method`       tinyint       DEFAULT NULL COMMENT '付款方式',
  `trade_no`         varchar(128)  DEFAULT NULL COMMENT '银行流水号',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id` bigint        DEFAULT NULL COMMENT '流程实例编号',
  `paid`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已付款',
  `cashier_user_id`  bigint        DEFAULT NULL COMMENT '出纳用户编号',
  `voucher_id`       bigint        DEFAULT NULL COMMENT '凭证编号',
  `attachments`      varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `summary`          varchar(500)  DEFAULT NULL COMMENT '摘要',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_date` (`tenant_id`, `office_id`, `payment_date`),
  KEY `idx_source` (`source_type`, `source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款单';

DROP TABLE IF EXISTS `law_fin_invoice`;
CREATE TABLE `law_fin_invoice` (
  `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '发票编号',
  `office_id`        bigint        DEFAULT NULL COMMENT '分所编号',
  `apply_no`         varchar(64)   DEFAULT NULL COMMENT '申请单号',
  `case_id`          bigint        DEFAULT NULL COMMENT '关联案件编号',
  `client_id`        bigint        DEFAULT NULL COMMENT '关联客户编号',
  `receipt_id`       bigint        DEFAULT NULL COMMENT '关联收款单编号',
  `invoice_type`     tinyint       DEFAULT NULL COMMENT '发票类型：1-增普 2-增专 3-电子普票',
  `title`            varchar(255)  DEFAULT NULL COMMENT '发票抬头',
  `tax_no`           varchar(64)   DEFAULT NULL COMMENT '纳税人识别号',
  `bank_info`        varchar(255)  DEFAULT NULL COMMENT '开户行及账号',
  `address_phone`    varchar(255)  DEFAULT NULL COMMENT '地址电话',
  `item_name`        varchar(255)  DEFAULT NULL COMMENT '开票项目',
  `amount`           decimal(18,2) NOT NULL DEFAULT 0 COMMENT '价税合计金额',
  `tax_rate`         decimal(10,2) DEFAULT NULL COMMENT '税率（%）',
  `tax_amount`       decimal(18,2) DEFAULT NULL COMMENT '税额',
  `invoice_no`       varchar(64)   DEFAULT NULL COMMENT '发票号码',
  `invoice_code`     varchar(64)   DEFAULT NULL COMMENT '发票代码',
  `invoice_date`     date          DEFAULT NULL COMMENT '开票日期',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id` bigint        DEFAULT NULL COMMENT '流程实例编号',
  `invoice_status`   tinyint       NOT NULL DEFAULT 0 COMMENT '开票状态：0-待开 1-已开 2-已作废 3-已红冲',
  `apply_user_id`    bigint        DEFAULT NULL COMMENT '申请人用户编号',
  `file_url`         varchar(1024) DEFAULT NULL COMMENT '发票文件 URL',
  `remark`           varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`          varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`          varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`        bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_status` (`tenant_id`, `office_id`, `invoice_status`),
  KEY `idx_case` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票';

DROP TABLE IF EXISTS `law_fin_settlement`;
CREATE TABLE `law_fin_settlement` (
  `id`                   bigint        NOT NULL AUTO_INCREMENT COMMENT '结算单编号',
  `office_id`            bigint        DEFAULT NULL COMMENT '分所编号',
  `settlement_no`        varchar(64)   DEFAULT NULL COMMENT '单号',
  `period`               varchar(16)   DEFAULT NULL COMMENT '结算期间 yyyy-MM',
  `case_id`              bigint        DEFAULT NULL COMMENT '关联案件编号',
  `lawyer_user_id`       bigint        DEFAULT NULL COMMENT '结算律师用户编号',
  `received_amount`      decimal(18,2) NOT NULL DEFAULT 0 COMMENT '案件已收总金额（结算基数）',
  `cost_amount`          decimal(18,2) NOT NULL DEFAULT 0 COMMENT '案件成本',
  `tax_amount`           decimal(18,2) NOT NULL DEFAULT 0 COMMENT '税费',
  `distributable_amount` decimal(18,2) NOT NULL DEFAULT 0 COMMENT '可分配金额',
  `firm_ratio`           decimal(10,2) DEFAULT NULL COMMENT '律所留存比例（%）',
  `firm_amount`          decimal(18,2) DEFAULT NULL COMMENT '律所留存金额',
  `office_ratio`         decimal(10,2) DEFAULT NULL COMMENT '分所留成比例（%）',
  `office_amount`        decimal(18,2) DEFAULT NULL COMMENT '分所留成金额',
  `source_ratio`         decimal(10,2) DEFAULT NULL COMMENT '案源提成比例（%）',
  `source_amount`        decimal(18,2) DEFAULT NULL COMMENT '案源提成金额',
  `source_user_id`       bigint        DEFAULT NULL COMMENT '案源律师用户编号',
  `lawyer_ratio`         decimal(10,2) DEFAULT NULL COMMENT '办案提成比例（%）',
  `lawyer_amount`        decimal(18,2) DEFAULT NULL COMMENT '办案提成金额',
  `team_detail`          text          COMMENT '团队分配明细（JSON）',
  `status`               tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
  `flow_instance_id`     bigint        DEFAULT NULL COMMENT '流程实例编号',
  `paid`                 bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已发放',
  `payment_id`           bigint        DEFAULT NULL COMMENT '付款单编号',
  `remark`               varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`              varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`              varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`              bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`            bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_period` (`tenant_id`, `period`),
  KEY `idx_case_period` (`case_id`, `period`),
  KEY `idx_tenant_lawyer` (`tenant_id`, `lawyer_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律师提成结算单';

-- ============================================================================
-- 十一、通知与会议
-- ============================================================================

DROP TABLE IF EXISTS `law_notice`;
CREATE TABLE `law_notice` (
  `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '通知编号',
  `title`             varchar(255)  NOT NULL COMMENT '标题',
  `notice_type`       tinyint       DEFAULT NULL COMMENT '通知类型',
  `content`           longtext      COMMENT '正文（HTML）',
  `summary`           varchar(1000) DEFAULT NULL COMMENT '摘要',
  `scope`             tinyint       NOT NULL DEFAULT 1 COMMENT '发布范围：1-全所 2-指定分所 3-部门 4-人员 5-角色',
  `office_ids`        varchar(512)  DEFAULT NULL COMMENT '发布的分所编号数组',
  `dept_ids`          varchar(512)  DEFAULT NULL COMMENT '发布的部门编号数组',
  `user_ids`          varchar(2000) DEFAULT NULL COMMENT '发布的用户编号数组',
  `role_ids`          varchar(512)  DEFAULT NULL COMMENT '发布的角色编号数组',
  `publish_office_id` bigint        DEFAULT NULL COMMENT '发布分所编号',
  `publish_user_id`   bigint        DEFAULT NULL COMMENT '发布人用户编号',
  `publish_time`      datetime      DEFAULT NULL COMMENT '发布时间',
  `top_flag`          bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否置顶',
  `need_receipt`      bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否需要已读回执',
  `push_message`      bit(1)        NOT NULL DEFAULT b'1' COMMENT '是否推送站内信',
  `total_count`       int           NOT NULL DEFAULT 0 COMMENT '应读人数',
  `read_count`        int           NOT NULL DEFAULT 0 COMMENT '已读人数',
  `attachments`       varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `start_time`        datetime      DEFAULT NULL COMMENT '生效开始时间',
  `end_time`          datetime      DEFAULT NULL COMMENT '生效结束时间',
  `status`            tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-已发布 2-已撤回',
  `creator`           varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`           varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_status` (`tenant_id`, `status`, `top_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所通知公告';

DROP TABLE IF EXISTS `law_notice_read`;
CREATE TABLE `law_notice_read` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
  `notice_id`       bigint       NOT NULL COMMENT '通知编号',
  `user_id`         bigint       NOT NULL COMMENT '用户编号',
  `user_office_id`  bigint       DEFAULT NULL COMMENT '用户所属分所编号',
  `read_status`     bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否已读',
  `read_time`       datetime     DEFAULT NULL COMMENT '阅读时间',
  `receipt_content` varchar(500) DEFAULT NULL COMMENT '回执内容',
  `creator`         varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_notice_user` (`notice_id`, `user_id`),
  KEY `idx_tenant_user_read` (`tenant_id`, `user_id`, `read_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读回执';

DROP TABLE IF EXISTS `law_meeting`;
CREATE TABLE `law_meeting` (
  `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '会议编号',
  `office_id`          bigint        DEFAULT NULL COMMENT '分所编号',
  `title`              varchar(255)  NOT NULL COMMENT '会议主题',
  `meeting_type`       tinyint       DEFAULT NULL COMMENT '会议类型',
  `agenda`             text          COMMENT '会议议题/议程',
  `location`           varchar(255)  DEFAULT NULL COMMENT '会议地点',
  `online`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否线上会议',
  `online_url`         varchar(512)  DEFAULT NULL COMMENT '线上会议链接',
  `start_time`         datetime      DEFAULT NULL COMMENT '开始时间',
  `end_time`           datetime      DEFAULT NULL COMMENT '结束时间',
  `host_user_id`       bigint        DEFAULT NULL COMMENT '主持人用户编号',
  `recorder_user_id`   bigint        DEFAULT NULL COMMENT '记录人用户编号',
  `organizer_user_id`  bigint        DEFAULT NULL COMMENT '组织者用户编号',
  `attendee_scope`     tinyint       NOT NULL DEFAULT 3 COMMENT '参会范围：1-全所 2-本分所 3-指定人员',
  `total_count`        int           NOT NULL DEFAULT 0 COMMENT '应到人数',
  `sign_count`         int           NOT NULL DEFAULT 0 COMMENT '实到人数',
  `leave_count`        int           NOT NULL DEFAULT 0 COMMENT '请假人数',
  `need_sign`          bit(1)        NOT NULL DEFAULT b'1' COMMENT '是否需要签到',
  `sign_type`          tinyint       DEFAULT NULL COMMENT '签到方式：1-手动 2-二维码 3-定位',
  `sign_code`          varchar(128)  DEFAULT NULL COMMENT '签到二维码内容/口令',
  `sign_start_time`    datetime      DEFAULT NULL COMMENT '签到开始时间',
  `sign_end_time`      datetime      DEFAULT NULL COMMENT '签到结束时间',
  `minutes`            longtext      COMMENT '会议纪要（HTML）',
  `minutes_time`       datetime      DEFAULT NULL COMMENT '纪要发布时间',
  `attachments`        varchar(2000) DEFAULT NULL COMMENT '附件 URL',
  `status`             tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-已发布 2-签到中 3-进行中 4-已结束 5-已取消',
  `remark`             varchar(500)  DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)   DEFAULT '' COMMENT '创建者',
  `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)   DEFAULT '' COMMENT '更新者',
  `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_office_start` (`tenant_id`, `office_id`, `start_time`),
  KEY `idx_tenant_status` (`tenant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='律所会议';

DROP TABLE IF EXISTS `law_meeting_attendee`;
CREATE TABLE `law_meeting_attendee` (
  `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
  `meeting_id`     bigint       NOT NULL COMMENT '会议编号',
  `user_id`        bigint       NOT NULL COMMENT '参会人用户编号',
  `user_office_id` bigint       DEFAULT NULL COMMENT '参会人所属分所编号',
  `attendee_role`  tinyint      DEFAULT NULL COMMENT '参会角色：1-普通 2-主持 3-记录 4-列席',
  `required`       bit(1)       NOT NULL DEFAULT b'1' COMMENT '是否必须参加',
  `attend_status`  tinyint      NOT NULL DEFAULT 0 COMMENT '出席状态：0-未响应 1-已确认 2-已请假 3-已签到 4-缺席',
  `sign_time`      datetime     DEFAULT NULL COMMENT '签到时间',
  `sign_type`      tinyint      DEFAULT NULL COMMENT '签到方式',
  `sign_location`  varchar(255) DEFAULT NULL COMMENT '签到地点',
  `sign_ip`        varchar(64)  DEFAULT NULL COMMENT '签到 IP',
  `leave_reason`   varchar(500) DEFAULT NULL COMMENT '请假原因',
  `remark`         varchar(500) DEFAULT NULL COMMENT '备注',
  `creator`        varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`        varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`      bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_meeting_user` (`meeting_id`, `user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议参会人与签到';

-- 建表脚本结束
