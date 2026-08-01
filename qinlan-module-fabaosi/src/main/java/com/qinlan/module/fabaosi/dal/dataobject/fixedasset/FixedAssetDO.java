package com.qinlan.module.fabaosi.dal.dataobject.fixedasset;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 固定资产 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_fixed_asset")
@KeySequence("fabaosi_fixed_asset_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetDO extends BaseDO {

    @TableId
    private Long id;

    /** 所属部门ID */
    private Long deptId;

    /** 资产编号 */
    private String assetCode;

    /** 资产名称 */
    private String assetName;

    /** 规格/型号 */
    private String specification;

    /** 单价（元） */
    private BigDecimal unitPrice;

    /** 数量 */
    private Integer quantity;

    /** 购入日期 */
    private LocalDate purchaseDate;

    /** 使用/保管地点 */
    private String location;

    /** 使用/保管地点ID */
    private Long locationId;

    /** 使用人/保管人 */
    private String userName;

    /** 交接日期 */
    private LocalDate handoverDate;

    /** 监管人 */
    private String supervisor;

    /** 备注 */
    private String remark;

    /** 资产分类ID */
    private Long categoryId;

}
