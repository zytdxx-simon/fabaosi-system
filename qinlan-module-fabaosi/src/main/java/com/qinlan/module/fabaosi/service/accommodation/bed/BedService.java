package com.qinlan.module.fabaosi.service.accommodation.bed;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 住宿床位 Service
 */
public interface BedService {

    Long createBed(@Valid BedSaveReqVO reqVO);

    void updateBed(@Valid BedSaveReqVO reqVO);

    void deleteBed(Long id);

    void deleteBedList(List<Long> ids);

    BedDO getBed(Long id);

    PageResult<BedDO> getBedPage(BedPageReqVO reqVO);

    BedDO validateBedExists(Long id);

    /**
     * 入住：更新床位快照 + 创建占用记录
     *
     * @param bedId      床位编号
     * @param residentId 人员编号
     * @param checkInTime 入住时间
     * @param expectedCheckOutTime 预计离开时间（选填）
     * @param remark      备注
     */
    void checkIn(Long bedId, Long residentId, LocalDateTime checkInTime, LocalDateTime expectedCheckOutTime, String remark);

    /**
     * 退房：更新床位快照 + 更新占用记录状态
     *
     * @param bedId        床位编号
     * @param checkOutTime 退房时间
     * @param remark       备注
     */
    void checkOut(Long bedId, LocalDateTime checkOutTime, String remark);

    /**
     * 标记打扫完成：将待打扫状态改为空闲
     *
     * @param bedId 床位编号
     */
    void markCleaned(Long bedId);

}
