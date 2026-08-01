package com.qinlan.module.fabaosi.service.eventrecord;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordRespVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.eventrecord.EventRecordDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 大事记录 Service 接口
 *
 * @author 法宝寺
 */
public interface EventRecordService {

    /**
     * 创建大事记录
     */
    Long createEventRecord(@Valid EventRecordSaveReqVO reqVO);

    /**
     * 更新大事记录
     */
    void updateEventRecord(@Valid EventRecordSaveReqVO reqVO);

    /**
     * 删除大事记录
     */
    void deleteEventRecord(Long id);

    /**
     * 获得大事记录
     */
    EventRecordDO getEventRecord(Long id);

    /**
     * 获得大事记录分页
     */
    PageResult<EventRecordDO> getEventRecordPage(EventRecordPageReqVO reqVO);

    /**
     * 导入大事记录列表
     *
     * @param list 大事记录列表
     * @param updateSupport 是否支持更新
     * @return 导入数量
     */
    int importEventRecordList(List<EventRecordRespVO> list, Boolean updateSupport);

    /**
     * 获取大事统计数据
     *
     * @param reqVO 统计查询条件
     * @return 统计结果列表
     */
    List<EventRecordStatisticsRespVO> getEventRecordStatistics(EventRecordStatisticsReqVO reqVO);

    /**
     * 获取去重的事务类型列表
     *
     * @return 事务类型列表
     */
    List<String> getDistinctEventTypes();

}
