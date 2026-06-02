package com.qinlan.module.fabaosi.dal.dataobject.recruitment;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 寺院招聘 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_recruitment")
@KeySequence("fabaosi_recruitment_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruitmentDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 发布时间
     */
    private LocalDate publishTime;

    /**
     * 部门
     */
    private String department;

    /**
     * 招聘类型(FULL_TIME-全职/PART_TIME-兼职)
     */
    private String recruitType;

    /**
     * 薪资(如:面议/12000至15000)
     */
    private String salary;

    /**
     * 正文内容(富文本)
     */
    private String content;

    /**
     * 关联表单编号
     */
    private Long formId;

    /**
     * 状态（ENABLE-启用 / DISABLE-停用）
     */
    private String status;

}
