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

/**
 * 房间 DO
 */
@TableName("fabaosi_room")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 单元ID
     */
    private Long unitId;
    /**
     * 房号
     */
    private String roomNo;
    /**
     * 性别限制：MAN-男 WOMEN-女 NOLIMIT-不限
     */
    private String gender;
    private Integer sort;
    private String remark;

}
