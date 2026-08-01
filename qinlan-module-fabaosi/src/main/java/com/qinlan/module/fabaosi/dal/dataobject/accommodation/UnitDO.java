package com.qinlan.module.fabaosi.dal.dataobject.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 单元 DO
 */
@TableName("fabaosi_unit")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnitDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 楼栋ID
     */
    private Long buildingId;
    /**
     * 单元名称
     */
    private String name;
    /**
     * 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限
     */
    private String gender;
    private Integer sort;
    private String remark;

}
