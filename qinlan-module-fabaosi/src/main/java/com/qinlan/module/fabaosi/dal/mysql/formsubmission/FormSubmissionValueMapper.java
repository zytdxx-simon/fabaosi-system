package com.qinlan.module.fabaosi.dal.mysql.formsubmission;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionValueDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface FormSubmissionValueMapper extends BaseMapperX<FormSubmissionValueDO> {

    default List<FormSubmissionValueDO> selectListBySubmissionIds(Collection<Long> submissionIds) {
        if (submissionIds == null || submissionIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<FormSubmissionValueDO>()
                .in(FormSubmissionValueDO::getSubmissionId, submissionIds));
    }

    default int deleteBySubmissionId(Long submissionId) {
        return delete(new LambdaQueryWrapperX<FormSubmissionValueDO>()
                .eq(FormSubmissionValueDO::getSubmissionId, submissionId));
    }

}
