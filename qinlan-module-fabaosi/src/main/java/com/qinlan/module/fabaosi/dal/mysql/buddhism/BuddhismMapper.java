package com.qinlan.module.fabaosi.dal.mysql.buddhism;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhism.BuddhismDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BuddhismMapper extends BaseMapperX<BuddhismDO> {

    default PageResult<BuddhismDO> selectPage(BuddhismPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BuddhismDO>()
                .likeIfPresent(BuddhismDO::getTitle, reqVO.getTitle())
                .eqIfPresent(BuddhismDO::getType, reqVO.getType())
                .eqIfPresent(BuddhismDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BuddhismDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(BuddhismDO::getSort)
                .orderByDesc(BuddhismDO::getId));
    }

    default List<BuddhismDO> selectEnabledList() {
        return selectList(Wrappers.<BuddhismDO>lambdaQuery()
                .eq(BuddhismDO::getStatus, 0)
                .orderByAsc(BuddhismDO::getSort)
                .orderByDesc(BuddhismDO::getId));
    }

}
