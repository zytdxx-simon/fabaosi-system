package com.qinlan.module.fabaosi.service.formsubmission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionAdminSubmitReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import org.springframework.web.multipart.MultipartFile;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppSubmissionStatusRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

public interface FormSubmissionService {

    /** 提交表单（写主表 + EAV 明细）. */
    Long submit(@Valid FormSubmissionSubmitReqVO reqVO);

    /** 管理后台手动添加报名（跳过登录/去重/黑名单/人数限制校验，默认审核通过）. */
    Long adminSubmit(@Valid FormSubmissionAdminSubmitReqVO reqVO);

    /** 下载导入模板 Excel（含中文表头和隐藏映射 sheet）. */
    void downloadImportTemplate(Long formId, HttpServletResponse response) throws IOException;

    /** 导入 Excel 报名数据（默认审核通过）. */
    int importExcel(MultipartFile file, Long formId, String bizType, Long bizId) throws IOException;

    /** 获取提交（含字段值）. */
    FormSubmissionRespVO getSubmissionDetail(Long id);

    /** 删除提交（连同明细）. */
    void deleteSubmission(Long id);

    /** 分页查询，支持按字段值搜索. */
    PageResult<FormSubmissionRespVO> getSubmissionPage(FormSubmissionPageReqVO reqVO);

    /** 导出（动态列）. */
    void exportSubmissionExcel(FormSubmissionPageReqVO reqVO, HttpServletResponse response) throws IOException;

    FormSubmissionDO getSubmission(Long id);

    /** 检查姓名是否已报名. */
    boolean checkDuplicateName(Long formId, String bizType, Long bizId, String name);

    /** 检查当前用户是否已提交（按userId+bizType+bizId）. */
    boolean checkSubmitted(Long formId, String bizType, Long bizId);

    /** 更新报名状态. */
    void updateSubmissionStatus(Long id, Integer status);
    
    /** 更新报名状态（支持拒绝原因和黑名单）. */
    void updateSubmissionStatus(Long id, Integer status, String reason, Boolean addToBlacklist, Long activityId);

    /** 批量更新报名状态 */
    void batchUpdateSubmissionStatus(List<Long> ids, Integer status, String reason, Boolean addToBlacklist, Long activityId);

    /** 查询当前用户的报名记录（移动端我的报名） */
    List<AppMySubmissionRespVO> getMySubmissions(Long userId, Integer pageSize);

    /**
     * 获取我的报名详情
     *
     * @param submissionId 提交ID
     * @param userId 用户ID
     * @return 报名详情
     */
    AppMySubmissionDetailRespVO getMySubmissionDetail(Long submissionId, Long userId);

    /**
     * 获取我的住宿申请列表
     *
     * @param userId 用户ID
     * @param pageSize 每页数量
     * @return 住宿申请列表
     */
    List<AppMyAccommodationRespVO> getMyAccommodations(Long userId, Integer pageSize);

    /**
     * 获取住宿申请详情
     *
     * @param id 提交ID
     * @param userId 用户ID
     * @return 住宿申请详情
     */
    AppMyAccommodationDetailRespVO getMyAccommodationDetail(Long id, Long userId);

    /** 处理完成表单提交（设置状态为已完成+备注）. */
    void completeSubmission(Long id, String remark);

    /**
     * 获取当前用户在指定业务下的报名提交状态
     *
     * @param bizType 业务类型
     * @param bizId 业务ID
     * @return 提交状态信息（未提交时 submitted=false）
     */
    AppSubmissionStatusRespVO getSubmissionStatus(String bizType, Long bizId);

    /**
     * 更新报名字段值
     *
     * @param submissionId 报名ID
     * @param fieldCode 字段编码
     * @param value 字段值
     */
    void updateSubmissionFieldValue(Long submissionId, String fieldCode, String value);

    /**
     * 获取我的助念申请列表
     *
     * @param userId 用户ID
     * @param pageSize 每页数量
     * @return 助念申请列表
     */
    List<AppMyZhunianRespVO> getMyZhunianList(Long userId, Integer pageSize);

    /**
     * 获取助念申请详情
     *
     * @param id 提交ID
     * @param userId 用户ID
     * @return 助念申请详情
     */
    AppMyZhunianDetailRespVO getMyZhunianDetail(Long id, Long userId);

    /**
     * 获取我的寺务上报列表
     *
     * @param userId 用户ID
     * @param pageSize 每页数量
     * @return 寺务上报列表
     */
    List<AppMyFeedbackRespVO> getMyFeedbackList(Long userId, Integer pageSize);

    /**
     * 获取寺务上报详情
     *
     * @param id 提交ID
     * @param userId 用户ID
     * @return 寺务上报详情
     */
    AppMyFeedbackDetailRespVO getMyFeedbackDetail(Long id, Long userId);

}
