package com.qinlan.module.fabaosi.service.buddhismactivity;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity.BuddhismActivityDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 佛事活动 Service 接口
 *
 * @author fabaosi
 */
public interface BuddhismActivityService {

    /**
     * 创建佛事活动
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createBuddhismActivity(@Valid BuddhismActivitySaveReqVO createReqVO);

    /**
     * 更新佛事活动
     *
     * @param updateReqVO 更新信息
     */
    void updateBuddhismActivity(@Valid BuddhismActivitySaveReqVO updateReqVO);

    /**
     * 删除佛事活动
     *
     * @param id 编号
     */
    void deleteBuddhismActivity(Long id);

    /**
     * 批量删除佛事活动
     *
     * @param ids 编号列表
     */
    void deleteBuddhismActivityListByIds(List<Long> ids);

    /**
     * 获得佛事活动
     *
     * @param id 编号
     * @return 佛事活动
     */
    BuddhismActivityDO getBuddhismActivity(Long id);

    /**
     * 获得佛事活动分页
     *
     * @param pageReqVO 分页查询
     * @return 佛事活动分页
     */
    PageResult<BuddhismActivityDO> getBuddhismActivityPage(BuddhismActivityPageReqVO pageReqVO);

    /**
     * 获取佛事活动列表（移动端公开接口）
     *
     * @return 佛事活动列表
     */
    List<BuddhismActivityDO> getBuddhismActivityList();

}
