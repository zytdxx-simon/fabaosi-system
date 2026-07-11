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
 * 床位 DO
 */
@TableName("fabaosi_bed")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 房间ID
     */
    private Long roomId;
    
    /**
     * 挂载层级：BUILDING-楼栋 UNIT-单元 ROOM-房间
     */
    private String parentType;
    
    /**
     * 挂载层级对应的ID，根据parentType关联不同表
     */
    private Long parentId;
    /**
     * 床号
     */
    private String bedNo;
    /**
     * 位置：LOWER-下铺 MIDDLE-中铺 UPPER-上铺 DEFAULT-默认
     */
    private String position;
    /**
     * 状态：VACANT-空闲 OCCUPIED-已入住 DISABLED-停用
     */
    private String status;
    /**
     * 当前住户ID
     */
    private Long currentResidentId;
    /**
     * 当前入住时间
     */
    private LocalDateTime currentCheckInTime;
    /**
     * 预计离开时间
     */
    private LocalDateTime expectedCheckOutTime;
    /**
     * 预计入住时间（预定时设置）
     */
    private LocalDateTime expectedCheckInTime;
    /**
     * 预定住户姓名（预定时设置）
     */
    private String reservedResidentName;
    /**
     * 当前住户姓名（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String currentResidentName;
    
    /**
     * 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限（冗余字段，从挂载节点继承）
     */
    private String gender;

    /**
     * 床位全路径（持久化存储，创建/更新时自动计算）
     */
    private String fullPath;
    
    private Integer sort;
    private String remark;

}
