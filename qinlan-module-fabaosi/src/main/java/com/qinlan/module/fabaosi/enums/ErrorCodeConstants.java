package com.qinlan.module.fabaosi.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Fabaosi error codes.
 */
public interface ErrorCodeConstants {

    // ========== Activity 1-200-001-000 ==========
    ErrorCode ACTIVITY_NOT_EXISTS = new ErrorCode(1_200_001_000, "活动不存在");

    // ========== Form Field Definition 1-200-002-000 ==========
    ErrorCode FORM_FIELD_DEF_NOT_EXISTS = new ErrorCode(1_200_002_000, "基础字段不存在");
    ErrorCode FORM_FIELD_DEF_CODE_DUPLICATE = new ErrorCode(1_200_002_001, "字段编码已存在");
    ErrorCode FORM_FIELD_DEF_OPTION_REQUIRED = new ErrorCode(1_200_002_002, "枚举字段必须配置选项来源");
    ErrorCode FORM_FIELD_DEF_IN_USE = new ErrorCode(1_200_002_003, "字段被表单引用，无法删除");

    // ========== Form 1-200-003-000 ==========
    ErrorCode FORM_NOT_EXISTS = new ErrorCode(1_200_003_000, "表单不存在");
    ErrorCode FORM_DISABLED = new ErrorCode(1_200_003_001, "表单已停用");
    ErrorCode FORM_FIELD_EMPTY = new ErrorCode(1_200_003_002, "表单字段不能为空");
    ErrorCode FORM_IN_USE_BY_ACTIVITY = new ErrorCode(1_200_003_003, "该表单已被活动使用，无法删除");

    // ========== Form Submission 1-200-004-000 ==========
    ErrorCode FORM_SUBMISSION_NOT_EXISTS = new ErrorCode(1_200_004_000, "表单提交记录不存在");
    ErrorCode FORM_SUBMISSION_FIELD_REQUIRED = new ErrorCode(1_200_004_001, "字段[{}]不能为空");
    ErrorCode FORM_SUBMISSION_FIELD_INVALID = new ErrorCode(1_200_004_002, "字段[{}]的值不合法：{}");
    ErrorCode FORM_SUBMISSION_DUPLICATE_NAME = new ErrorCode(1_200_004_003, "[{}]已报名本次活动");
    ErrorCode FORM_SUBMISSION_IN_BLACKLIST = new ErrorCode(1_200_004_004, "[{}]已被拒绝，原因：{}");
    ErrorCode FORM_SUBMISSION_ACTIVITY_FULL = new ErrorCode(1_200_004_005, "活动人数已满，无法报名");
    ErrorCode FORM_SUBMISSION_ACTIVITY_EXPIRED = new ErrorCode(1_200_004_009, "活动已过最后报名日期");
    ErrorCode FORM_SUBMISSION_TRAINING_FULL = new ErrorCode(1_200_004_008, "学修班人数已满，无法报名");
    ErrorCode FORM_SUBMISSION_FIELD_NOT_EXISTS = new ErrorCode(1_200_004_006, "字段不存在");
    ErrorCode FORM_SUBMISSION_FIELD_VALUE_INVALID = new ErrorCode(1_200_004_007, "字段值格式错误");
    
    // 字符串错误码 - 用于前端精确判断
    String FORM_SUBMISSION_DUPLICATE = "FORM_SUBMISSION_DUPLICATE"; // 重复报名/申请
    String FORM_SUBMISSION_BLACKLIST = "FORM_SUBMISSION_BLACKLIST"; // 黑名单

    // ========== Wechat Link 1-200-005-000 ==========
    ErrorCode WECHAT_LINK_NOT_EXISTS = new ErrorCode(1_200_005_000, "公众号链接不存在");

    // ========== Accommodation 1-200-006-000 ==========
    ErrorCode ROOM_TYPE_NOT_EXISTS = new ErrorCode(1_200_006_000, "住房类型不存在");
    ErrorCode ROOM_TYPE_HAS_BUILDING = new ErrorCode(1_200_006_001, "该住房类型下存在楼栋，无法删除");

    ErrorCode BUILDING_NOT_EXISTS = new ErrorCode(1_200_006_010, "楼栋不存在");
    ErrorCode BUILDING_HAS_UNIT = new ErrorCode(1_200_006_011, "该楼栋下存在单元，无法删除");

    ErrorCode UNIT_NOT_EXISTS = new ErrorCode(1_200_006_020, "单元不存在");
    ErrorCode UNIT_HAS_ROOM = new ErrorCode(1_200_006_021, "该单元下存在房间，无法删除");

    ErrorCode ROOM_NOT_EXISTS = new ErrorCode(1_200_006_030, "房间不存在");
    ErrorCode ROOM_HAS_BED = new ErrorCode(1_200_006_031, "该房间下存在床位，无法删除");

    ErrorCode BED_NOT_EXISTS = new ErrorCode(1_200_006_040, "床位不存在");
    ErrorCode BED_OCCUPIED = new ErrorCode(1_200_006_041, "床位已被占用，无法删除");
    ErrorCode BED_ALREADY_OCCUPIED = new ErrorCode(1_200_006_042, "床位当前已有住户，请先办理退房");
    ErrorCode BED_NOT_OCCUPIED = new ErrorCode(1_200_006_043, "床位当前未被占用");
    ErrorCode BED_DISABLED = new ErrorCode(1_200_006_044, "床位已停用，无法办理入住");
    ErrorCode BED_STATUS_ERROR = new ErrorCode(1_200_006_045, "床位当前状态不允许此操作");

    ErrorCode RESIDENT_NOT_EXISTS = new ErrorCode(1_200_006_050, "住宿人员不存在");
    ErrorCode RESIDENT_IN_USE = new ErrorCode(1_200_006_051, "该住宿人员仍在住，无法删除");

    ErrorCode BED_OCCUPANCY_NOT_EXISTS = new ErrorCode(1_200_006_060, "占用记录不存在");

    // ========== App User 1-200-007-000 ==========
    ErrorCode APP_USER_NOT_FOUND = new ErrorCode(1_200_007_000, "用户不存在");
    ErrorCode APP_USER_PASSWORD_ERROR = new ErrorCode(1_200_007_001, "密码错误");
    ErrorCode APP_USER_MOBILE_EXISTS = new ErrorCode(1_200_007_002, "该手机号已注册");
    ErrorCode APP_USER_TOKEN_EXPIRED = new ErrorCode(1_200_007_003, "登录已过期，请重新登录");
    ErrorCode APP_USER_TOKEN_INVALID = new ErrorCode(1_200_007_004, "登录凭证无效");
    ErrorCode APP_USER_DISABLED = new ErrorCode(1_200_007_005, "用户：{} 已被禁止登录");
    ErrorCode APP_USER_AUDIT_PENDING = new ErrorCode(1_200_007_006, "您的账户正在审核中，请耐心等待");
    ErrorCode APP_USER_AUDIT_REJECTED = new ErrorCode(1_200_007_007, "您的账户审核未通过，请联系管理员");

    // ========== File Upload 1-200-008-000 ==========
    ErrorCode UPLOAD_FILE_TYPE_ERROR = new ErrorCode(1_200_008_000, "仅支持上传图片文件");
    ErrorCode UPLOAD_FILE_SIZE_EXCEED = new ErrorCode(1_200_008_001, "文件大小不能超过5MB");
    ErrorCode UPLOAD_FILE_FAILED = new ErrorCode(1_200_008_002, "文件上传失败");

    // ========== Buddhism 1-200-009-000 ==========
    ErrorCode BUDDHISM_NOT_EXISTS = new ErrorCode(1_200_009_000, "佛事不存在");

    // ========== Finance Info 1-200-010-000 ==========
    ErrorCode FINANCE_INFO_NOT_EXISTS = new ErrorCode(1_200_010_000, "财务信息不存在");

    // ========== Buddhism Activity 1-200-011-000 ==========
    ErrorCode BUDDHISM_ACTIVITY_NOT_EXISTS = new ErrorCode(1_200_011_000, "佛事活动不存在");
    ErrorCode BUDDHISM_ACTIVITY_END_TIME_BEFORE_START_TIME = new ErrorCode(1_200_011_001, "结束时间不能早于开始时间");

    // ========== Recruitment 1-200-012-000 ==========
    ErrorCode RECRUITMENT_NOT_EXISTS = new ErrorCode(1_200_012_000, "招聘信息不存在");

    // ========== Volunteer Recruit 1-200-013-000 ==========
    ErrorCode VOLUNTEER_RECRUIT_NOT_EXISTS = new ErrorCode(1_200_013_000, "志工招募信息不存在");

    // ========== Training 1-200-014-000 ==========
    ErrorCode TRAINING_NOT_EXISTS = new ErrorCode(1_200_014_000, "学修课程不存在");

    // ========== Course 1-200-015-000 ==========
    ErrorCode COURSE_NOT_EXISTS = new ErrorCode(1_200_015_000, "课程不存在");

    // ========== Course Tag 1-200-015-100 ==========
    ErrorCode COURSE_TAG_NOT_EXISTS = new ErrorCode(1_200_015_100, "课程标签不存在");
    ErrorCode COURSE_TAG_IN_USE = new ErrorCode(1_200_015_101, "此标签已经被使用，不能删除");

    // ========== Course Collection 1-200-015-200 ==========
    ErrorCode COURSE_COLLECTION_NOT_EXISTS = new ErrorCode(1_200_015_200, "课程合集不存在");

    // ========== Message 1-200-016-000 ==========
    ErrorCode MESSAGE_NOT_EXISTS = new ErrorCode(1_200_016_000, "消息不存在");
    ErrorCode MESSAGE_CREATE_FAILED = new ErrorCode(1_200_016_001, "消息发送失败");
    ErrorCode MESSAGE_ACTIVITY_REQUIRED = new ErrorCode(1_200_016_002, "发送给活动人员时必须选择活动");
    ErrorCode MESSAGE_USERS_REQUIRED = new ErrorCode(1_200_016_003, "指定用户发送时必须选择至少一个用户");

    // ========== Event Record 1-200-017-000 ==========
    ErrorCode EVENT_RECORD_NOT_EXISTS = new ErrorCode(1_200_017_000, "大事记录不存在");

    // ========== Checkin Order 1-200-018-000 ==========
    ErrorCode CHECKIN_ORDER_NOT_EXISTS = new ErrorCode(1_200_018_000, "入住订单不存在");
    ErrorCode CHECKIN_ORDER_STATUS_ERROR = new ErrorCode(1_200_018_001, "订单当前状态不允许此操作");
    ErrorCode CHECKIN_ORDER_BED_OCCUPIED = new ErrorCode(1_200_018_002, "该床位当前已被占用");

    // ========== Material Category 1-200-020-000 ==========
    ErrorCode MATERIAL_CATEGORY_NOT_EXISTS = new ErrorCode(1_200_020_000, "物资分类不存在");
    ErrorCode MATERIAL_CATEGORY_EXISTS_CHILDREN = new ErrorCode(1_200_020_001, "该分类下存在子分类，无法删除");

    // ========== Material Inbound 1-200-021-000 ==========
    ErrorCode MATERIAL_INBOUND_NOT_EXISTS = new ErrorCode(1_200_021_000, "物资入库记录不存在");
    ErrorCode MATERIAL_INBOUND_ALREADY_REVERSED = new ErrorCode(1_200_021_001, "该记录已被红冲");

    // ========== Material Outbound 1-200-022-000 ==========
    ErrorCode MATERIAL_OUTBOUND_NOT_EXISTS = new ErrorCode(1_200_022_000, "物资出库记录不存在");
    ErrorCode MATERIAL_OUTBOUND_STOCK_INSUFFICIENT = new ErrorCode(1_200_022_001, "库存不足，当前库存：{}，出库数量：{}");

    // ========== Warehouse 1-200-023-000 ==========
    ErrorCode WAREHOUSE_NOT_EXISTS = new ErrorCode(1_200_023_000, "库房不存在");

    // ========== Inventory Check 1-200-025-000 ==========
    ErrorCode INVENTORY_CHECK_NOT_EXISTS = new ErrorCode(1_200_025_000, "盘点单不存在");
    ErrorCode INVENTORY_CHECK_STATUS_NOT_DRAFT = new ErrorCode(1_200_025_001, "只有草稿状态的盘点单才能操作");
    ErrorCode INVENTORY_CHECK_STATUS_NOT_CHECKED = new ErrorCode(1_200_025_002, "只有已盘点状态的盘点单才能审核");

    // ========== Warehouse Asset 1-200-024-000 ==========
    ErrorCode WAREHOUSE_ASSET_NOT_EXISTS = new ErrorCode(1_200_024_000, "库房资产不存在");
    ErrorCode WAREHOUSE_ASSET_CATEGORY_NOT_EXISTS = new ErrorCode(1_200_024_001, "资产类别不存在");

    // ========== Fixed Asset 1-200-026-000 ==========
    ErrorCode FIXED_ASSET_NOT_EXISTS = new ErrorCode(1_200_026_000, "固定资产不存在");
    ErrorCode FIXED_ASSET_DEPT_HAS_ASSETS = new ErrorCode(1_200_026_001, "该部门下存在固定资产，无法删除");
    ErrorCode FIXED_ASSET_LOCATION_HAS_ASSETS = new ErrorCode(1_200_026_002, "该地点下存在固定资产，无法删除");

    // ========== Fixed Asset Category 1-200-027-000 ==========
    ErrorCode FIXED_ASSET_CATEGORY_NOT_EXISTS = new ErrorCode(1_200_027_000, "固定资产分类不存在");
    ErrorCode FIXED_ASSET_CATEGORY_EXISTS_CHILDREN = new ErrorCode(1_200_027_001, "存在子分类，无法删除");
    ErrorCode FIXED_ASSET_CATEGORY_HAS_ASSETS = new ErrorCode(1_200_027_002, "该分类下存在固定资产，无法删除");

}
