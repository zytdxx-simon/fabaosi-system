package com.qinlan.module.fabaosi.service.recruitment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.recruitment.RecruitmentDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 寺院招聘 Service 接口
 *
 * @author fabaosi
 */
public interface RecruitmentService {

    /**
     * 创建寺院招聘
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRecruitment(@Valid RecruitmentSaveReqVO createReqVO);

    /**
     * 更新寺院招聘
     *
     * @param updateReqVO 更新信息
     */
    void updateRecruitment(@Valid RecruitmentSaveReqVO updateReqVO);

    /**
     * 删除寺院招聘
     *
     * @param id 编号
     */
    void deleteRecruitment(Long id);

    /**
     * 批量删除寺院招聘
     *
     * @param ids 编号列表
     */
    void deleteRecruitmentListByIds(List<Long> ids);

    /**
     * 获得寺院招聘
     *
     * @param id 编号
     * @return 寺院招聘
     */
    RecruitmentDO getRecruitment(Long id);

    /**
     * 获得寺院招聘分页
     *
     * @param pageReqVO 分页查询
     * @return 寺院招聘分页
     */
    PageResult<RecruitmentDO> getRecruitmentPage(RecruitmentPageReqVO pageReqVO);

    /**
     * 更新寺院招聘状态（启用/停用）
     *
     * @param id 编号
     * @param status 状态（ENABLE-启用 / DISABLE-停用）
     */
    void updateRecruitmentStatus(Long id, String status);

}
