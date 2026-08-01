package com.qinlan.module.fabaosi.dal.mysql.formsubmission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface FormSubmissionMapper extends BaseMapperX<FormSubmissionDO> {

    default PageResult<FormSubmissionDO> selectPage(FormSubmissionPageReqVO reqVO,
                                                    Collection<Long> filteredIdsOrNull) {
        LambdaQueryWrapperX<FormSubmissionDO> wrapper = new LambdaQueryWrapperX<FormSubmissionDO>()
                .eqIfPresent(FormSubmissionDO::getFormId, reqVO.getFormId())
                .eqIfPresent(FormSubmissionDO::getBizType, reqVO.getBizType())
                .eqIfPresent(FormSubmissionDO::getBizId, reqVO.getBizId())
                .eqIfPresent(FormSubmissionDO::getSubmitterUserId, reqVO.getSubmitterUserId())
                .betweenIfPresent(FormSubmissionDO::getSubmitTime, reqVO.getSubmitTime())
                .orderByDesc(FormSubmissionDO::getId);
        if (filteredIdsOrNull != null) {
            if (filteredIdsOrNull.isEmpty()) {
                // 无匹配
                PageResult<FormSubmissionDO> empty = new PageResult<>();
                empty.setList(Collections.emptyList());
                empty.setTotal(0L);
                return empty;
            }
            wrapper.in(FormSubmissionDO::getId, filteredIdsOrNull);
        }
        return selectPage(reqVO, wrapper);
    }

    /**
     * 批量按 bizType + bizId 统计提交人数（不排除任何状态）
     * 用于：活动报名人数统计
     */
    @Select("<script>" +
            "SELECT biz_id AS bizId, COUNT(*) AS cnt " +
            "FROM fabaosi_form_submission " +
            "WHERE deleted = 0 AND biz_type = #{bizType} " +
            "<if test='bizIds != null and bizIds.size() > 0'>" +
            "AND biz_id IN " +
            "<foreach collection='bizIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</if>" +
            " GROUP BY biz_id" +
            "</script>")
    List<Map<String, Object>> countGroupByBizId(@Param("bizType") String bizType,
                                                  @Param("bizIds") Collection<Long> bizIds);

    /**
     * 批量按 bizType + bizId 统计提交人数（排除已拒绝 status=2）
     * 用于：学修班当前报名人数
     */
    @Select("<script>" +
            "SELECT biz_id AS bizId, COUNT(*) AS cnt " +
            "FROM fabaosi_form_submission " +
            "WHERE deleted = 0 AND biz_type = #{bizType} AND status != 2 " +
            "<if test='bizIds != null and bizIds.size() > 0'>" +
            "AND biz_id IN " +
            "<foreach collection='bizIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</if>" +
            " GROUP BY biz_id" +
            "</script>")
    List<Map<String, Object>> countGroupByBizIdExcludeRejected(@Param("bizType") String bizType,
                                                                @Param("bizIds") Collection<Long> bizIds);

    /**
     * 将 countGroupByBizId 的结果转换为 Map<bizId, count>
     */
    default Map<Long, Integer> toBizCountMap(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        return rows.stream().collect(Collectors.toMap(
                r -> ((Number) r.get("bizId")).longValue(),
                r -> ((Number) r.get("cnt")).intValue(),
                (a, b) -> a
        ));
    }

}
