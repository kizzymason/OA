-- ----------------------------------------------------------------------------
-- 律师事务所 OA 管理系统 —— 菜单权限、字典、利冲规则初始化
--
-- 菜单编号使用 7000 ~ 7999 段，避免与脚手架自带菜单冲突。
-- 执行前请先执行 law-oa.sql 完成建表。
-- ----------------------------------------------------------------------------

DELETE FROM `system_menu` WHERE `id` BETWEEN 7000 AND 7999;

-- ============================== 一级目录 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7000,'律所管理','',1,80,0,'/law','ep:office-building','',NULL,0,b'1',b'1',b'1'),
(7010,'案件中心','',1,10,7000,'case','ep:folder-opened','',NULL,0,b'1',b'1',b'1'),
(7030,'客户管理','',1,20,7000,'client','ep:user','',NULL,0,b'1',b'1',b'1'),
(7040,'卷宗知识库','',1,30,7000,'doc','ep:document','',NULL,0,b'1',b'1',b'1'),
(7050,'审批中心','',1,40,7000,'flow','ep:finished','',NULL,0,b'1',b'1',b'1'),
(7060,'用章管理','',1,50,7000,'seal','ep:stamp','',NULL,0,b'1',b'1',b'1'),
(7070,'行政管理','',1,60,7000,'admin','ep:suitcase','',NULL,0,b'1',b'1',b'1'),
(7080,'财务管理','',1,70,7000,'finance','ep:money','',NULL,0,b'1',b'1',b'1'),
(7090,'通知会议','',1,80,7000,'notice','ep:bell','',NULL,0,b'1',b'1',b'1'),
(7100,'律所设置','',1,90,7000,'setting','ep:setting','',NULL,0,b'1',b'1',b'1');

-- ============================== 管理驾驶舱 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7001,'管理驾驶舱','',2,1,7000,'dashboard','ep:data-analysis','law/dashboard/index','LawDashboard',0,b'1',b'1',b'1'),
(7002,'驾驶舱查询','law:dashboard:query',3,1,7001,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 案件中心 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7011,'案件登记与利冲','',2,1,7010,'conflict-check','ep:warning','law/conflict/index','LawConflictCheck',0,b'1',b'1',b'1'),
(7012,'利冲查询','law:conflict-check:query',3,1,7011,'','','',NULL,0,b'1',b'1',b'1'),
(7013,'利冲创建','law:conflict-check:create',3,2,7011,'','','',NULL,0,b'1',b'1',b'1'),
(7014,'利冲修改','law:conflict-check:update',3,3,7011,'','','',NULL,0,b'1',b'1',b'1'),
(7015,'利冲删除','law:conflict-check:delete',3,4,7011,'','','',NULL,0,b'1',b'1',b'1'),
(7016,'利冲审定','law:conflict-check:audit',3,5,7011,'','','',NULL,0,b'1',b'1',b'1'),
(7017,'案件管理','',2,2,7010,'case','ep:folder','law/case/index','LawCase',0,b'1',b'1',b'1'),
(7018,'案件查询','law:case:query',3,1,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7019,'案件创建','law:case:create',3,2,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7020,'案件修改','law:case:update',3,3,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7021,'案件删除','law:case:delete',3,4,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7022,'案件结案','law:case:close',3,5,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7023,'案件归档','law:case:archive',3,6,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7024,'案件导出','law:case:export',3,7,7017,'','','',NULL,0,b'1',b'1',b'1'),
(7025,'案件日程','',2,3,7010,'schedule','ep:calendar','law/case/schedule','LawCaseSchedule',0,b'1',b'1',b'1'),
(7026,'案件任务','',2,4,7010,'task','ep:list','law/case/task','LawCaseTask',0,b'1',b'1',b'1'),
(7027,'利冲规则配置','',2,5,7010,'conflict-rule','ep:set-up','law/conflict/rule','LawConflictRule',0,b'1',b'1',b'1'),
(7028,'规则查询','law:conflict-rule:query',3,1,7027,'','','',NULL,0,b'1',b'1',b'1'),
(7029,'规则配置','law:conflict-rule:update',3,2,7027,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7110,'规则创建','law:conflict-rule:create',3,3,7027,'','','',NULL,0,b'1',b'1',b'1'),
(7111,'规则删除','law:conflict-rule:delete',3,4,7027,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 客户管理 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7031,'客户档案','',2,1,7030,'client','ep:avatar','law/client/index','LawClient',0,b'1',b'1',b'1'),
(7032,'客户查询','law:client:query',3,1,7031,'','','',NULL,0,b'1',b'1',b'1'),
(7033,'客户创建','law:client:create',3,2,7031,'','','',NULL,0,b'1',b'1',b'1'),
(7034,'客户修改','law:client:update',3,3,7031,'','','',NULL,0,b'1',b'1',b'1'),
(7035,'客户删除','law:client:delete',3,4,7031,'','','',NULL,0,b'1',b'1',b'1'),
(7036,'客户导出','law:client:export',3,5,7031,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 卷宗与知识库 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7041,'卷宗文档','',2,1,7040,'doc','ep:files','law/doc/index','LawDoc',0,b'1',b'1',b'1'),
(7042,'文档查询','law:doc:query',3,1,7041,'','','',NULL,0,b'1',b'1',b'1'),
(7043,'文档上传','law:doc:create',3,2,7041,'','','',NULL,0,b'1',b'1',b'1'),
(7044,'文档修改','law:doc:update',3,3,7041,'','','',NULL,0,b'1',b'1',b'1'),
(7045,'文档删除','law:doc:delete',3,4,7041,'','','',NULL,0,b'1',b'1',b'1'),
(7046,'文档授权','law:doc:share',3,5,7041,'','','',NULL,0,b'1',b'1',b'1'),
(7047,'律所知识库','',2,2,7040,'knowledge','ep:reading','law/knowledge/index','LawKnowledge',0,b'1',b'1',b'1'),
(7048,'知识库查询','law:knowledge:query',3,1,7047,'','','',NULL,0,b'1',b'1',b'1'),
(7049,'知识库创建','law:knowledge:create',3,2,7047,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7112,'知识库修改','law:knowledge:update',3,3,7047,'','','',NULL,0,b'1',b'1',b'1'),
(7113,'知识库删除','law:knowledge:delete',3,4,7047,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 审批中心 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7051,'我的待办','',2,1,7050,'todo','ep:bell-filled','law/flow/todo','LawFlowTodo',0,b'1',b'1',b'1'),
(7052,'我的已办','',2,2,7050,'done','ep:select','law/flow/done','LawFlowDone',0,b'1',b'1',b'1'),
(7053,'我发起的','',2,3,7050,'my-apply','ep:promotion','law/flow/myApply','LawFlowMyApply',0,b'1',b'1',b'1'),
(7054,'费用报销','',2,4,7050,'expense','ep:wallet','law/expense/index','LawExpense',0,b'1',b'1',b'1'),
(7055,'报销查询','law:expense:query',3,1,7054,'','','',NULL,0,b'1',b'1',b'1'),
(7056,'报销创建','law:expense:create',3,2,7054,'','','',NULL,0,b'1',b'1',b'1'),
(7057,'报销修改','law:expense:update',3,3,7054,'','','',NULL,0,b'1',b'1',b'1'),
(7058,'报销删除','law:expense:delete',3,4,7054,'','','',NULL,0,b'1',b'1',b'1'),
(7059,'报销付款','law:expense:pay',3,5,7054,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7114,'报销导出','law:expense:export',3,6,7054,'','','',NULL,0,b'1',b'1',b'1'),
(7115,'流程设计','',2,9,7050,'flow-definition','ep:share','law/flow/definition','LawFlowDefinition',0,b'1',b'1',b'1'),
(7116,'流程查询','law:flow-definition:query',3,1,7115,'','','',NULL,0,b'1',b'1',b'1'),
(7117,'流程创建','law:flow-definition:create',3,2,7115,'','','',NULL,0,b'1',b'1',b'1'),
(7118,'流程修改','law:flow-definition:update',3,3,7115,'','','',NULL,0,b'1',b'1',b'1'),
(7119,'流程删除','law:flow-definition:delete',3,4,7115,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 用章管理 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7061,'印章台账','',2,1,7060,'seal','ep:postcard','law/seal/index','LawSeal',0,b'1',b'1',b'1'),
(7062,'印章查询','law:seal:query',3,1,7061,'','','',NULL,0,b'1',b'1',b'1'),
(7063,'印章创建','law:seal:create',3,2,7061,'','','',NULL,0,b'1',b'1',b'1'),
(7064,'印章修改','law:seal:update',3,3,7061,'','','',NULL,0,b'1',b'1',b'1'),
(7065,'印章删除','law:seal:delete',3,4,7061,'','','',NULL,0,b'1',b'1',b'1'),
(7066,'用章申请','',2,2,7060,'seal-apply','ep:document-checked','law/seal/apply','LawSealApply',0,b'1',b'1',b'1'),
(7067,'用章查询','law:seal-apply:query',3,1,7066,'','','',NULL,0,b'1',b'1',b'1'),
(7068,'用章申请','law:seal-apply:create',3,2,7066,'','','',NULL,0,b'1',b'1',b'1'),
(7069,'用章修改','law:seal-apply:update',3,3,7066,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7120,'用章删除','law:seal-apply:delete',3,4,7066,'','','',NULL,0,b'1',b'1',b'1'),
(7121,'执行盖章','law:seal-apply:stamp',3,5,7066,'','','',NULL,0,b'1',b'1',b'1'),
(7122,'用印台账','',2,3,7060,'seal-usage','ep:tickets','law/seal/usage','LawSealUsage',0,b'1',b'1',b'1');

-- ============================== 行政管理 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7071,'人事档案','',2,1,7070,'staff','ep:user-filled','law/staff/index','LawStaff',0,b'1',b'1',b'1'),
(7072,'档案查询','law:staff:query',3,1,7071,'','','',NULL,0,b'1',b'1',b'1'),
(7073,'档案创建','law:staff:create',3,2,7071,'','','',NULL,0,b'1',b'1',b'1'),
(7074,'档案修改','law:staff:update',3,3,7071,'','','',NULL,0,b'1',b'1',b'1'),
(7075,'档案删除','law:staff:delete',3,4,7071,'','','',NULL,0,b'1',b'1',b'1'),
(7076,'档案导出','law:staff:export',3,5,7071,'','','',NULL,0,b'1',b'1',b'1'),
(7077,'请假管理','',2,2,7070,'leave','ep:sunny','law/admin/leave','LawLeave',0,b'1',b'1',b'1'),
(7078,'请假查询','law:leave:query',3,1,7077,'','','',NULL,0,b'1',b'1',b'1'),
(7079,'请假申请','law:leave:create',3,2,7077,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7123,'请假修改','law:leave:update',3,3,7077,'','','',NULL,0,b'1',b'1',b'1'),
(7124,'请假删除','law:leave:delete',3,4,7077,'','','',NULL,0,b'1',b'1',b'1'),
(7125,'出差管理','',2,3,7070,'travel','ep:place','law/admin/travel','LawTravel',0,b'1',b'1',b'1'),
(7126,'出差查询','law:travel:query',3,1,7125,'','','',NULL,0,b'1',b'1',b'1'),
(7127,'出差申请','law:travel:create',3,2,7125,'','','',NULL,0,b'1',b'1',b'1'),
(7128,'出差修改','law:travel:update',3,3,7125,'','','',NULL,0,b'1',b'1',b'1'),
(7129,'出差删除','law:travel:delete',3,4,7125,'','','',NULL,0,b'1',b'1',b'1'),
(7130,'考勤签到','',2,4,7070,'attendance','ep:clock','law/admin/attendance','LawAttendance',0,b'1',b'1',b'1'),
(7131,'考勤查询','law:attendance:query',3,1,7130,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 财务管理 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7081,'财务账户','',2,1,7080,'account','ep:credit-card','law/finance/account','LawFinAccount',0,b'1',b'1',b'1'),
(7082,'账户查询','law:fin-account:query',3,1,7081,'','','',NULL,0,b'1',b'1',b'1'),
(7083,'账户创建','law:fin-account:create',3,2,7081,'','','',NULL,0,b'1',b'1',b'1'),
(7084,'账户修改','law:fin-account:update',3,3,7081,'','','',NULL,0,b'1',b'1',b'1'),
(7085,'账户删除','law:fin-account:delete',3,4,7081,'','','',NULL,0,b'1',b'1',b'1'),
(7086,'收款管理','',2,2,7080,'receipt','ep:sold-out','law/finance/receipt','LawFinReceipt',0,b'1',b'1',b'1'),
(7087,'收款查询','law:fin-receipt:query',3,1,7086,'','','',NULL,0,b'1',b'1',b'1'),
(7088,'收款创建','law:fin-receipt:create',3,2,7086,'','','',NULL,0,b'1',b'1',b'1'),
(7089,'收款删除','law:fin-receipt:delete',3,3,7086,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7132,'付款管理','',2,3,7080,'payment','ep:sell','law/finance/payment','LawFinPayment',0,b'1',b'1',b'1'),
(7133,'付款查询','law:fin-payment:query',3,1,7132,'','','',NULL,0,b'1',b'1',b'1'),
(7134,'付款创建','law:fin-payment:create',3,2,7132,'','','',NULL,0,b'1',b'1',b'1'),
(7135,'付款修改','law:fin-payment:update',3,3,7132,'','','',NULL,0,b'1',b'1',b'1'),
(7136,'付款删除','law:fin-payment:delete',3,4,7132,'','','',NULL,0,b'1',b'1',b'1'),
(7137,'出纳付款','law:fin-payment:confirm',3,5,7132,'','','',NULL,0,b'1',b'1',b'1'),
(7138,'会计科目','',2,4,7080,'subject','ep:collection','law/finance/subject','LawFinSubject',0,b'1',b'1',b'1'),
(7139,'科目查询','law:fin-subject:query',3,1,7138,'','','',NULL,0,b'1',b'1',b'1'),
(7140,'科目创建','law:fin-subject:create',3,2,7138,'','','',NULL,0,b'1',b'1',b'1'),
(7141,'科目修改','law:fin-subject:update',3,3,7138,'','','',NULL,0,b'1',b'1',b'1'),
(7142,'科目删除','law:fin-subject:delete',3,4,7138,'','','',NULL,0,b'1',b'1',b'1'),
(7143,'会计凭证','',2,5,7080,'voucher','ep:notebook','law/finance/voucher','LawFinVoucher',0,b'1',b'1',b'1'),
(7144,'凭证查询','law:fin-voucher:query',3,1,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7145,'凭证制单','law:fin-voucher:create',3,2,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7146,'凭证修改','law:fin-voucher:update',3,3,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7147,'凭证删除','law:fin-voucher:delete',3,4,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7148,'凭证审核','law:fin-voucher:audit',3,5,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7149,'凭证记账','law:fin-voucher:post',3,6,7143,'','','',NULL,0,b'1',b'1',b'1'),
(7150,'开票管理','',2,6,7080,'invoice','ep:ticket','law/finance/invoice','LawFinInvoice',0,b'1',b'1',b'1'),
(7151,'开票查询','law:fin-invoice:query',3,1,7150,'','','',NULL,0,b'1',b'1',b'1'),
(7152,'开票申请','law:fin-invoice:create',3,2,7150,'','','',NULL,0,b'1',b'1',b'1'),
(7153,'开票修改','law:fin-invoice:update',3,3,7150,'','','',NULL,0,b'1',b'1',b'1'),
(7154,'开票删除','law:fin-invoice:delete',3,4,7150,'','','',NULL,0,b'1',b'1',b'1'),
(7155,'发票登记','law:fin-invoice:issue',3,5,7150,'','','',NULL,0,b'1',b'1',b'1'),
(7156,'提成结算','',2,7,7080,'settlement','ep:coin','law/finance/settlement','LawFinSettlement',0,b'1',b'1',b'1'),
(7157,'结算查询','law:fin-settlement:query',3,1,7156,'','','',NULL,0,b'1',b'1',b'1'),
(7158,'结算创建','law:fin-settlement:create',3,2,7156,'','','',NULL,0,b'1',b'1',b'1'),
(7159,'结算修改','law:fin-settlement:update',3,3,7156,'','','',NULL,0,b'1',b'1',b'1'),
(7160,'结算删除','law:fin-settlement:delete',3,4,7156,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 通知与会议 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7091,'通知公告','',2,1,7090,'notice','ep:message-box','law/notice/index','LawNotice',0,b'1',b'1',b'1'),
(7092,'通知查询','law:notice:query',3,1,7091,'','','',NULL,0,b'1',b'1',b'1'),
(7093,'通知创建','law:notice:create',3,2,7091,'','','',NULL,0,b'1',b'1',b'1'),
(7094,'通知修改','law:notice:update',3,3,7091,'','','',NULL,0,b'1',b'1',b'1'),
(7095,'通知删除','law:notice:delete',3,4,7091,'','','',NULL,0,b'1',b'1',b'1'),
(7096,'通知发布','law:notice:publish',3,5,7091,'','','',NULL,0,b'1',b'1',b'1'),
(7097,'会议管理','',2,2,7090,'meeting','ep:chat-line-square','law/notice/meeting','LawMeeting',0,b'1',b'1',b'1'),
(7098,'会议创建','law:meeting:create',3,1,7097,'','','',NULL,0,b'1',b'1',b'1'),
(7099,'会议修改','law:meeting:update',3,2,7097,'','','',NULL,0,b'1',b'1',b'1');

INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7161,'会议删除','law:meeting:delete',3,3,7097,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 律所设置 ==============================
INSERT INTO `system_menu`(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`) VALUES
(7101,'总分所架构','',2,1,7100,'office','ep:office-building','law/office/index','LawOffice',0,b'1',b'1',b'1'),
(7102,'分所查询','law:office:query',3,1,7101,'','','',NULL,0,b'1',b'1',b'1'),
(7103,'分所创建','law:office:create',3,2,7101,'','','',NULL,0,b'1',b'1',b'1'),
(7104,'分所修改','law:office:update',3,3,7101,'','','',NULL,0,b'1',b'1',b'1'),
(7105,'分所删除','law:office:delete',3,4,7101,'','','',NULL,0,b'1',b'1',b'1');

-- ============================== 字典类型 ==============================
DELETE FROM `system_dict_type` WHERE `type` LIKE 'law\_%';
INSERT INTO `system_dict_type`(`name`,`type`,`status`,`remark`) VALUES
('律所-分所类型','law_office_type',0,'总所/分所/办公室'),
('律所-案件类型','law_case_type',0,NULL),
('律所-案件状态','law_case_status',0,NULL),
('律所-案源来源','law_case_source',0,NULL),
('律所-办案角色','law_case_member_role',0,NULL),
('律所-收费方式','law_charge_type',0,NULL),
('律所-当事人角色','law_party_role',0,'利益冲突检索的基础维度'),
('律所-当事人主体类型','law_party_type',0,NULL),
('律所-利冲风险等级','law_conflict_level',0,NULL),
('律所-利冲审查结论','law_conflict_result',0,NULL),
('律所-审批状态','law_audit_status',0,NULL),
('律所-审批节点类型','law_flow_node_type',0,NULL),
('律所-审批人类型','law_flow_approver_type',0,NULL),
('律所-审批业务类型','law_flow_biz_type',0,NULL),
('律所-客户主体类型','law_client_type',0,NULL),
('律所-客户等级','law_client_level',0,NULL),
('律所-客户来源','law_client_source',0,NULL),
('律所-文档类型','law_doc_type',0,NULL),
('律所-文档密级','law_doc_secret_level',0,NULL),
('律所-印章类型','law_seal_type',0,NULL),
('律所-用章方式','law_seal_use_type',0,NULL),
('律所-报销费用类型','law_expense_type',0,NULL),
('律所-请假类型','law_leave_type',0,NULL),
('律所-人员职级','law_staff_title',0,NULL),
('律所-在职状态','law_staff_status',0,NULL),
('律所-账户类型','law_fin_account_type',0,NULL),
('律所-科目类别','law_fin_subject_type',0,NULL),
('律所-收付款单据类型','law_fin_bill_type',0,NULL),
('律所-通知类型','law_notice_type',0,NULL),
('律所-会议类型','law_meeting_type',0,NULL);

-- ============================== 字典数据 ==============================
DELETE FROM `system_dict_data` WHERE `dict_type` LIKE 'law\_%';

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'总所','1','law_office_type',0,'danger'),(2,'分所','2','law_office_type',0,'primary'),(3,'办公室/团队','3','law_office_type',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'民事诉讼','1','law_case_type',0,'primary'),(2,'刑事辩护','2','law_case_type',0,'danger'),
(3,'行政诉讼','3','law_case_type',0,'warning'),(4,'仲裁案件','4','law_case_type',0,'success'),
(5,'非诉业务','5','law_case_type',0,'info'),(6,'常年法律顾问','6','law_case_type',0,''),
(7,'执行案件','7','law_case_type',0,'info'),(8,'法律援助','8','law_case_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'登记草稿','0','law_case_status',0,'info'),(2,'利冲审查中','1','law_case_status',0,'warning'),
(3,'利冲未通过','2','law_case_status',0,'danger'),(4,'立案审批中','3','law_case_status',0,'warning'),
(5,'办理中','4','law_case_status',0,'primary'),(6,'已中止','5','law_case_status',0,'info'),
(7,'已结案','6','law_case_status',0,'success'),(8,'已归档','7','law_case_status',0,''),
(9,'已终止','8','law_case_status',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'我方当事人（委托人）','1','law_party_role',0,'primary'),(2,'对方当事人','2','law_party_role',0,'danger'),
(3,'第三人','3','law_party_role',0,'warning'),(4,'关联方','4','law_party_role',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'自然人','1','law_party_type',0,'primary'),(2,'法人/企业','2','law_party_type',0,'success'),
(3,'非法人组织','3','law_party_type',0,'info'),(4,'机关/事业单位','4','law_party_type',0,'warning');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'无冲突','0','law_conflict_level',0,'success'),(2,'低风险','1','law_conflict_level',0,'info'),
(3,'中风险','2','law_conflict_level',0,'warning'),(4,'高风险','3','law_conflict_level',0,'danger'),
(5,'禁止级','4','law_conflict_level',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'通过（无冲突）','1','law_conflict_result',0,'success'),(2,'有条件通过','2','law_conflict_result',0,'warning'),
(3,'不通过','3','law_conflict_result',0,'danger'),(4,'系统拦截','4','law_conflict_result',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'草稿','0','law_audit_status',0,'info'),(2,'审批中','1','law_audit_status',0,'warning'),
(3,'审批通过','2','law_audit_status',0,'success'),(4,'审批不通过','3','law_audit_status',0,'danger'),
(5,'已撤销','4','law_audit_status',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'单人审批','1','law_flow_node_type',0,'primary'),(2,'会签（全部通过）','2','law_flow_node_type',0,'warning'),
(3,'或签（一人通过即可）','3','law_flow_node_type',0,'success'),(4,'依次审批','4','law_flow_node_type',0,'info'),
(5,'抄送','5','law_flow_node_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'指定用户','1','law_flow_approver_type',0,''),(2,'指定角色','2','law_flow_approver_type',0,''),
(3,'指定岗位','3','law_flow_approver_type',0,''),(4,'发起人部门负责人','4','law_flow_approver_type',0,''),
(5,'发起人所属分所主任','5','law_flow_approver_type',0,''),(6,'总所主任','6','law_flow_approver_type',0,''),
(7,'发起人自选','7','law_flow_approver_type',0,''),(8,'发起人本人','8','law_flow_approver_type',0,''),
(9,'案件主办律师','9','law_flow_approver_type',0,''),(10,'印章保管人','10','law_flow_approver_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'利益冲突审查','10','law_flow_biz_type',0,''),(2,'案件立案','11','law_flow_biz_type',0,''),
(3,'案件结案','12','law_flow_biz_type',0,''),(4,'费用报销','20','law_flow_biz_type',0,''),
(5,'付款申请','21','law_flow_biz_type',0,''),(6,'开票申请','22','law_flow_biz_type',0,''),
(7,'律师提成结算','23','law_flow_biz_type',0,''),(8,'用章申请','30','law_flow_biz_type',0,''),
(9,'请假申请','40','law_flow_biz_type',0,''),(10,'出差申请','41','law_flow_biz_type',0,''),
(11,'卷宗借阅','50','law_flow_biz_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'律所公章','1','law_seal_type',0,'danger'),(2,'合同专用章','2','law_seal_type',0,'primary'),
(3,'财务专用章','3','law_seal_type',0,'warning'),(4,'发票专用章','4','law_seal_type',0,'warning'),
(5,'法定代表人章','5','law_seal_type',0,'danger'),(6,'分所章','6','law_seal_type',0,'primary'),
(7,'案件专用章','7','law_seal_type',0,'info'),(8,'律师执业章','8','law_seal_type',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'现场用印','1','law_seal_use_type',0,'primary'),(2,'在线电子盖章','2','law_seal_use_type',0,'success'),
(3,'印章外带','3','law_seal_use_type',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'差旅费','1','law_expense_type',0,''),(2,'交通费','2','law_expense_type',0,''),
(3,'住宿费','3','law_expense_type',0,''),(4,'餐饮招待费','4','law_expense_type',0,''),
(5,'诉讼费/仲裁费','5','law_expense_type',0,''),(6,'公证/鉴定费','6','law_expense_type',0,''),
(7,'复印档案调取费','7','law_expense_type',0,''),(8,'办公用品费','8','law_expense_type',0,''),
(9,'通讯费','9','law_expense_type',0,''),(10,'培训学习费','10','law_expense_type',0,''),
(99,'其他费用','99','law_expense_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'律所主任','1','law_staff_title',0,'danger'),(2,'副主任','2','law_staff_title',0,'danger'),
(3,'权益合伙人','3','law_staff_title',0,'warning'),(4,'合伙人','4','law_staff_title',0,'warning'),
(5,'顾问律师','5','law_staff_title',0,'primary'),(6,'高级律师','6','law_staff_title',0,'primary'),
(7,'执业律师','7','law_staff_title',0,'success'),(8,'实习律师','8','law_staff_title',0,'info'),
(9,'律师助理','9','law_staff_title',0,'info'),(10,'行政人员','10','law_staff_title',0,''),
(11,'财务人员','11','law_staff_title',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'试用期','1','law_staff_status',0,'warning'),(2,'正式','2','law_staff_status',0,'success'),
(3,'停薪留职','3','law_staff_status',0,'info'),(4,'已离职','4','law_staff_status',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'固定收费','1','law_charge_type',0,'primary'),(2,'计时收费','2','law_charge_type',0,'success'),
(3,'按标的比例收费','3','law_charge_type',0,'warning'),(4,'风险代理','4','law_charge_type',0,'danger'),
(5,'半风险代理','5','law_charge_type',0,'danger'),(6,'常年法律顾问','6','law_charge_type',0,'info'),
(7,'法律援助/免费','7','law_charge_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'公开（全所可见）','1','law_doc_secret_level',0,'success'),(2,'内部（本分所可见）','2','law_doc_secret_level',0,'primary'),
(3,'秘密（办案团队可见）','3','law_doc_secret_level',0,'warning'),(4,'机密（授权可见）','4','law_doc_secret_level',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'事假','1','law_leave_type',0,''),(2,'病假','2','law_leave_type',0,''),(3,'年假','3','law_leave_type',0,''),
(4,'婚假','4','law_leave_type',0,''),(5,'产假/陪产假','5','law_leave_type',0,''),(6,'调休','6','law_leave_type',0,''),
(7,'丧假','7','law_leave_type',0,'');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'银行账户','1','law_fin_account_type',0,'primary'),(2,'库存现金','2','law_fin_account_type',0,'success'),
(3,'支付宝','3','law_fin_account_type',0,'info'),(4,'微信','4','law_fin_account_type',0,'info'),
(5,'当事人款项专户','5','law_fin_account_type',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'资产','1','law_fin_subject_type',0,'primary'),(2,'负债','2','law_fin_subject_type',0,'warning'),
(3,'所有者权益','3','law_fin_subject_type',0,'info'),(4,'成本','4','law_fin_subject_type',0,'danger'),
(5,'收入','5','law_fin_subject_type',0,'success'),(6,'费用','6','law_fin_subject_type',0,'danger');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'全所大会','1','law_meeting_type',0,'danger'),(2,'合伙人会议','2','law_meeting_type',0,'warning'),
(3,'业务研讨','3','law_meeting_type',0,'primary'),(4,'案件讨论','4','law_meeting_type',0,'success'),
(5,'培训学习','5','law_meeting_type',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'行政通知','1','law_notice_type',0,'primary'),(2,'业务通知','2','law_notice_type',0,'success'),
(3,'制度发布','3','law_notice_type',0,'danger'),(4,'会议通知','4','law_notice_type',0,'warning'),
(5,'学习培训','5','law_notice_type',0,'info');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'个人客户','1','law_client_type',0,'primary'),(2,'企业客户','2','law_client_type',0,'success'),
(3,'社会组织','3','law_client_type',0,'info'),(4,'政府/事业单位','4','law_client_type',0,'warning');

INSERT INTO `system_dict_data`(`sort`,`label`,`value`,`dict_type`,`status`,`color_type`) VALUES
(1,'战略客户','1','law_client_level',0,'danger'),(2,'重要客户','2','law_client_level',0,'warning'),
(3,'普通客户','3','law_client_level',0,'primary'),(4,'潜在客户','4','law_client_level',0,'info'),
(9,'黑名单','9','law_client_level',0,'danger');

-- ============================================================================
-- 利益冲突规则初始化（tenant_id 请按实际租户调整，默认 1）
--
-- 风险等级：0-无 1-低 2-中 3-高 4-禁止
-- 律所可按本所《利益冲突审查管理办法》调整等级与拦截策略
-- ============================================================================
DELETE FROM `law_conflict_rule` WHERE `tenant_id` = 1;
INSERT INTO `law_conflict_rule`
(`rule_type`,`name`,`description`,`risk_level`,`blocking`,`allow_exempt`,`scan_months`,`include_closed`,`min_name_length`,`status`,`sort`,`tenant_id`) VALUES
(1,'我方当事人曾是本所案件的对方当事人','本次委托人曾在本所其他案件中处于对方当事人地位，属典型利益冲突，依据《律师执业行为规范》不得代理',4,b'1',b'0',NULL,b'1',2,0,1,1),
(2,'对方当事人是本所现有或历史委托人','不得代理与本所现有客户对抗的案件，须经客户书面同意方可考虑',4,b'1',b'0',NULL,b'1',2,0,2,1),
(3,'对方当事人在本所其他案件中同为对方当事人','通常不构成冲突，仅作提示，便于承办律师了解该主体的涉诉情况',1,b'0',b'1',NULL,b'1',2,0,3,1),
(4,'我方当事人是本所老客户（再次委托）','老客户再次委托，非冲突，作为提示信息展示历史合作情况',0,b'0',b'1',NULL,b'1',2,0,4,1),
(5,'我方关联方是本所案件的对方当事人','委托人的股东、关联企业、近亲属等与本所在办案件对方重合，原则上不得代理',3,b'0',b'1',60,b'1',3,0,5,1),
(6,'对方关联方是本所委托人','对方当事人的关联方为本所客户，需说明情况并设置信息隔离',2,b'0',b'1',60,b'1',3,0,6,1),
(7,'案件第三人是本所委托人','案件第三人为本所客户，需评估利益关系后审批',2,b'0',b'1',60,b'1',3,0,7,1),
(8,'同一案件本所已代理另一方当事人','同一案号下本所已代理其他当事人，同案双方代理为绝对禁止情形',4,b'1',b'0',NULL,b'1',2,0,8,1),
(9,'拟承办律师曾代理本案对方当事人','承办律师个人层面的冲突，须更换承办律师或经特别批准并设置隔离',3,b'0',b'1',60,b'1',2,0,9,1),
(10,'当事人处于律所黑名单','该主体已被本所列入黑名单，需谨慎评估后再决定是否承办',3,b'0',b'1',NULL,b'1',2,0,10,1);

-- 初始化脚本结束
