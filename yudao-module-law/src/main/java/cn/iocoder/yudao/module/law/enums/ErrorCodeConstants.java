package cn.iocoder.yudao.module.law.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * 律所 OA 错误码枚举类
 * <p>
 * law 系统，使用 1-100-000-000 段
 *
 * @author 芋道源码
 */
public interface ErrorCodeConstants {

    // ========== 总分所组织 1-100-000-000 ==========
    ErrorCode OFFICE_NOT_EXISTS = new ErrorCode(1_100_000_000, "分所不存在");
    ErrorCode OFFICE_EXITS_CHILDREN = new ErrorCode(1_100_000_001, "存在下级分所，无法删除");
    ErrorCode OFFICE_PARENT_NOT_EXITS = new ErrorCode(1_100_000_002, "上级分所不存在");
    ErrorCode OFFICE_PARENT_ERROR = new ErrorCode(1_100_000_003, "不能设置自己为上级分所");
    ErrorCode OFFICE_NAME_DUPLICATE = new ErrorCode(1_100_000_004, "已经存在该名字的分所");
    ErrorCode OFFICE_CODE_DUPLICATE = new ErrorCode(1_100_000_005, "已经存在该编码的分所");
    ErrorCode OFFICE_PARENT_IS_CHILD = new ErrorCode(1_100_000_006, "不能设置自己的子分所为上级分所");
    ErrorCode OFFICE_NOT_ENABLE = new ErrorCode(1_100_000_007, "分所({})不处于开启状态，不允许选择");
    ErrorCode OFFICE_HAS_STAFF = new ErrorCode(1_100_000_008, "分所下存在人员，无法删除");
    ErrorCode OFFICE_HEAD_ONLY_ONE = new ErrorCode(1_100_000_009, "总所只能存在一个");
    ErrorCode OFFICE_HEAD_CANNOT_DELETE = new ErrorCode(1_100_000_010, "总所不允许删除");
    ErrorCode STAFF_OFFICE_NOT_BIND = new ErrorCode(1_100_000_011, "当前用户尚未归属任何分所，请联系管理员在【人事档案】中设置");

    // ========== 审批流程引擎 1-100-001-000 ==========
    ErrorCode FLOW_DEFINITION_NOT_EXISTS = new ErrorCode(1_100_001_000, "审批流程定义不存在");
    ErrorCode FLOW_DEFINITION_KEY_DUPLICATE = new ErrorCode(1_100_001_001, "已存在相同标识的流程定义");
    ErrorCode FLOW_DEFINITION_NODE_EMPTY = new ErrorCode(1_100_001_002, "流程定义至少需要配置一个审批节点");
    ErrorCode FLOW_DEFINITION_NOT_ENABLE = new ErrorCode(1_100_001_003, "流程定义未启用，无法发起审批");
    ErrorCode FLOW_DEFINITION_MATCH_FAIL = new ErrorCode(1_100_001_004, "未匹配到业务类型({})可用的审批流程，请先在【流程设计】中配置");
    ErrorCode FLOW_INSTANCE_NOT_EXISTS = new ErrorCode(1_100_001_005, "审批流程实例不存在");
    ErrorCode FLOW_INSTANCE_NOT_RUNNING = new ErrorCode(1_100_001_006, "审批流程已结束，无法操作");
    ErrorCode FLOW_INSTANCE_ALREADY_EXISTS = new ErrorCode(1_100_001_007, "该单据已在审批中，请勿重复提交");
    ErrorCode FLOW_TASK_NOT_EXISTS = new ErrorCode(1_100_001_008, "审批任务不存在");
    ErrorCode FLOW_TASK_NOT_RUNNING = new ErrorCode(1_100_001_009, "该审批任务已处理，无法重复操作");
    ErrorCode FLOW_TASK_NOT_ASSIGNEE = new ErrorCode(1_100_001_010, "你不是该审批任务的处理人");
    ErrorCode FLOW_NODE_APPROVER_EMPTY = new ErrorCode(1_100_001_011, "审批节点【{}】未解析到审批人，请检查流程配置");
    ErrorCode FLOW_WITHDRAW_FAIL_NOT_START_USER = new ErrorCode(1_100_001_012, "只有发起人可以撤回审批");
    ErrorCode FLOW_WITHDRAW_FAIL_APPROVED = new ErrorCode(1_100_001_013, "审批已有节点处理完成，无法撤回");
    ErrorCode FLOW_START_USER_SELECT_EMPTY = new ErrorCode(1_100_001_014, "审批节点【{}】需要发起人自选审批人");
    ErrorCode FLOW_BIZ_HANDLER_NOT_EXISTS = new ErrorCode(1_100_001_015, "业务类型({})未实现审批回调处理器");

    // ========== 案件管理 1-100-002-000 ==========
    ErrorCode CASE_NOT_EXISTS = new ErrorCode(1_100_002_000, "案件不存在");
    ErrorCode CASE_NO_DUPLICATE = new ErrorCode(1_100_002_001, "案件编号已存在");
    ErrorCode CASE_NO_GENERATE_FAIL = new ErrorCode(1_100_002_002, "生成案件编号失败，请重试");
    ErrorCode CASE_STATUS_NOT_DRAFT = new ErrorCode(1_100_002_003, "案件不是草稿状态，无法操作");
    ErrorCode CASE_CONFLICT_NOT_PASS = new ErrorCode(1_100_002_004, "利益冲突审查尚未通过，无法立案");
    ErrorCode CASE_CONFLICT_NOT_SUBMIT = new ErrorCode(1_100_002_005, "请先提交利益冲突审查");
    ErrorCode CASE_MEMBER_NOT_EXISTS = new ErrorCode(1_100_002_006, "案件成员不存在");
    ErrorCode CASE_MEMBER_DUPLICATE = new ErrorCode(1_100_002_007, "该成员已在案件团队中");
    ErrorCode CASE_MEMBER_LEADER_CANNOT_DELETE = new ErrorCode(1_100_002_008, "主办律师不允许移出案件团队");
    ErrorCode CASE_NO_PERMISSION = new ErrorCode(1_100_002_009, "你没有该案件的访问权限");
    ErrorCode CASE_PARTY_NOT_EXISTS = new ErrorCode(1_100_002_010, "案件当事人不存在");
    ErrorCode CASE_PARTY_EMPTY = new ErrorCode(1_100_002_011, "请至少录入一位我方当事人（委托人）");
    ErrorCode CASE_PROGRESS_NOT_EXISTS = new ErrorCode(1_100_002_012, "办案进展不存在");
    ErrorCode CASE_TASK_NOT_EXISTS = new ErrorCode(1_100_002_013, "案件任务不存在");
    ErrorCode CASE_SCHEDULE_NOT_EXISTS = new ErrorCode(1_100_002_014, "案件日程不存在");
    ErrorCode CASE_STATUS_NOT_ALLOW_CLOSE = new ErrorCode(1_100_002_015, "案件当前状态不允许结案");
    ErrorCode CASE_STATUS_NOT_ALLOW_ARCHIVE = new ErrorCode(1_100_002_016, "只有已结案的案件才能归档");

    // ========== 利益冲突审查 1-100-003-000 ==========
    ErrorCode CONFLICT_CHECK_NOT_EXISTS = new ErrorCode(1_100_003_000, "利冲审查单不存在");
    ErrorCode CONFLICT_CHECK_NOT_DRAFT = new ErrorCode(1_100_003_001, "利冲审查单不是待提交状态");
    ErrorCode CONFLICT_CHECK_PARTY_EMPTY = new ErrorCode(1_100_003_002, "请先录入当事人信息后再执行利冲检索");
    ErrorCode CONFLICT_CHECK_PROHIBITED = new ErrorCode(1_100_003_003, "检索到【禁止级】利益冲突，依据律师执业规范不得承办该案件");
    ErrorCode CONFLICT_RULE_NOT_EXISTS = new ErrorCode(1_100_003_004, "利冲规则不存在");
    ErrorCode CONFLICT_RULE_CODE_DUPLICATE = new ErrorCode(1_100_003_005, "利冲规则编码已存在");
    ErrorCode CONFLICT_CHECK_NOT_PROCESS = new ErrorCode(1_100_003_006, "利冲审查单不处于审批中状态");

    // ========== 客户管理 1-100-004-000 ==========
    ErrorCode CLIENT_NOT_EXISTS = new ErrorCode(1_100_004_000, "客户不存在");
    ErrorCode CLIENT_NAME_DUPLICATE = new ErrorCode(1_100_004_001, "客户名称已存在");
    ErrorCode CLIENT_DELETE_FAIL_CASE_EXISTS = new ErrorCode(1_100_004_002, "客户已关联案件，不允许删除");
    ErrorCode CLIENT_CONTACT_NOT_EXISTS = new ErrorCode(1_100_004_003, "客户联系人不存在");
    ErrorCode CLIENT_FOLLOW_NOT_EXISTS = new ErrorCode(1_100_004_004, "客户跟进记录不存在");
    ErrorCode CLIENT_IN_BLACKLIST = new ErrorCode(1_100_004_005, "该客户已被列入黑名单，不允许新建案件");

    // ========== 文档卷宗与知识库 1-100-005-000 ==========
    ErrorCode DOC_FOLDER_NOT_EXISTS = new ErrorCode(1_100_005_000, "卷宗目录不存在");
    ErrorCode DOC_FOLDER_NAME_DUPLICATE = new ErrorCode(1_100_005_001, "同级目录下已存在同名目录");
    ErrorCode DOC_FOLDER_EXITS_CHILDREN = new ErrorCode(1_100_005_002, "目录下存在子目录或文件，无法删除");
    ErrorCode DOC_FOLDER_PARENT_IS_CHILD = new ErrorCode(1_100_005_003, "不能移动到自己的子目录下");
    ErrorCode DOC_FILE_NOT_EXISTS = new ErrorCode(1_100_005_004, "文档不存在");
    ErrorCode DOC_FILE_NO_PERMISSION = new ErrorCode(1_100_005_005, "你没有该文档的{}权限");
    ErrorCode DOC_FILE_LOCKED = new ErrorCode(1_100_005_006, "文档已被【{}】锁定编辑中");
    ErrorCode DOC_FILE_NOT_LOCKED_BY_SELF = new ErrorCode(1_100_005_007, "文档不是由你锁定的，无法解锁");
    ErrorCode DOC_VERSION_NOT_EXISTS = new ErrorCode(1_100_005_008, "文档版本不存在");
    ErrorCode KNOWLEDGE_CATEGORY_NOT_EXISTS = new ErrorCode(1_100_005_009, "知识库分类不存在");
    ErrorCode KNOWLEDGE_CATEGORY_EXITS_CHILDREN = new ErrorCode(1_100_005_010, "分类下存在子分类，无法删除");
    ErrorCode KNOWLEDGE_CATEGORY_HAS_ARTICLE = new ErrorCode(1_100_005_011, "分类下存在文章，无法删除");
    ErrorCode KNOWLEDGE_ARTICLE_NOT_EXISTS = new ErrorCode(1_100_005_012, "知识库文章不存在");
    ErrorCode KNOWLEDGE_ARTICLE_NOT_PUBLISHED = new ErrorCode(1_100_005_013, "知识库文章未发布");

    // ========== 报销费用 1-100-006-000 ==========
    ErrorCode EXPENSE_NOT_EXISTS = new ErrorCode(1_100_006_000, "报销单不存在");
    ErrorCode EXPENSE_NOT_DRAFT = new ErrorCode(1_100_006_001, "报销单不是草稿状态，无法修改或删除");
    ErrorCode EXPENSE_ITEM_EMPTY = new ErrorCode(1_100_006_002, "请至少录入一条报销明细");
    ErrorCode EXPENSE_AMOUNT_NOT_MATCH = new ErrorCode(1_100_006_003, "报销总金额与明细合计不一致");
    ErrorCode EXPENSE_NOT_APPROVED = new ErrorCode(1_100_006_004, "报销单尚未审批通过，无法付款");
    ErrorCode EXPENSE_ALREADY_PAID = new ErrorCode(1_100_006_005, "报销单已付款，请勿重复操作");

    // ========== 印章用章 1-100-007-000 ==========
    ErrorCode SEAL_NOT_EXISTS = new ErrorCode(1_100_007_000, "印章不存在");
    ErrorCode SEAL_NAME_DUPLICATE = new ErrorCode(1_100_007_001, "印章名称已存在");
    ErrorCode SEAL_NOT_ENABLE = new ErrorCode(1_100_007_002, "印章【{}】已停用，无法申请使用");
    ErrorCode SEAL_APPLY_NOT_EXISTS = new ErrorCode(1_100_007_003, "用章申请不存在");
    ErrorCode SEAL_APPLY_NOT_DRAFT = new ErrorCode(1_100_007_004, "用章申请不是草稿状态，无法修改或删除");
    ErrorCode SEAL_APPLY_NOT_APPROVED = new ErrorCode(1_100_007_005, "用章申请尚未审批通过，不允许用章");
    ErrorCode SEAL_APPLY_FILE_EMPTY = new ErrorCode(1_100_007_006, "请至少上传一份待盖章文件");
    ErrorCode SEAL_APPLY_TIMES_EXCEED = new ErrorCode(1_100_007_007, "用章次数已达申请上限（{}次）");
    ErrorCode SEAL_USAGE_NOT_EXISTS = new ErrorCode(1_100_007_008, "用印记录不存在");
    ErrorCode SEAL_USAGE_ALREADY_RETURN = new ErrorCode(1_100_007_009, "该用印记录已归还");
    ErrorCode SEAL_KEEPER_ONLY = new ErrorCode(1_100_007_010, "只有印章保管人才能执行盖章操作");
    ErrorCode SEAL_VERIFY_CODE_INVALID = new ErrorCode(1_100_007_011, "防伪校验码无效，未查询到对应用印记录");

    // ========== 行政人事 1-100-008-000 ==========
    ErrorCode STAFF_NOT_EXISTS = new ErrorCode(1_100_008_000, "人事档案不存在");
    ErrorCode STAFF_USER_DUPLICATE = new ErrorCode(1_100_008_001, "该用户已存在人事档案");
    ErrorCode STAFF_LICENSE_NO_DUPLICATE = new ErrorCode(1_100_008_002, "执业证号已存在");
    ErrorCode LEAVE_NOT_EXISTS = new ErrorCode(1_100_008_003, "请假申请不存在");
    ErrorCode LEAVE_NOT_DRAFT = new ErrorCode(1_100_008_004, "请假申请不是草稿状态，无法修改或删除");
    ErrorCode LEAVE_DATE_ERROR = new ErrorCode(1_100_008_005, "请假结束时间不能早于开始时间");
    ErrorCode TRAVEL_NOT_EXISTS = new ErrorCode(1_100_008_006, "出差申请不存在");
    ErrorCode TRAVEL_NOT_DRAFT = new ErrorCode(1_100_008_007, "出差申请不是草稿状态，无法修改或删除");
    ErrorCode TRAVEL_DATE_ERROR = new ErrorCode(1_100_008_008, "出差结束时间不能早于开始时间");
    ErrorCode ATTENDANCE_ALREADY_SIGN = new ErrorCode(1_100_008_009, "今日已完成签到");

    // ========== 财务会计 1-100-009-000 ==========
    ErrorCode FIN_ACCOUNT_NOT_EXISTS = new ErrorCode(1_100_009_000, "财务账户不存在");
    ErrorCode FIN_ACCOUNT_NO_DUPLICATE = new ErrorCode(1_100_009_001, "账户编号已存在");
    ErrorCode FIN_ACCOUNT_BALANCE_NOT_ENOUGH = new ErrorCode(1_100_009_002, "账户【{}】余额不足");
    ErrorCode FIN_SUBJECT_NOT_EXISTS = new ErrorCode(1_100_009_003, "会计科目不存在");
    ErrorCode FIN_SUBJECT_CODE_DUPLICATE = new ErrorCode(1_100_009_004, "会计科目编码已存在");
    ErrorCode FIN_SUBJECT_EXITS_CHILDREN = new ErrorCode(1_100_009_005, "存在下级科目，无法删除");
    ErrorCode FIN_VOUCHER_NOT_EXISTS = new ErrorCode(1_100_009_006, "会计凭证不存在");
    ErrorCode FIN_VOUCHER_NOT_BALANCE = new ErrorCode(1_100_009_007, "凭证借贷不平衡：借方合计 {}，贷方合计 {}");
    ErrorCode FIN_VOUCHER_ENTRY_EMPTY = new ErrorCode(1_100_009_008, "请至少录入两条凭证分录");
    ErrorCode FIN_VOUCHER_ALREADY_POSTED = new ErrorCode(1_100_009_009, "凭证已入账，不允许修改或删除");
    ErrorCode FIN_VOUCHER_NOT_POSTED = new ErrorCode(1_100_009_010, "凭证尚未入账");
    ErrorCode FIN_RECEIPT_NOT_EXISTS = new ErrorCode(1_100_009_011, "收款单不存在");
    ErrorCode FIN_PAYMENT_NOT_EXISTS = new ErrorCode(1_100_009_012, "付款单不存在");
    ErrorCode FIN_PAYMENT_NOT_APPROVED = new ErrorCode(1_100_009_013, "付款单尚未审批通过");
    ErrorCode FIN_INVOICE_NOT_EXISTS = new ErrorCode(1_100_009_014, "发票不存在");
    ErrorCode FIN_SETTLEMENT_NOT_EXISTS = new ErrorCode(1_100_009_015, "律师提成结算单不存在");
    ErrorCode FIN_SETTLEMENT_ALREADY_EXISTS = new ErrorCode(1_100_009_016, "该案件在当前期间已存在结算单");
    ErrorCode FIN_SETTLEMENT_NOT_DRAFT = new ErrorCode(1_100_009_017, "结算单不是草稿状态，无法修改或删除");

    // ========== 通知与会议 1-100-010-000 ==========
    ErrorCode NOTICE_NOT_EXISTS = new ErrorCode(1_100_010_000, "通知公告不存在");
    ErrorCode NOTICE_ALREADY_PUBLISHED = new ErrorCode(1_100_010_001, "通知已发布，不允许修改或删除");
    ErrorCode NOTICE_NOT_PUBLISHED = new ErrorCode(1_100_010_002, "通知尚未发布");
    ErrorCode MEETING_NOT_EXISTS = new ErrorCode(1_100_010_003, "会议不存在");
    ErrorCode MEETING_TIME_ERROR = new ErrorCode(1_100_010_004, "会议结束时间不能早于开始时间");
    ErrorCode MEETING_ATTENDEE_EMPTY = new ErrorCode(1_100_010_005, "请至少选择一位参会人员");
    ErrorCode MEETING_NOT_ATTENDEE = new ErrorCode(1_100_010_006, "你不是该会议的参会人员，无法签到");
    ErrorCode MEETING_ALREADY_SIGN = new ErrorCode(1_100_010_007, "你已完成该会议签到");
    ErrorCode MEETING_SIGN_NOT_OPEN = new ErrorCode(1_100_010_008, "会议签到尚未开始或已结束");
    ErrorCode MEETING_STATUS_NOT_ALLOW = new ErrorCode(1_100_010_009, "会议当前状态不允许该操作");

}
