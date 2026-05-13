package com.qinlan.module.fabaosi.service.accommodation.bed;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 住宿床位 Service 实现类
 */
@Service
@Validated
public class BedServiceImpl implements BedService {

    @Resource
    private BedMapper bedMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Override
    public Long createBed(BedSaveReqVO reqVO) {
        BedDO bed = BeanUtils.toBean(reqVO, BedDO.class);
        // 新建床位默认为空闲
        bed.setStatus(0);
        bedMapper.insert(bed);
        return bed.getId();
    }

    @Override
    public void updateBed(BedSaveReqVO reqVO) {
        validateBedExists(reqVO.getId());
        BedDO updateObj = BeanUtils.toBean(reqVO, BedDO.class);
        bedMapper.updateById(updateObj);
    }

    @Override
    public void deleteBed(Long id) {
        BedDO bed = validateBedExists(id);
        // 校验床位未被占用
        if (bed.getStatus() != null && bed.getStatus() == 1) {
            throw exception(BED_OCCUPIED);
        }
        bedMapper.deleteById(id);
    }

    @Override
    public void deleteBedList(List<Long> ids) {
        for (Long id : ids) {
            deleteBed(id);
        }
    }

    @Override
    public BedDO getBed(Long id) {
        return bedMapper.selectById(id);
    }

    @Override
    public PageResult<BedDO> getBedPage(BedPageReqVO reqVO) {
        return bedMapper.selectPage(reqVO);
    }

    @Override
    public BedDO validateBedExists(Long id) {
        BedDO bed = bedMapper.selectById(id);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        return bed;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long bedId, Long residentId, LocalDateTime checkInTime, String remark) {
        BedDO bed = validateBedExists(bedId);
        // 校验床位状态
        if (bed.getStatus() != null && bed.getStatus() == 2) {
            throw exception(BED_DISABLED);
        }
        if (bed.getStatus() != null && bed.getStatus() == 1) {
            throw exception(BED_ALREADY_OCCUPIED);
        }
        // 更新床位快照
        BedDO updateObj = new BedDO();
        updateObj.setId(bedId);
        updateObj.setCurrentResidentId(residentId);
        updateObj.setCurrentCheckInTime(checkInTime);
        updateObj.setStatus(1);
        bedMapper.updateById(updateObj);
        // 创建占用记录
        BedOccupancyDO occupancy = new BedOccupancyDO();
        occupancy.setBedId(bedId);
        occupancy.setResidentId(residentId);
        occupancy.setCheckInTime(checkInTime);
        occupancy.setStatus(0);
        occupancy.setRemark(remark);
        bedOccupancyMapper.insert(occupancy);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long bedId, LocalDateTime checkOutTime, String remark) {
        BedDO bed = validateBedExists(bedId);
        // 校验床位当前是否有人
        if (bed.getCurrentResidentId() == null) {
            throw exception(BED_NOT_OCCUPIED);
        }
        // 更新床位快照
        BedDO updateObj = new BedDO();
        updateObj.setId(bedId);
        updateObj.setCurrentResidentId(null);
        updateObj.setCurrentCheckInTime(null);
        updateObj.setStatus(0);
        bedMapper.updateById(updateObj);
        // 更新占用记录为已退
        bedOccupancyMapper.updateActiveToCheckedOut(bedId, checkOutTime, remark);
    }

}
