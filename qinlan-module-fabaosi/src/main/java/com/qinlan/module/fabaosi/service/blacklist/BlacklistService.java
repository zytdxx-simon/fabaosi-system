package com.qinlan.module.fabaosi.service.blacklist;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistCreateReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistRespVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistUpdateReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO;

import java.util.List;

/**
 * 黑名单 Service.
 */
public interface BlacklistService {

    /** 黑名单类型常量 */
    String BLACKLIST_TYPE_THIS_ACTIVITY = "this_activity";
    String BLACKLIST_TYPE_ALL_ACTIVITY = "all_activity";
    
    /** 全局黑名单活动ID标识 */
    String GLOBAL_BLACKLIST_ACTIVITY_ID = "ALL";

    /**
     * 检查姓名或手机号是否在黑名单中
     * 
     * @param name 姓名
     * @param phone 手机号
     * @param activityId 关联ID（活动ID或住宿ID，用于检查全局黑名单和当前业务黑名单）
     * @param bizType 业务类型：activity-活动，accommodation-住宿
     * @return 黑名单记录，如果不在黑名单则返回null
     */
    BlacklistDO checkBlacklist(String name, String phone, String activityId, String bizType);

    /**
     * 批量添加到黑名单
     * 
     * @param blacklistList 黑名单列表
     */
    void batchAddBlacklist(List<BlacklistDO> blacklistList);

    /**
     * 分页查询黑名单列表
     * 
     * @param pageReqVO 分页查询条件
     * @return 黑名单分页结果
     */
    PageResult<BlacklistRespVO> getBlacklistPage(BlacklistPageReqVO pageReqVO);

    /**
     * 创建黑名单
     * 
     * @param createReqVO 创建信息
     * @return 黑名单ID
     */
    Long createBlacklist(BlacklistCreateReqVO createReqVO);

    /**
     * 删除黑名单
     * 
     * @param id 黑名单ID
     */
    void deleteBlacklist(Long id);

    /**
     * 更新黑名单
     * 
     * @param updateReqVO 更新信息
     */
    void updateBlacklist(BlacklistUpdateReqVO updateReqVO);

    /**
     * 根据提交ID查询黑名单记录
     * 
     * @param submissionId 提交ID
     * @return 黑名单记录列表
     */
    List<BlacklistDO> getBlacklistBySubmissionId(Long submissionId);

}
