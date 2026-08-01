package com.qinlan.module.fabaosi.service.accommodation.unit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 住宿单元 Service
 */
public interface UnitService {

    Long createUnit(@Valid UnitSaveReqVO reqVO);

    void updateUnit(@Valid UnitSaveReqVO reqVO);

    void deleteUnit(Long id);

    void deleteUnitList(List<Long> ids);

    UnitDO getUnit(Long id);

    PageResult<UnitDO> getUnitPage(UnitPageReqVO reqVO);

    UnitDO validateUnitExists(Long id);

}
