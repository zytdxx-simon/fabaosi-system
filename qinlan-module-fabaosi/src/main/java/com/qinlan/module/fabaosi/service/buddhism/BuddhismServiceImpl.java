package com.qinlan.module.fabaosi.service.buddhism;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhism.BuddhismDO;
import com.qinlan.module.fabaosi.dal.mysql.buddhism.BuddhismMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.BUDDHISM_NOT_EXISTS;

@Service
@Validated
public class BuddhismServiceImpl implements BuddhismService {

    @Resource
    private BuddhismMapper buddhismMapper;

    @Override
    public Long createBuddhism(BuddhismSaveReqVO reqVO) {
        BuddhismDO buddhism = BeanUtils.toBean(reqVO, BuddhismDO.class);
        if (buddhism.getShowFinance() == null) {
            buddhism.setShowFinance(true);
        }
        if (buddhism.getStatus() == null) {
            buddhism.setStatus(0);
        }
        if (buddhism.getSort() == null) {
            buddhism.setSort(0);
        }
        buddhismMapper.insert(buddhism);
        return buddhism.getId();
    }

    @Override
    public void updateBuddhism(BuddhismSaveReqVO reqVO) {
        validateBuddhismExists(reqVO.getId());
        BuddhismDO updateObj = BeanUtils.toBean(reqVO, BuddhismDO.class);
        buddhismMapper.updateById(updateObj);
    }

    @Override
    public void deleteBuddhism(Long id) {
        validateBuddhismExists(id);
        buddhismMapper.deleteById(id);
    }

    @Override
    public void deleteBuddhismList(List<Long> ids) {
        validateBuddhismExists(ids);
        buddhismMapper.deleteByIds(ids);
    }

    @Override
    public BuddhismDO getBuddhism(Long id) {
        return buddhismMapper.selectById(id);
    }

    @Override
    public PageResult<BuddhismDO> getBuddhismPage(BuddhismPageReqVO reqVO) {
        return buddhismMapper.selectPage(reqVO);
    }

    @Override
    public List<BuddhismDO> getPublicBuddhismList() {
        return buddhismMapper.selectEnabledList();
    }

    @Override
    public BuddhismDO getPublicBuddhism(Long id) {
        BuddhismDO buddhism = buddhismMapper.selectById(id);
        if (buddhism == null || !Integer.valueOf(0).equals(buddhism.getStatus())) {
            throw exception(BUDDHISM_NOT_EXISTS);
        }
        return buddhism;
    }

    private void validateBuddhismExists(Long id) {
        if (id == null || buddhismMapper.selectById(id) == null) {
            throw exception(BUDDHISM_NOT_EXISTS);
        }
    }

    private void validateBuddhismExists(List<Long> ids) {
        List<BuddhismDO> list = buddhismMapper.selectByIds(ids);
        if (CollUtil.isEmpty(list) || list.size() != ids.size()) {
            throw exception(BUDDHISM_NOT_EXISTS);
        }
    }

}
