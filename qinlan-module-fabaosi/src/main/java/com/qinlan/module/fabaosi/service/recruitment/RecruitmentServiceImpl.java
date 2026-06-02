package com.qinlan.module.fabaosi.service.recruitment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.recruitment.RecruitmentDO;
import com.qinlan.module.fabaosi.dal.mysql.recruitment.RecruitmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 寺院招聘 Service 实现类
 *
 * @author fabaosi
 */
@Service
@Validated
public class RecruitmentServiceImpl implements RecruitmentService {

    @Resource
    private RecruitmentMapper recruitmentMapper;

    @Override
    public Long createRecruitment(RecruitmentSaveReqVO createReqVO) {
        // 插入
        RecruitmentDO recruitment = new RecruitmentDO();
        recruitment.setTitle(createReqVO.getTitle());
        recruitment.setAuthor(createReqVO.getAuthor());
        recruitment.setPublishTime(createReqVO.getPublishTime());
        recruitment.setDepartment(createReqVO.getDepartment());
        recruitment.setRecruitType(createReqVO.getRecruitType());
        recruitment.setSalary(createReqVO.getSalary());
        recruitment.setContent(createReqVO.getContent());
        recruitment.setFormId(createReqVO.getFormId());
        recruitment.setStatus("ENABLE");
        
        recruitmentMapper.insert(recruitment);
        
        // 返回
        return recruitment.getId();
    }

    @Override
    public void updateRecruitment(RecruitmentSaveReqVO updateReqVO) {
        // 校验存在
        validateRecruitmentExists(updateReqVO.getId());
        
        // 更新
        RecruitmentDO updateObj = new RecruitmentDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setTitle(updateReqVO.getTitle());
        updateObj.setAuthor(updateReqVO.getAuthor());
        updateObj.setPublishTime(updateReqVO.getPublishTime());
        updateObj.setDepartment(updateReqVO.getDepartment());
        updateObj.setRecruitType(updateReqVO.getRecruitType());
        updateObj.setSalary(updateReqVO.getSalary());
        updateObj.setContent(updateReqVO.getContent());
        updateObj.setFormId(updateReqVO.getFormId());
        
        recruitmentMapper.updateById(updateObj);
    }

    @Override
    public void deleteRecruitment(Long id) {
        // 校验存在
        validateRecruitmentExists(id);
        
        // 删除
        recruitmentMapper.deleteById(id);
    }

    @Override
    public void deleteRecruitmentListByIds(List<Long> ids) {
        recruitmentMapper.deleteBatchIds(ids);
    }

    @Override
    public RecruitmentDO getRecruitment(Long id) {
        return recruitmentMapper.selectById(id);
    }

    @Override
    public PageResult<RecruitmentDO> getRecruitmentPage(RecruitmentPageReqVO pageReqVO) {
        return recruitmentMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateRecruitmentStatus(Long id, String status) {
        // 校验存在
        validateRecruitmentExists(id);
        // 更新状态
        RecruitmentDO updateObj = new RecruitmentDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        recruitmentMapper.updateById(updateObj);
    }

    private void validateRecruitmentExists(Long id) {
        if (recruitmentMapper.selectById(id) == null) {
            throw exception(RECRUITMENT_NOT_EXISTS);
        }
    }

}
