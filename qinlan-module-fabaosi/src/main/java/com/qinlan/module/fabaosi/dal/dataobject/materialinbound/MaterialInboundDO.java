package com.qinlan.module.fabaosi.dal.dataobject.materialinbound;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 物资入库 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_material_inbound")
@KeySequence("fabaosi_material_inbound_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialInboundDO extends BaseDO {

    /**
     * 入库编号
     */
    @TableId
    private Long id;

    /**
     * 物资名称
     */
    private String materialName;

    /**
     * 物资编码
     */
    private String materialCode;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位（箱/桶/瓶/斤/件）
     */
    private String unit;

    /**
     * 采购单价（元）
     */
    private BigDecimal purchasePrice;

    /**
     * 建议售价（元）
     */
    private BigDecimal suggestedPrice;

    /**
     * 警戒库存
     */
    private Integer warningStock;

    /**
     * 所属分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 是否售卖（0否 1是）
     */
    private Integer isForSale;

    /**
     * 存放库房
     */
    private String storageRoom;

    /**
     * 保质期（天）
     */
    private Integer shelfLife;

    /**
     * 当前库存数量
     */
    private Integer stockQuantity;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否已红冲（0否 1是）
     */
    private Integer reversed;

}
