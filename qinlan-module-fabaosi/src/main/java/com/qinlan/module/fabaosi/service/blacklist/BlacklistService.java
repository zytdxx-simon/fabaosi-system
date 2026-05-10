package com.qinlan.module.fabaosi.service.blacklist;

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
     * @param activityId 当前活动ID（用于检查全局黑名单和当前活动黑名单）
     * @return 黑名单记录，如果不在黑名单则返回null
     */
    BlacklistDO checkBlacklist(String name, String phone, String activityId);

    /**
     * 批量添加到黑名单
     * 
     * @param blacklistList 黑名单列表
     */
    void batchAddBlacklist(List<BlacklistDO> blacklistList);

}
