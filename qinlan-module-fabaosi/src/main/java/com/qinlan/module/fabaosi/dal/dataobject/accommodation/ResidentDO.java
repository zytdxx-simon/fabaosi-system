package com.qinlan.module.fabaosi.dal.dataobject.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 住宿人员档案 DO
 */
@TableName("fabaosi_resident")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResidentDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 姓名
     */
    private String name;
    /**
     * 性别：0-男 1-女
     */
    private Integer gender;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 分类（字典：fabaosi_resident_category）
     */
    private String category;
    /**
     * 来源：0-手动建档 1-活动报名
     */
    private Integer sourceType;
    /**
     * 来源报名ID
     */
    private Long sourceSubmissionId;
    /**
     * 备注
     */
    private String remark;
    /**
     * 当前床位ID（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private Long currentBedId;

}
