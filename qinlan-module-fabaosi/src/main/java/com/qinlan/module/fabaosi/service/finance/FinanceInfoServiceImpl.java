package com.qinlan.module.fabaosi.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;
import com.qinlan.module.fabaosi.dal.mysql.finance.FinanceInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.FINANCE_INFO_NOT_EXISTS;

@Service
@Validated
public class FinanceInfoServiceImpl implements FinanceInfoService {

    @Resource
    private FinanceInfoMapper financeInfoMapper;

    @Override
    public Long createFinanceInfo(FinanceInfoSaveReqVO reqVO) {
        FinanceInfoDO financeInfo = BeanUtils.toBean(reqVO, FinanceInfoDO.class);
        if (financeInfo.getStatus() == null) {
            financeInfo.setStatus(0);
        }
        financeInfoMapper.insert(financeInfo);
        return financeInfo.getId();
    }

    @Override
    public void updateFinanceInfo(FinanceInfoSaveReqVO reqVO) {
        validateFinanceInfoExists(reqVO.getId());
        financeInfoMapper.updateById(BeanUtils.toBean(reqVO, FinanceInfoDO.class));
    }

    @Override
    public void deleteFinanceInfo(Long id) {
        validateFinanceInfoExists(id);
        financeInfoMapper.deleteById(id);
    }

    @Override
    public void deleteFinanceInfoList(List<Long> ids) {
        validateFinanceInfoExists(ids);
        financeInfoMapper.deleteByIds(ids);
    }

    @Override
    public FinanceInfoDO getFinanceInfo(Long id) {
        return financeInfoMapper.selectById(id);
    }

    @Override
    public PageResult<FinanceInfoDO> getFinanceInfoPage(FinanceInfoPageReqVO reqVO) {
        return financeInfoMapper.selectPage(reqVO);
    }

    @Override
    public FinanceInfoDO getEnabledFinanceInfo() {
        return financeInfoMapper.selectEnabledFirst();
    }

    private void validateFinanceInfoExists(Long id) {
        if (id == null || financeInfoMapper.selectById(id) == null) {
            throw exception(FINANCE_INFO_NOT_EXISTS);
        }
    }

    private void validateFinanceInfoExists(List<Long> ids) {
        List<FinanceInfoDO> list = financeInfoMapper.selectByIds(ids);
        if (CollUtil.isEmpty(list) || list.size() != ids.size()) {
            throw exception(FINANCE_INFO_NOT_EXISTS);
        }
    }

}
