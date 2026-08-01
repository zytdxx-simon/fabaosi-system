package com.qinlan.module.fabaosi.dal.dataobject.warehouseasset;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 库房资产变更记录 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_warehouse_asset_change")
@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseAssetChangeDO extends TenantBaseDO {

    /**
     * 记录编号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 变更类型
     *
     * 枚举 {@link com.qinlan.module.fabaosi.enums.AssetChangeTypeEnum}
     */
    private String changeType;

    /**
     * 修改人ID
     */
    private Long modifierId;

    /**
     * 修改人姓名
     */
    private String modifierName;

    /**
     * 修改时间
     */
    private LocalDateTime modifyTime;

    /**
     * 变更前数据(JSON)
     */
    private String beforeData;

    /**
     * 变更后数据(JSON)
     */
    private String afterData;

    /**
     * 变更原因
     */
    private String remark;

}
