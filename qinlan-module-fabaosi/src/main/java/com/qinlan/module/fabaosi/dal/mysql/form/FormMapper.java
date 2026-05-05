package com.qinlan.module.fabaosi.dal.mysql.form;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FormMapper extends BaseMapperX<FormDO> {

    default PageResult<FormDO> selectPage(FormPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FormDO>()
                .likeIfPresent(FormDO::getName, reqVO.getName())
                .eqIfPresent(FormDO::getFormType, reqVO.getFormType())
                .eqIfPresent(FormDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(FormDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FormDO::getId));
    }

}
