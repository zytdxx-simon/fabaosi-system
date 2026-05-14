package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.BED_OCCUPANCY_NOT_EXISTS;

/**
 * 床位占用记录 Service 实现类
 */
@Service
@Validated
public class BedOccupancyServiceImpl implements BedOccupancyService {

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private ResidentMapper residentMapper;

    @Override
    public Long createBedOccupancy(BedOccupancySaveReqVO reqVO) {
        BedOccupancyDO occupancy = BeanUtils.toBean(reqVO, BedOccupancyDO.class);
        bedOccupancyMapper.insert(occupancy);
        return occupancy.getId();
    }

    @Override
    public void updateBedOccupancy(BedOccupancySaveReqVO reqVO) {
        validateBedOccupancyExists(reqVO.getId());
        BedOccupancyDO updateObj = BeanUtils.toBean(reqVO, BedOccupancyDO.class);
        bedOccupancyMapper.updateById(updateObj);
    }

    @Override
    public void deleteBedOccupancy(Long id) {
        validateBedOccupancyExists(id);
        bedOccupancyMapper.deleteById(id);
    }

    @Override
    public void deleteBedOccupancyList(List<Long> ids) {
        bedOccupancyMapper.deleteByIds(ids);
    }

    @Override
    public BedOccupancyDO getBedOccupancy(Long id) {
        return bedOccupancyMapper.selectById(id);
    }

    @Override
    public PageResult<BedOccupancyDO> getBedOccupancyPage(BedOccupancyPageReqVO reqVO) {
        PageResult<BedOccupancyDO> pageResult = bedOccupancyMapper.selectPage(reqVO);
        // 填充入住人姓名
        populateResidentNames(pageResult.getList());
        return pageResult;
    }

    /**
     * 批量填充入住人姓名
     */
    private void populateResidentNames(List<BedOccupancyDO> records) {
        Set<Long> residentIds = records.stream()
                .map(BedOccupancyDO::getResidentId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (residentIds.isEmpty()) {
            return;
        }
        List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);
        Map<Long, String> nameMap = residents.stream()
                .collect(Collectors.toMap(ResidentDO::getId, ResidentDO::getName));
        for (BedOccupancyDO record : records) {
            if (record.getResidentId() != null) {
                record.setResidentName(nameMap.get(record.getResidentId()));
            }
        }
    }

    @Override
    public BedOccupancyDO validateBedOccupancyExists(Long id) {
        BedOccupancyDO occupancy = bedOccupancyMapper.selectById(id);
        if (occupancy == null) {
            throw exception(BED_OCCUPANCY_NOT_EXISTS);
        }
        return occupancy;
    }

}
