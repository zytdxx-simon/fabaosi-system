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

import java.time.LocalDate;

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
     * 性别：MAN-男 WOMAN-女 NOLIMIT-不限
     */
    private String gender;
    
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
     * 来源：MANUAL-手动建档 ACTIVITY-活动报名
     */
    private String sourceType;
    
    /**
     * 来源报名ID
     */
    private Long sourceSubmissionId;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 登记日期
     */
    private LocalDate registerDate;
    
    /**
     * 民族（数据字典）
     */
    private String nation;
    
    /**
     * 籍贯
     */
    private String nativePlace;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 地址
     */
    private String address;
    
    /**
     * 身份证有效期限
     */
    private String idCardValidity;
    
    /**
     * 收缴火种：有、无
     */
    private String fireSeedCollection;
    
    /**
     * 入住开始时间
     */
    private LocalDate liveBeginDate;
    
    /**
     * 入住离开时间
     */
    private LocalDate liveEndDate;
    
    /**
     * 入住房间ID（床位ID）
     */
    private Long liveRoomId;
    
    /**
     * 入住房间（完整路径描述）
     */
    private String liveRoomDesc;
    
    /**
     * 状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CHECKED_IN-已入住 CHECKED_OUT-已离开
     */
    private String status;
    
    /**
     * 当前床位ID（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private Long currentBedId;

}
