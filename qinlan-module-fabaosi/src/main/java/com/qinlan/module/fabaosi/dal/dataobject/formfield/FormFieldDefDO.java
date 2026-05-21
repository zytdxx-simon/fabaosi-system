package com.qinlan.module.fabaosi.dal.dataobject.formfield;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 基础字段定义 DO（字段池）。
 */
@TableName("fabaosi_form_field_def")
@KeySequence("fabaosi_form_field_def_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormFieldDefDO extends BaseDO {

    @TableId
    private Long id;

    /** 字段编码（同租户内唯一，用于提交值反查）. */
    private String fieldCode;

    /** 字段显示名称. */
    private String label;

    /** 控件类型：INPUT/NUMBER/DATE/DATETIME/SELECT/RADIO/CHECKBOX/TEXTAREA/EDITOR. */
    private String widgetType;

    /** 数据类型：STRING/NUMBER/DATE/TEXT. */
    private String dataType;

    /** 枚举选项来源：MANUAL/DICT. */
    private String optionSource;

    /** 关联系统字典 type. */
    private String optionDictType;

    /** 手填选项 JSON：[{"label":"x","value":"1"}]. */
    private String optionItems;

    private String placeholder;

    private String defaultValue;

    private Integer maxLength;

    private BigDecimal minValue;

    private BigDecimal maxValue;

    private Integer sort;

    /** 状态：0-启用 1-停用. */
    private Integer status;

    private String remark;

}
