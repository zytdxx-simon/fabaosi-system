package com.qinlan.module.fabaosi.service.volunteer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.volunteer.VolunteerRecruitDO;
import com.qinlan.module.fabaosi.dal.mysql.volunteer.VolunteerRecruitMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.VOLUNTEER_RECRUIT_NOT_EXISTS;

/**
 * 志工招募 Service 实现类
 *
 * @author fabaosi
 */
@Service
@Validated
public class VolunteerRecruitServiceImpl implements VolunteerRecruitService {

    @Resource
    private VolunteerRecruitMapper volunteerRecruitMapper;

    @Override
    public Long createVolunteerRecruit(VolunteerRecruitSaveReqVO createReqVO) {
        VolunteerRecruitDO recruit = new VolunteerRecruitDO();
        recruit.setTitle(createReqVO.getTitle());
        recruit.setAuthor(createReqVO.getAuthor());
        recruit.setPublishTime(createReqVO.getPublishTime());
        recruit.setDepartment(createReqVO.getDepartment());
        recruit.setContent(createReqVO.getContent());
        recruit.setFormId(createReqVO.getFormId());
        recruit.setVolunteerType(createReqVO.getVolunteerType());

        volunteerRecruitMapper.insert(recruit);
        return recruit.getId();
    }

    @Override
    public void updateVolunteerRecruit(VolunteerRecruitSaveReqVO updateReqVO) {
        validateVolunteerRecruitExists(updateReqVO.getId());

        VolunteerRecruitDO updateObj = new VolunteerRecruitDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setTitle(updateReqVO.getTitle());
        updateObj.setAuthor(updateReqVO.getAuthor());
        updateObj.setPublishTime(updateReqVO.getPublishTime());
        updateObj.setDepartment(updateReqVO.getDepartment());
        updateObj.setContent(updateReqVO.getContent());
        updateObj.setFormId(updateReqVO.getFormId());
        updateObj.setVolunteerType(updateReqVO.getVolunteerType());

        volunteerRecruitMapper.updateById(updateObj);
    }

    @Override
    public void deleteVolunteerRecruit(Long id) {
        validateVolunteerRecruitExists(id);
        volunteerRecruitMapper.deleteById(id);
    }

    @Override
    public void deleteVolunteerRecruitListByIds(List<Long> ids) {
        volunteerRecruitMapper.deleteBatchIds(ids);
    }

    @Override
    public VolunteerRecruitDO getVolunteerRecruit(Long id) {
        return volunteerRecruitMapper.selectById(id);
    }

    @Override
    public PageResult<VolunteerRecruitDO> getVolunteerRecruitPage(VolunteerRecruitPageReqVO pageReqVO) {
        return volunteerRecruitMapper.selectPage(pageReqVO);
    }

    private void validateVolunteerRecruitExists(Long id) {
        if (volunteerRecruitMapper.selectById(id) == null) {
            throw exception(VOLUNTEER_RECRUIT_NOT_EXISTS);
        }
    }

}
