package com.qinlan.module.fabaosi.dal.mysql.formfield;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 基础字段定义 Mapper。
 */
@Mapper
public interface FormFieldDefMapper extends BaseMapperX<FormFieldDefDO> {

    default FormFieldDefDO selectByFieldCode(String fieldCode) {
        return selectOne(FormFieldDefDO::getFieldCode, fieldCode);
    }

    default List<FormFieldDefDO> selectListByEnabled() {
        return selectList(new LambdaQueryWrapperX<FormFieldDefDO>()
                .eq(FormFieldDefDO::getStatus, 0)
                .orderByAsc(FormFieldDefDO::getSort)
                .orderByDesc(FormFieldDefDO::getId));
    }

    default PageResult<FormFieldDefDO> selectPage(FormFieldDefPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FormFieldDefDO>()
                .likeIfPresent(FormFieldDefDO::getLabel, reqVO.getLabel())
                .likeIfPresent(FormFieldDefDO::getFieldCode, reqVO.getFieldCode())
                .eqIfPresent(FormFieldDefDO::getWidgetType, reqVO.getWidgetType())
                .eqIfPresent(FormFieldDefDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(FormFieldDefDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(FormFieldDefDO::getSort)
                .orderByDesc(FormFieldDefDO::getId));
    }

}
