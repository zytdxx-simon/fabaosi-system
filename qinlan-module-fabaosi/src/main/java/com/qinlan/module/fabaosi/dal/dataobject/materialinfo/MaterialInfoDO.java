package com.qinlan.module.fabaosi.dal.dataobject.materialinfo;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 物资信息 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_material_info")
@KeySequence("fabaosi_material_info_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialInfoDO extends BaseDO {

    /**
     * 物资编号
     */
    @TableId
    private Long id;

    /**
     * 物资编码
     */
    private String materialCode;

    /**
     * 物资名称
     */
    private String materialName;

    /**
     * 所属分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 单位
     */
    private String unit;

    /**
     * 规格型号
     */
    private String specification;

}
