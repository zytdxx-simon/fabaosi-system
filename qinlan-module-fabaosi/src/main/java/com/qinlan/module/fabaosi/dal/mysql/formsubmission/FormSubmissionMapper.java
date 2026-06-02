package com.qinlan.module.fabaosi.dal.mysql.formsubmission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;

@Mapper
public interface FormSubmissionMapper extends BaseMapperX<FormSubmissionDO> {

    default PageResult<FormSubmissionDO> selectPage(FormSubmissionPageReqVO reqVO,
                                                    Collection<Long> filteredIdsOrNull) {
        LambdaQueryWrapperX<FormSubmissionDO> wrapper = new LambdaQueryWrapperX<FormSubmissionDO>()
                .eqIfPresent(FormSubmissionDO::getFormId, reqVO.getFormId())
                .eqIfPresent(FormSubmissionDO::getBizType, reqVO.getBizType())
                .eqIfPresent(FormSubmissionDO::getBizId, reqVO.getBizId())
                .eqIfPresent(FormSubmissionDO::getSubmitterUserId, reqVO.getSubmitterUserId())
                .betweenIfPresent(FormSubmissionDO::getSubmitTime, reqVO.getSubmitTime())
                .orderByDesc(FormSubmissionDO::getId);
        if (filteredIdsOrNull != null) {
            if (filteredIdsOrNull.isEmpty()) {
                // 无匹配
                PageResult<FormSubmissionDO> empty = new PageResult<>();
                empty.setList(java.util.Collections.emptyList());
                empty.setTotal(0L);
                return empty;
            }
            wrapper.in(FormSubmissionDO::getId, filteredIdsOrNull);
        }
        return selectPage(reqVO, wrapper);
    }

}
