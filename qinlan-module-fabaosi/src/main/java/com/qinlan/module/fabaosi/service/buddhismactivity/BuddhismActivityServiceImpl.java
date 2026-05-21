package com.qinlan.module.fabaosi.service.buddhismactivity;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity.BuddhismActivityDO;
import com.qinlan.module.fabaosi.dal.mysql.buddhismactivity.BuddhismActivityMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 佛事活动 Service 实现类
 *
 * @author fabaosi
 */
@Service
@Validated
public class BuddhismActivityServiceImpl implements BuddhismActivityService {

    @Resource
    private BuddhismActivityMapper buddhismActivityMapper;

    @Override
    public Long createBuddhismActivity(BuddhismActivitySaveReqVO createReqVO) {
        // 校验结束时间不能早于开始时间
        validateEndTime(createReqVO.getStartTime(), createReqVO.getEndTime());
        
        // 插入
        BuddhismActivityDO buddhismActivity = BuddhismActivityDO.builder()
                .title(createReqVO.getTitle())
                .buddhismType(createReqVO.getBuddhismType())
                .author(createReqVO.getAuthor())
                .startTime(createReqVO.getStartTime())
                .endTime(createReqVO.getEndTime())
                .coverImage(createReqVO.getCoverImage())
                .content(createReqVO.getContent())
                .registrationFormId(createReqVO.getRegistrationFormId())
                .showFinance(createReqVO.getShowFinance())
                .build();
        buddhismActivityMapper.insert(buddhismActivity);
        
        // 返回
        return buddhismActivity.getId();
    }

    @Override
    public void updateBuddhismActivity(BuddhismActivitySaveReqVO updateReqVO) {
        // 校验存在
        validateBuddhismActivityExists(updateReqVO.getId());
        
        // 校验结束时间不能早于开始时间
        validateEndTime(updateReqVO.getStartTime(), updateReqVO.getEndTime());
        
        // 更新
        BuddhismActivityDO updateObj = BuddhismActivityDO.builder()
                .id(updateReqVO.getId())
                .title(updateReqVO.getTitle())
                .buddhismType(updateReqVO.getBuddhismType())
                .author(updateReqVO.getAuthor())
                .startTime(updateReqVO.getStartTime())
                .endTime(updateReqVO.getEndTime())
                .coverImage(updateReqVO.getCoverImage())
                .content(updateReqVO.getContent())
                .registrationFormId(updateReqVO.getRegistrationFormId())
                .showFinance(updateReqVO.getShowFinance())
                .build();
        buddhismActivityMapper.updateById(updateObj);
    }

    @Override
    public void deleteBuddhismActivity(Long id) {
        // 校验存在
        validateBuddhismActivityExists(id);
        
        // 删除
        buddhismActivityMapper.deleteById(id);
    }

    @Override
    public void deleteBuddhismActivityListByIds(List<Long> ids) {
        // 删除
        buddhismActivityMapper.deleteByIds(ids);
    }

    @Override
    public BuddhismActivityDO getBuddhismActivity(Long id) {
        return buddhismActivityMapper.selectById(id);
    }

    @Override
    public PageResult<BuddhismActivityDO> getBuddhismActivityPage(BuddhismActivityPageReqVO pageReqVO) {
        return buddhismActivityMapper.selectPage(pageReqVO);
    }

    @Override
    public List<BuddhismActivityDO> getBuddhismActivityList() {
        return buddhismActivityMapper.selectList();
    }

    private void validateBuddhismActivityExists(Long id) {
        if (buddhismActivityMapper.selectById(id) == null) {
            throw exception(BUDDHISM_ACTIVITY_NOT_EXISTS);
        }
    }

    private void validateEndTime(LocalDate startTime, LocalDate endTime) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw exception(BUDDHISM_ACTIVITY_END_TIME_BEFORE_START_TIME);
        }
    }

}
