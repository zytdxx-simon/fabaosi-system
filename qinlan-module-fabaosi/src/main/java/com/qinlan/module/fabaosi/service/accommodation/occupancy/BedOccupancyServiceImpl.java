package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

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
        return bedOccupancyMapper.selectPage(reqVO);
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
