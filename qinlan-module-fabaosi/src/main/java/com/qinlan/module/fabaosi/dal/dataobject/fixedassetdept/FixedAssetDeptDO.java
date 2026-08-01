package com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 固定资产部门 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_fixed_asset_dept")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetDeptDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父部门ID（0=根节点） */
    private Long parentId;

    /** 部门名称 */
    private String name;

    /** 排序 */
    private Integer sort;

}
