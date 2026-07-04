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
     * @param roomId 分配的房间ID（通过时可选）
     * @param liveBeginDate 入住开始时间
     * @param liveEndDate 预计离开时间
     */
    void auditAccommodation(Long id, Integer status, String reason, Boolean addToBlacklist, Long roomId,
                           java.time.LocalDate liveBeginDate, java.time.LocalDate liveEndDate);

    /**
     * 获取空闲房间列表（根据性别过滤）
     *
     * @param gender 性别：MAN-男 WOMAN-女
     * @return 空闲房间列表
     */
    List<AccommodationAuditRespVO.RoomInfoVO> getAvailableRooms(String gender, String startDate, String endDate);

    /**
     * 批量审核住宿申请
     *
     * @param ids 住宿申请ID列表
     * @param status 状态：1-已通过，2-已拒绝
     * @param reason 拒绝原因
     * @param addToBlacklist 是否加入黑名单
     */
    void batchAuditAccommodation(List<Long> ids, Integer status, String reason, Boolean addToBlacklist);

    /**
     * 获取待审核的住宿申请列表（用于床位管理入住）
     *
     * @param gender 性别过滤：MAN-男 WOMAN-女
     * @return 待审核的住宿申请列表
     */
    List<AccommodationAuditRespVO> getPendingAuditListForCheckIn(String gender);

}
