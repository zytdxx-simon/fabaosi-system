package com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 固定资产地点 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_fixed_asset_location")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetLocationDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属部门ID */
    private Long deptId;

    /** 父地点ID（NULL=根节点） */
    private Long parentId;

    /** 地点名称 */
    private String name;

    /** 排序 */
    private Integer sort;

}
