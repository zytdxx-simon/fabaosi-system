package com.qinlan.module.fabaosi.dal.dataobject.warehouseasset;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 库房资产 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_warehouse_asset")
@KeySequence("fabaosi_warehouse_asset_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseAssetDO extends BaseDO {

    /**
     * 资产编号（自增序号）
     */
    @TableId
    private Long id;

    /**
     * 所属库房ID
     */
    private Long warehouseId;

    /**
     * 资产类别ID
     */
    private Long categoryId;

    /**
     * 资产类别名称
     */
    private String categoryName;

    /**
     * 资产编号
     */
    private String materialCode;

    /**
     * 资产名称
     */
    private String materialName;

    /**
     * 规格/型号
     */
    private String specification;

    /**
     * 单价（元）
     */
    private BigDecimal unitPrice;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 购入日期
     */
    private LocalDate purchaseDate;

    /**
     * 使用人
     */
    private String userName;

    /**
     * 备注
     */
    private String remark;

}
