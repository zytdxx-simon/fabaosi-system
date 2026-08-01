package com.qinlan.module.fabaosi.dal.dataobject.materialinbound;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 物资入库变更记录 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_material_inbound_change")
@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialInboundChangeDO extends TenantBaseDO {

    /**
     * 记录编号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 入库编号
     */
    private Long inboundId;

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
     * 修改前库存
     */
    private Integer beforeStock;

    /**
     * 修改后库存
     */
    private Integer afterStock;

    /**
     * 变更原因
     */
    private String remark;

}
