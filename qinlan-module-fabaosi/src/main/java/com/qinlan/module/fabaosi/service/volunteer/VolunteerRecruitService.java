package com.qinlan.module.fabaosi.service.volunteer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.volunteer.VolunteerRecruitDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 志工招募 Service 接口
 *
 * @author fabaosi
 */
public interface VolunteerRecruitService {

    /**
     * 创建志工招募
     */
    Long createVolunteerRecruit(@Valid VolunteerRecruitSaveReqVO createReqVO);

    /**
     * 更新志工招募
     */
    void updateVolunteerRecruit(@Valid VolunteerRecruitSaveReqVO updateReqVO);

    /**
     * 删除志工招募
     */
    void deleteVolunteerRecruit(Long id);

    /**
     * 批量删除志工招募
     */
    void deleteVolunteerRecruitListByIds(List<Long> ids);

    /**
     * 获得志工招募
     */
    VolunteerRecruitDO getVolunteerRecruit(Long id);

    /**
     * 获得志工招募分页
     */
    PageResult<VolunteerRecruitDO> getVolunteerRecruitPage(VolunteerRecruitPageReqVO pageReqVO);

}
