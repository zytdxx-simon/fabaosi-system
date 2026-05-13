package com.qinlan.module.fabaosi.service.accommodation.resident;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 住宿人员档案 Service
 */
public interface ResidentService {

    Long createResident(@Valid ResidentSaveReqVO reqVO);

    void updateResident(@Valid ResidentSaveReqVO reqVO);

    void deleteResident(Long id);

    void deleteResidentList(List<Long> ids);

    ResidentDO getResident(Long id);

    PageResult<ResidentDO> getResidentPage(ResidentPageReqVO reqVO);

    ResidentDO validateResidentExists(Long id);

}
