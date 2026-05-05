package com.qinlan.module.fabaosi.dal.dataobject.formsubmission;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 表单提交明细 DO（EAV 行，按字段拆行入库）.
 */
@TableName("fabaosi_form_submission_value")
@KeySequence("fabaosi_form_submission_value_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormSubmissionValueDO extends BaseDO {

    @TableId
    private Long id;

    private Long submissionId;

    private Long formId;

    private Long fieldDefId;

    private String fieldCode;

    /** STRING/NUMBER/DATE/TEXT. */
    private String dataType;

    private String valueString;

    private BigDecimal valueNumber;

    private LocalDateTime valueDate;

    private String valueText;

}
