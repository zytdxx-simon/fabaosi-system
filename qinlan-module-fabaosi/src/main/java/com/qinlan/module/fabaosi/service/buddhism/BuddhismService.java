package com.qinlan.module.fabaosi.service.buddhism;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhism.BuddhismDO;

import java.util.List;

public interface BuddhismService {

    Long createBuddhism(BuddhismSaveReqVO reqVO);

    void updateBuddhism(BuddhismSaveReqVO reqVO);

    void deleteBuddhism(Long id);

    void deleteBuddhismList(List<Long> ids);

    BuddhismDO getBuddhism(Long id);

    PageResult<BuddhismDO> getBuddhismPage(BuddhismPageReqVO reqVO);

    List<BuddhismDO> getPublicBuddhismList();

    BuddhismDO getPublicBuddhism(Long id);

}
