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

import java.time.LocalDateTime;

/**
 * 床位占用记录 DO
 */
@TableName("fabaosi_bed_occupancy")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedOccupancyDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 床位ID
     */
    private Long bedId;
    /**
     * 住宿人员ID
     */
    private Long residentId;
    /**
     * 住宿人员姓名（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String residentName;
    /**
     * 入住时间
     */
    private LocalDateTime checkInTime;
    /**
     * 离开时间
     */
    private LocalDateTime checkOutTime;
    /**
     * 状态：0-在住 1-已退
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;
    /**
     * 床位描述（楼栋/单元/房间/床号）- 非数据库字段，查询时填充
     */
    @TableField(exist = false)
    private String bedDesc;
    /**
     * 来源类型（MANUAL-直接登记 ACTIVITY-活动报名 ACCOMMODATION-住宿申请）- 非数据库字段，查询时填充
     */
    @TableField(exist = false)
    private String sourceType;

}
