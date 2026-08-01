package com.qinlan.module.fabaosi.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;

import java.util.List;

public interface FinanceInfoService {

    Long createFinanceInfo(FinanceInfoSaveReqVO reqVO);

    void updateFinanceInfo(FinanceInfoSaveReqVO reqVO);

    void deleteFinanceInfo(Long id);

    void deleteFinanceInfoList(List<Long> ids);

    FinanceInfoDO getFinanceInfo(Long id);

    PageResult<FinanceInfoDO> getFinanceInfoPage(FinanceInfoPageReqVO reqVO);

    FinanceInfoDO getEnabledFinanceInfo();

}
