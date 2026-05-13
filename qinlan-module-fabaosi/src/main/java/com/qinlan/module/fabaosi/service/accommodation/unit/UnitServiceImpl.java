package com.qinlan.module.fabaosi.service.accommodation.unit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.UnitMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.UNIT_NOT_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.UNIT_HAS_ROOM;

/**
 * 住宿单元 Service 实现类
 */
@Service
@Validated
public class UnitServiceImpl implements UnitService {

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private RoomMapper roomMapper;

    @Override
    public Long createUnit(UnitSaveReqVO reqVO) {
        UnitDO unit = BeanUtils.toBean(reqVO, UnitDO.class);
        unitMapper.insert(unit);
        return unit.getId();
    }

    @Override
    public void updateUnit(UnitSaveReqVO reqVO) {
        validateUnitExists(reqVO.getId());
        UnitDO updateObj = BeanUtils.toBean(reqVO, UnitDO.class);
        unitMapper.updateById(updateObj);
    }

    @Override
    public void deleteUnit(Long id) {
        validateUnitExists(id);
        Long count = roomMapper.selectCountByUnitId(id);
        if (count > 0) {
            throw exception(UNIT_HAS_ROOM);
        }
        unitMapper.deleteById(id);
    }

    @Override
    public void deleteUnitList(List<Long> ids) {
        for (Long id : ids) {
            deleteUnit(id);
        }
    }

    @Override
    public UnitDO getUnit(Long id) {
        return unitMapper.selectById(id);
    }

    @Override
    public PageResult<UnitDO> getUnitPage(UnitPageReqVO reqVO) {
        return unitMapper.selectPage(reqVO);
    }

    @Override
    public UnitDO validateUnitExists(Long id) {
        UnitDO unit = unitMapper.selectById(id);
        if (unit == null) {
            throw exception(UNIT_NOT_EXISTS);
        }
        return unit;
    }

}
