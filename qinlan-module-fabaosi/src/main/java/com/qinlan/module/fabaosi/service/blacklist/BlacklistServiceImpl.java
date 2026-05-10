package com.qinlan.module.fabaosi.service.blacklist;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO;
import com.qinlan.module.fabaosi.dal.mysql.blacklist.BlacklistMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 黑名单 Service 实现类.
 */
@Slf4j
@Service
public class BlacklistServiceImpl implements BlacklistService {

    @Resource
    private BlacklistMapper blacklistMapper;

    @Override
    public BlacklistDO checkBlacklist(String name, String phone, String activityId) {
        if (name == null && phone == null) {
            return null;
        }

        LambdaQueryWrapperX<BlacklistDO> query = new LambdaQueryWrapperX<>();
        query.and(wrapper -> {
            if (name != null) {
                wrapper.or().eq(BlacklistDO::getName, name);
            }
            if (phone != null) {
                wrapper.or().eq(BlacklistDO::getPhone, phone);
            }
        });
        
        // 检查全局黑名单（activityId="ALL"）或当前活动黑名单
        query.and(wrapper -> {
            wrapper.eq(BlacklistDO::getActivityId, GLOBAL_BLACKLIST_ACTIVITY_ID)  // 全局黑名单
                   .or().eq(BlacklistDO::getActivityId, activityId);  // 当前活动黑名单
        });

        List<BlacklistDO> list = blacklistMapper.selectList(query);
        return CollUtil.isNotEmpty(list) ? list.get(0) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddBlacklist(List<BlacklistDO> blacklistList) {
        if (CollUtil.isEmpty(blacklistList)) {
            return;
        }
        blacklistMapper.insertBatch(blacklistList);
        log.info("批量添加到黑名单: count={}", blacklistList.size());
    }

}
