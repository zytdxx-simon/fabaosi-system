package com.qinlan.module.fabaosi.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FinanceInfoMapper extends BaseMapperX<FinanceInfoDO> {

    default PageResult<FinanceInfoDO> selectPage(FinanceInfoPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FinanceInfoDO>()
                .likeIfPresent(FinanceInfoDO::getContactName, reqVO.getContactName())
                .likeIfPresent(FinanceInfoDO::getAccountName, reqVO.getAccountName())
                .eqIfPresent(FinanceInfoDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(FinanceInfoDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FinanceInfoDO::getId));
    }

    default FinanceInfoDO selectEnabledFirst() {
        return selectOne(Wrappers.<FinanceInfoDO>lambdaQuery()
                .eq(FinanceInfoDO::getStatus, 0)
                .orderByDesc(FinanceInfoDO::getId)
                .last("LIMIT 1"));
    }

}
