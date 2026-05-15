package com.qinlan.module.fabaosi.service.accommodation.audit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditRespVO;

import java.util.List;

/**
 * 住宿审核 Service
 */
public interface AccommodationAuditService {

    /**
     * 获得住宿审核分页
     */
    PageResult<AccommodationAuditRespVO> getAccommodationAuditPage(AccommodationAuditPageReqVO reqVO);

    /**
     * 获得住宿审核列表（用于导出）
     */
    List<AccommodationAuditRespVO> getAccommodationAuditList(AccommodationAuditPageReqVO reqVO);

    /**
     * 获得住宿审核详情
     */
    AccommodationAuditRespVO getAccommodationAuditDetail(Long id);

    /**
     * 审核住宿申请
     *
     * @param id 住宿申请ID
     * @param status 状态：1-已通过，2-已拒绝
     * @param reason 拒绝原因
     * @param addToBlacklist 是否加入黑名单
     */
    void auditAccommodation(Long id, Integer status, String reason, Boolean addToBlacklist);

    /**
     * 批量审核住宿申请
     *
     * @param ids 住宿申请ID列表
     * @param status 状态：1-已通过，2-已拒绝
     * @param reason 拒绝原因
     * @param addToBlacklist 是否加入黑名单
     */
    void batchAuditAccommodation(List<Long> ids, Integer status, String reason, Boolean addToBlacklist);

}
