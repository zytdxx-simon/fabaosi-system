package com.qinlan.module.fabaosi.dal.mysql.recruitment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.recruitment.RecruitmentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 寺院招聘 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface RecruitmentMapper extends BaseMapperX<RecruitmentDO> {

    default PageResult<RecruitmentDO> selectPage(RecruitmentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RecruitmentDO>()
                .likeIfPresent(RecruitmentDO::getTitle, reqVO.getTitle())
                .eqIfPresent(RecruitmentDO::getRecruitType, reqVO.getRecruitType())
                .eqIfPresent(RecruitmentDO::getDepartment, reqVO.getDepartment())
                .likeIfPresent(RecruitmentDO::getAuthor, reqVO.getAuthor())
                .orderByDesc(RecruitmentDO::getId));
    }
}
