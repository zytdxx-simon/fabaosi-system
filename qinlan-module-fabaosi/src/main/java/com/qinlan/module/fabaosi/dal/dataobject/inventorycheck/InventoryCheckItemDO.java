package com.qinlan.module.fabaosi.dal.dataobject.inventorycheck;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 盘点明细表 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_inventory_check_item")
@KeySequence("fabaosi_inventory_check_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckItemDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 盘点单ID
     */
    private Long checkId;

    /**
     * 物资ID
     */
    private Long materialId;

    /**
     * 物资编码
     */
    private String materialCode;

    /**
     * 物资名称
     */
    private String materialName;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 所属分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 系统账面库存
     */
    private Integer sysQty;

    /**
     * 实际盘点数量
     */
    private Integer realQty;

    /**
     * 差异数量（实盘-账面）
     */
    private Integer diffQty;

    /**
     * 差异原因
     */
    private String diffReason;

    /**
     * 行备注
     */
    private String remark;

}
