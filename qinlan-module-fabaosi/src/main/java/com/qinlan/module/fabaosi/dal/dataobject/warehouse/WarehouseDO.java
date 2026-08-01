package com.qinlan.module.fabaosi.dal.dataobject.warehouse;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 库房管理 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_warehouse")
@KeySequence("fabaosi_warehouse_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDO extends BaseDO {

    /**
     * 库房编号
     */
    @TableId
    private Long id;

    /**
     * 库房编码
     */
    private String warehouseCode;

    /**
     * 库房名称
     */
    private String warehouseName;

    /**
     * 库房类型（原料库/半成品库/成品库/备件库）
     */
    private String warehouseType;

    /**
     * 位置
     */
    private String location;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 负责人
     */
    private String manager;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 库房状态（0启用 1停用）
     */
    private Integer status;

    /**
     * 温湿度要求
     */
    private String temperatureHumidity;

    /**
     * 盘点周期（天）
     */
    private Integer checkCycle;

    /**
     * 最大容量
     */
    private BigDecimal maxCapacity;

    /**
     * 备注
     */
    private String remark;

}
