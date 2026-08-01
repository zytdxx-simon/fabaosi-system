package com.qinlan.module.fabaosi.dal.dataobject.inventorycheck;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 盘点主表 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_material_inventory_check")
@KeySequence("fabaosi_material_inventory_check_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 盘点单号（CK+日期+序号）
     */
    private String checkNo;

    /**
     * 库房ID
     */
    private Long warehouseId;

    /**
     * 库房名称
     */
    private String warehouseName;

    /**
     * 盘点类型：1全盘 2抽盘
     */
    private Integer checkType;

    /**
     * 单据状态：0草稿 1已盘点 2审核完成 3作废
     */
    private Integer status;

    /**
     * 盘点人
     */
    private String checkUser;

    /**
     * 审核人
     */
    private String auditUser;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 备注
     */
    private String remark;

}
