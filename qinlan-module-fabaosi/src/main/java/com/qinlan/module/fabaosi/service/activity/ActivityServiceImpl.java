package com.qinlan.module.fabaosi.service.activity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ACTIVITY_NOT_EXISTS;

/**
 * Activity Service implementation.
 */
@Service
@Validated
@Slf4j
public class ActivityServiceImpl implements ActivityService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private ActivityMapper activityMapper;

    @Override
    public Long createActivity(ActivitySaveReqVO createReqVO) {
        ActivityDO activity = buildActivityDO(createReqVO);
        log.info("[createActivity] startTime={}, endTime={}", activity.getStartTime(), activity.getEndTime());
        activityMapper.insert(activity);
        return activity.getId();
    }

    @Override
    public void updateActivity(ActivitySaveReqVO updateReqVO) {
        validateActivityExists(updateReqVO.getId());
        
        log.info("[updateActivity] VO.startTime={}, VO.endTime={}", updateReqVO.getStartTime(), updateReqVO.getEndTime());
        
        ActivityDO updateObj = buildActivityDO(updateReqVO);
        
        log.info("[updateActivity] DO.startTime={}, DO.endTime={}, DO.id={}, DO.title={}", 
                updateObj.getStartTime(), updateObj.getEndTime(), updateObj.getId(), updateObj.getTitle());
        
        int rows = activityMapper.updateById(updateObj);
        log.info("[updateActivity] updateById 影响行数: {}", rows);
    }

    /**
     * 从 SaveReqVO 手动构建 ActivityDO，避免 @Builder 导致时间等字段丢失
     */
    private ActivityDO buildActivityDO(ActivitySaveReqVO vo) {
        ActivityDO activity = new ActivityDO();
        activity.setId(vo.getId());
        activity.setTitle(vo.getTitle());
        activity.setAuthor(vo.getAuthor());
        activity.setCoverImage(vo.getCoverImage());
        activity.setDescription(vo.getDescription());
        activity.setGraphicContent(vo.getGraphicContent());
        activity.setIntroduction(vo.getIntroduction());
        activity.setParticipantCount(vo.getParticipantCount());
        activity.setRequirements(vo.getRequirements());
        activity.setNeedAccommodation(vo.getNeedAccommodation());
        activity.setAccommodationFormId(vo.getAccommodationFormId());
        activity.setHasRegistrationForm(vo.getHasRegistrationForm());
        activity.setRegistrationFormId(vo.getRegistrationFormId());
        activity.setActivityType(vo.getActivityType());
        // 手动转换时间字符串为 LocalDateTime
        activity.setStartTime(parseLocalDateTime(vo.getStartTime()));
        activity.setEndTime(parseLocalDateTime(vo.getEndTime()));
        activity.setLocation(vo.getLocation());
        activity.setStatus(vo.getStatus());
        return activity;
    }

    /**
     * 安全地将时间字符串转换为 LocalDateTime
     */
    private LocalDateTime parseLocalDateTime(String timeStr) {
        if (StrUtil.isBlank(timeStr)) {
            return null;
        }
        try {
            return LocalDateTime.parse(timeStr, TIME_FORMATTER);
        } catch (Exception e) {
            log.warn("[parseLocalDateTime] 时间格式解析失败: {}", timeStr, e);
            return null;
        }
    }

    @Override
    public void deleteActivity(Long id) {
        validateActivityExists(id);
        activityMapper.deleteById(id);
    }

    @Override
    public void deleteActivityList(List<Long> ids) {
        validateActivityExists(ids);
        activityMapper.deleteByIds(ids);
    }

    private void validateActivityExists(List<Long> ids) {
        List<ActivityDO> list = activityMapper.selectByIds(ids);
        if (CollUtil.isEmpty(list) || list.size() != ids.size()) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
    }

    private void validateActivityExists(Long id) {
        if (activityMapper.selectById(id) == null) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
    }

    @Override
    public ActivityDO getActivity(Long id) {
        return activityMapper.selectById(id);
    }

    @Override
    public PageResult<ActivityDO> getActivityPage(ActivityPageReqVO pageReqVO) {
        return activityMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<ActivityDO> getPublicActivityPage(ActivityPageReqVO pageReqVO) {
        // 公开接口：只查询未删除的活动
        return activityMapper.selectPage(pageReqVO);
    }

    @Override
    public ActivityDO getPublicActivity(Long id) {
        // 公开接口：查询活动详情
        ActivityDO activity = activityMapper.selectById(id);
        if (activity == null) {
            throw exception(ACTIVITY_NOT_EXISTS);
        }
        return activity;
    }

    @Override
    public Long getRegisteredCount(Long activityId) {
        // 查询活动的已报名人数（通过FormSubmission表统计）
        // 需要注入FormSubmissionMapper
        return getRegisteredCountFromSubmission(activityId);
    }

    private Long getRegisteredCountFromSubmission(Long activityId) {
        // 这里需要查询FormSubmission表，统计bizType='activity'且bizId=activityId的记录数
        // 由于循环依赖问题，我们直接在Controller中查询
        return 0L;
    }

}
