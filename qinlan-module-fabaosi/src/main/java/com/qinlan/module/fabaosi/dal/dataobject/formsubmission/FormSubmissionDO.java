package com.qinlan.module.fabaosi.dal.dataobject.formsubmission;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 表单提交主表 DO（一次填写=一行）.
 */
@TableName("fabaosi_form_submission")
@KeySequence("fabaosi_form_submission_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormSubmissionDO extends BaseDO {

    @TableId
    private Long id;

    private Long formId;

    /** 业务类型，可选（如 activity）. */
    private String bizType;

    /** 业务编号，可选（如活动 id）. */
    private Long bizId;

    /** 提交人编号，可空（匿名）. */
    private Long submitterUserId;

    private LocalDateTime submitTime;

    /** 状态：0-待审核，1-已通过，2-已拒绝，3-已完成. */
    private Integer status;

    /** 处理备注（处理完成时填写）. */
    private String remark;

}
