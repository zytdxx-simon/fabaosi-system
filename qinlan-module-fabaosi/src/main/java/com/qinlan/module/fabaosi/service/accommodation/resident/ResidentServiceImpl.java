package com.qinlan.module.fabaosi.service.accommodation.resident;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.RESIDENT_NOT_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.RESIDENT_IN_USE;

/**
 * 住宿人员档案 Service 实现类
 */
@Service
@Validated
public class ResidentServiceImpl implements ResidentService {

    @Resource
    private ResidentMapper residentMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Override
    public Long createResident(ResidentSaveReqVO reqVO) {
        ResidentDO resident = BeanUtils.toBean(reqVO, ResidentDO.class);
        residentMapper.insert(resident);
        return resident.getId();
    }

    @Override
    public void updateResident(ResidentSaveReqVO reqVO) {
        validateResidentExists(reqVO.getId());
        ResidentDO updateObj = BeanUtils.toBean(reqVO, ResidentDO.class);
        residentMapper.updateById(updateObj);
    }

    @Override
    public void deleteResident(Long id) {
        validateResidentExists(id);
        // 校验是否仍在住
        Long count = bedOccupancyMapper.selectActiveCountByResidentId(id);
        if (count > 0) {
            throw exception(RESIDENT_IN_USE);
        }
        residentMapper.deleteById(id);
    }

    @Override
    public void deleteResidentList(List<Long> ids) {
        for (Long id : ids) {
            deleteResident(id);
        }
    }

    @Override
    public ResidentDO getResident(Long id) {
        return residentMapper.selectById(id);
    }

    @Override
    public PageResult<ResidentDO> getResidentPage(ResidentPageReqVO reqVO) {
        return residentMapper.selectPage(reqVO);
    }

    @Override
    public ResidentDO validateResidentExists(Long id) {
        ResidentDO resident = residentMapper.selectById(id);
        if (resident == null) {
            throw exception(RESIDENT_NOT_EXISTS);
        }
        return resident;
    }

}
