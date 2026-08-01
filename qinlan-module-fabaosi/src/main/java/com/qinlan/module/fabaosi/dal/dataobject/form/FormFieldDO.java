package com.qinlan.module.fabaosi.dal.dataobject.form;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 表单字段关联 DO（一个表单引用多个字段定义）.
 */
@TableName("fabaosi_form_field")
@KeySequence("fabaosi_form_field_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormFieldDO extends BaseDO {

    @TableId
    private Long id;

    private Long formId;

    private Long fieldDefId;

    /** 字段编码（冗余，便于按字段查询提交值，避免 join）. */
    private String fieldCode;

    /** 当前表单内重写的显示名称. */
    private String labelOverride;

    private Boolean required;

    /** 栅格列宽：12=半行 24=整行. */
    private Integer colSpan;

    private Integer sort;

    private String defaultValueOverride;

}
