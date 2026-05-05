package com.qinlan.module.fabaosi.dal.mysql.form;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormFieldDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface FormFieldMapper extends BaseMapperX<FormFieldDO> {

    default List<FormFieldDO> selectListByFormId(Long formId) {
        return selectList(new LambdaQueryWrapperX<FormFieldDO>()
                .eq(FormFieldDO::getFormId, formId)
                .orderByAsc(FormFieldDO::getSort)
                .orderByAsc(FormFieldDO::getId));
    }

    default int deleteByFormId(Long formId) {
        return delete(new LambdaQueryWrapperX<FormFieldDO>()
                .eq(FormFieldDO::getFormId, formId));
    }

    default Long selectCountByFieldDefIds(Collection<Long> fieldDefIds) {
        return selectCount(new LambdaQueryWrapperX<FormFieldDO>()
                .in(FormFieldDO::getFieldDefId, fieldDefIds));
    }

}
