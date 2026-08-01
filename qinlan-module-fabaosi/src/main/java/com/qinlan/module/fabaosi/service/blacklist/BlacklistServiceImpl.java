package com.qinlan.module.fabaosi.service.blacklist;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistCreateReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistRespVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistUpdateReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import com.qinlan.module.fabaosi.dal.mysql.blacklist.BlacklistMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 黑名单 Service 实现类.
 */
@Slf4j
@Service
public class BlacklistServiceImpl implements BlacklistService {

    @Resource
    private BlacklistMapper blacklistMapper;
    
    @Resource
    private ActivityMapper activityMapper;

    @Override
    public BlacklistDO checkBlacklist(String name, String phone, String activityId, String bizType) {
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
        
        // 根据业务类型过滤黑名单
        if (StrUtil.isNotBlank(bizType)) {
            query.eq(BlacklistDO::getBizType, bizType);
        }
        
        // 检查全局黑名单（activityId="ALL"）或当前业务黑名单
        query.and(wrapper -> {
            wrapper.eq(BlacklistDO::getActivityId, GLOBAL_BLACKLIST_ACTIVITY_ID)  // 全局黑名单
                   .or().eq(BlacklistDO::getActivityId, activityId);  // 当前业务黑名单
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

    @Override
    public PageResult<BlacklistRespVO> getBlacklistPage(BlacklistPageReqVO pageReqVO) {
        // 构建查询条件
        LambdaQueryWrapperX<BlacklistDO> query = new LambdaQueryWrapperX<>();
        query.likeIfPresent(BlacklistDO::getName, pageReqVO.getName())
             .likeIfPresent(BlacklistDO::getPhone, pageReqVO.getPhone())
             .eqIfPresent(BlacklistDO::getActivityId, pageReqVO.getActivityId())
             .eqIfPresent(BlacklistDO::getBlacklistType, pageReqVO.getBlacklistType())
             .eqIfPresent(BlacklistDO::getBizType, pageReqVO.getBizType())
             .orderByDesc(BlacklistDO::getId);

        // 分页查询
        PageResult<BlacklistDO> pageResult = blacklistMapper.selectPage(pageReqVO, query);
        
        // 转换为VO
        List<BlacklistRespVO> voList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pageResult.getList())) {
            // 获取所有活动ID（排除"ALL"）
            List<String> activityIds = pageResult.getList().stream()
                    .map(BlacklistDO::getActivityId)
                    .filter(id -> !GLOBAL_BLACKLIST_ACTIVITY_ID.equals(id))
                    .distinct()
                    .collect(Collectors.toList());
            
            // 查询活动信息
            Map<String, ActivityDO> activityMap = new java.util.HashMap<>();
            if (CollUtil.isNotEmpty(activityIds)) {
                List<Long> ids = activityIds.stream()
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                List<ActivityDO> activities = activityMapper.selectBatchIds(ids);
                activityMap = activities.stream()
                        .collect(Collectors.toMap(a -> a.getId().toString(), a -> a));
            }
            
            // 转换
            for (BlacklistDO blacklist : pageResult.getList()) {
                BlacklistRespVO vo = new BlacklistRespVO();
                vo.setId(blacklist.getId());
                vo.setName(blacklist.getName());
                vo.setPhone(blacklist.getPhone());
                vo.setReason(blacklist.getReason());
                vo.setSubmissionId(blacklist.getSubmissionId());
                vo.setActivityId(blacklist.getActivityId());
                vo.setBlacklistType(blacklist.getBlacklistType());
                vo.setBizType(blacklist.getBizType());
                vo.setCreator(blacklist.getCreator());
                vo.setCreateTime(blacklist.getCreateTime());
                
                // 设置活动名称和黑名单类型文本
                String blacklistType = blacklist.getBlacklistType();
                String bizType = blacklist.getBizType();
                
                // 根据业务类型设置来源类型文本
                if ("accommodation".equals(bizType)) {
                    vo.setSourceTypeText("住宿");
                    // 住宿黑名单的类型文本
                    if ("all_accommodation".equals(blacklistType)) {
                        vo.setBlacklistTypeText("所有住宿黑名单");
                        vo.setActivityName("所有住宿");
                    } else {
                        vo.setBlacklistTypeText("当前住宿黑名单");
                        vo.setActivityName("当前住宿");
                    }
                } else {
                    // 活动黑名单的逻辑
                    vo.setSourceTypeText("活动");
                    if (GLOBAL_BLACKLIST_ACTIVITY_ID.equals(blacklist.getActivityId())) {
                        vo.setActivityName("所有活动");
                        vo.setBlacklistTypeText("所有活动黑名单");
                    } else {
                        ActivityDO activity = activityMap.get(blacklist.getActivityId());
                        vo.setActivityName(activity != null ? activity.getTitle() : "未知活动");
                        vo.setBlacklistTypeText("当前活动黑名单");
                    }
                }
                
                voList.add(vo);
            }
        }
        
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBlacklist(BlacklistCreateReqVO createReqVO) {
        BlacklistDO blacklist = BlacklistDO.builder()
                .name(createReqVO.getName())
                .phone(createReqVO.getPhone())
                .reason(createReqVO.getReason())
                .activityId(createReqVO.getActivityId())
                .blacklistType(createReqVO.getBlacklistType())
                .bizType(createReqVO.getBizType())
                .build();
        blacklistMapper.insert(blacklist);
        log.info("创建黑名单: name={}, phone={}, activityId={}, type={}, bizType={}", 
                blacklist.getName(), blacklist.getPhone(), blacklist.getActivityId(), 
                blacklist.getBlacklistType(), blacklist.getBizType());
        return blacklist.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBlacklist(Long id) {
        blacklistMapper.deleteById(id);
        log.info("删除黑名单: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBlacklist(BlacklistUpdateReqVO updateReqVO) {
        // 验证存在
        BlacklistDO blacklist = blacklistMapper.selectById(updateReqVO.getId());
        if (blacklist == null) {
            throw new RuntimeException("黑名单记录不存在");
        }
        
        // 更新
        BlacklistDO updateObj = BlacklistDO.builder()
                .id(updateReqVO.getId())
                .name(updateReqVO.getName())
                .phone(updateReqVO.getPhone())
                .reason(updateReqVO.getReason())
                .activityId(updateReqVO.getActivityId())
                .blacklistType(updateReqVO.getBlacklistType())
                .bizType(updateReqVO.getBizType())
                .build();
        blacklistMapper.updateById(updateObj);
        log.info("更新黑名单: id={}, name={}, phone={}, activityId={}, type={}, bizType={}", 
                updateReqVO.getId(), updateReqVO.getName(), updateReqVO.getPhone(), 
                updateReqVO.getActivityId(), updateReqVO.getBlacklistType(), updateReqVO.getBizType());
    }

    @Override
    public List<BlacklistDO> getBlacklistBySubmissionId(Long submissionId) {
        if (submissionId == null) {
            return new ArrayList<>();
        }
        
        return blacklistMapper.selectList(
                new LambdaQueryWrapperX<BlacklistDO>()
                        .eq(BlacklistDO::getSubmissionId, submissionId)
        );
    }

}
