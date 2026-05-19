package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 住宿人员档案 Mapper
 */
@Mapper
public interface ResidentMapper extends BaseMapperX<ResidentDO> {

    default PageResult<ResidentDO> selectPage(ResidentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ResidentDO>()
                .likeIfPresent(ResidentDO::getName, reqVO.getName())
                .eqIfPresent(ResidentDO::getGender, reqVO.getGender())
                .likeIfPresent(ResidentDO::getIdCard, reqVO.getIdCard())
                .likeIfPresent(ResidentDO::getPhone, reqVO.getPhone())
                .eqIfPresent(ResidentDO::getCategory, reqVO.getCategory())
                .eqIfPresent(ResidentDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(ResidentDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ResidentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ResidentDO::getId));
    }

    default ResidentDO selectByIdCard(String idCard) {
        return selectOne(ResidentDO::getIdCard, idCard);
    }

    default ResidentDO selectBySourceSubmissionId(Long sourceSubmissionId) {
        return selectOne(ResidentDO::getSourceSubmissionId, sourceSubmissionId);
    }

    default List<ResidentDO> selectListByIds(Collection<Long> ids) {
        return selectList(new LambdaQueryWrapperX<ResidentDO>()
                .inIfPresent(ResidentDO::getId, ids));
    }

}
