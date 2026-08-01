package com.qinlan.module.fabaosi.dal.dataobject.form;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 表单 DO.
 */
@TableName("fabaosi_form")
@KeySequence("fabaosi_form_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormDO extends BaseDO {

    @TableId
    private Long id;

    private String name;

    /** 表单类型，关联数据字典 fabaosi_form_type. */
    private String formType;

    private String remark;

    /** 状态：0-启用 1-停用. */
    private Integer status;

}
