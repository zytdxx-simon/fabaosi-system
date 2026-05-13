package com.qinlan.module.fabaosi.dal.dataobject.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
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
     * 床号
     */
    private String bedNo;
    /**
     * 位置：default-默认 upper-上铺 lower-下铺 middle-中铺
     */
    private String position;
    /**
     * 状态：0-空闲 1-占用 2-停用
     */
    private Integer status;
    /**
     * 当前住户ID
     */
    private Long currentResidentId;
    /**
     * 当前入住时间
     */
    private LocalDateTime currentCheckInTime;
    private Integer sort;
    private String remark;

}
