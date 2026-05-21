package com.qinlan.module.fabaosi.dal.mysql.volunteer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.volunteer.VolunteerRecruitDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 志工招募 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface VolunteerRecruitMapper extends BaseMapperX<VolunteerRecruitDO> {

    default PageResult<VolunteerRecruitDO> selectPage(VolunteerRecruitPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<VolunteerRecruitDO>()
                .likeIfPresent(VolunteerRecruitDO::getTitle, reqVO.getTitle())
                .eqIfPresent(VolunteerRecruitDO::getVolunteerType, reqVO.getVolunteerType())
                .eqIfPresent(VolunteerRecruitDO::getDepartment, reqVO.getDepartment())
                .likeIfPresent(VolunteerRecruitDO::getAuthor, reqVO.getAuthor())
                .orderByDesc(VolunteerRecruitDO::getId));
    }
}
