package com.qinlan.module.fabaosi.dal.dataobject.materialoutbound;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物资出库 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_material_outbound")
@KeySequence("fabaosi_material_outbound_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialOutboundDO extends BaseDO {

    /**
     * 出库编号
     */
    @TableId
    private Long id;

    /**
     * 出库类型（1内部领用 2对外销售）
     */
    private Integer outboundType;

    /**
     * 物资ID（关联fabaosi_material_inbound.id）
     */
    private Long materialId;

    /**
     * 物资名称
     */
    private String materialName;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位（箱/桶/瓶/斤/件）
     */
    private String unit;

    /**
     * 出库数量
     */
    private BigDecimal quantity;

    /**
     * 领用人/购买人
     */
    private String receiverName;

    /**
     * 领用部门ID（内部领用时使用）
     */
    private Long deptId;

    /**
     * 用途（内部领用时使用）
     */
    private String purpose;

    /**
     * 销售单价（对外销售时使用）
     */
    private BigDecimal salePrice;

    /**
     * 采购单价（对外销售时使用）
     */
    private BigDecimal purchasePrice;

    /**
     * 销售金额（对外销售时使用）
     */
    private BigDecimal saleAmount;

    /**
     * 存放库房ID
     */
    private Long warehouseId;

    /**
     * 存放库房名称
     */
    private String warehouseName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 出库时间
     */
    private LocalDateTime outboundTime;

}
