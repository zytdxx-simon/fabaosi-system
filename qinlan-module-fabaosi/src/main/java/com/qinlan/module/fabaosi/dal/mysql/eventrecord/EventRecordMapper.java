package com.qinlan.module.fabaosi.dal.mysql.eventrecord;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.eventrecord.EventRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 大事记录 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface EventRecordMapper extends BaseMapperX<EventRecordDO> {

    default PageResult<EventRecordDO> selectPage(EventRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EventRecordDO>()
                .eqIfPresent(EventRecordDO::getEventDate, reqVO.getEventDate())
                .eqIfPresent(EventRecordDO::getEventType, reqVO.getEventType())
                .likeIfPresent(EventRecordDO::getContent, reqVO.getContent())
                .likeIfPresent(EventRecordDO::getTags, reqVO.getTag())
                .eqIfPresent(EventRecordDO::getStatus, reqVO.getStatus())
                .orderByDesc(EventRecordDO::getEventDate));
    }

}
