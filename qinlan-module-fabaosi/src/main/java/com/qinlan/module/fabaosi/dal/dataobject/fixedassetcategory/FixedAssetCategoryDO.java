package com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 固定资产分类 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_fixed_asset_category")
@KeySequence("fabaosi_fixed_asset_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetCategoryDO extends BaseDO {

    /**
     * 分类编号
     */
    @TableId
    private Long id;

    /**
     * 父分类编号（NULL = 根节点）
     */
    private Long parentId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;

}
