package com.qinlan.module.fabaosi.dal.dataobject.buddhism;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("fabaosi_buddhism")
@KeySequence("fabaosi_buddhism_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuddhismDO extends BaseDO {

    @TableId
    private Long id;

    private String title;

    private String type;

    private String icon;

    private String summary;

    private String introduction;

    private String benefits;

    private String process;

    private Boolean showFinance;

    private Integer sort;

    private Integer status;

}
