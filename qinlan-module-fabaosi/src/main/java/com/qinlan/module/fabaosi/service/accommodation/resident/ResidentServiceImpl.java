package com.qinlan.module.fabaosi.service.accommodation.resident;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import com.qinlan.module.fabaosi.enums.ResidentStatusEnum;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    @Resource
    private BedMapper bedMapper;

    @Resource
    private AppUserMapper appUserMapper;

    @Override
    public Long createResident(ResidentSaveReqVO reqVO) {
        ResidentDO resident = BeanUtils.toBean(reqVO, ResidentDO.class);
        
        // 设置默认状态
        if (resident.getStatus() == null) {
            resident.setStatus(ResidentStatusEnum.PENDING);
        }
        
        // 设置默认来源：如果没有指定来源，默认为手动建档
        if (resident.getSourceType() == null) {
            resident.setSourceType("MANUAL");
        }
        
        // 手动建档时，sourceSubmissionId应为null
        if ("MANUAL".equals(resident.getSourceType())) {
            resident.setSourceSubmissionId(null);
        }
        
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
        ResidentDO resident = residentMapper.selectById(id);
        if (resident != null) {
            // 填充当前床位ID
            List<BedDO> occupiedBeds = bedMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BedDO>()
                    .eq(BedDO::getStatus, 1)
                    .isNotNull(BedDO::getCurrentResidentId));
            Map<Long, Long> residentToBedMap = occupiedBeds.stream()
                    .collect(Collectors.toMap(BedDO::getCurrentResidentId, BedDO::getId, (existing, duplicate) -> existing));
            resident.setCurrentBedId(residentToBedMap.get(resident.getId()));
        }
        return resident;
    }

    @Override
    public PageResult<ResidentDO> getResidentPage(ResidentPageReqVO reqVO) {
        PageResult<ResidentDO> pageResult = residentMapper.selectPage(reqVO);
        // 填充当前床位ID
        populateCurrentBedId(pageResult.getList());
        return pageResult;
    }

    /**
     * 批量填充当前床位ID
     */
    private void populateCurrentBedId(List<ResidentDO> residents) {
        if (residents.isEmpty()) {
            return;
        }
        // 查询所有在住状态的床位（status=OCCUPIED），获取 currentResidentId
        List<BedDO> occupiedBeds = bedMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BedDO>()
                .eq(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                .isNotNull(BedDO::getCurrentResidentId));
        Map<Long, Long> residentToBedMap = occupiedBeds.stream()
                .collect(Collectors.toMap(BedDO::getCurrentResidentId, BedDO::getId, (existing, duplicate) -> existing));
        
        // 填充 currentBedId
        for (ResidentDO resident : residents) {
            resident.setCurrentBedId(residentToBedMap.get(resident.getId()));
        }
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
