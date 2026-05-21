package com.qinlan.module.fabaosi.dal.dataobject.volunteer;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 志工招募 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_volunteer_recruit")
@KeySequence("fabaosi_volunteer_recruit_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VolunteerRecruitDO extends BaseDO {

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
     * 正文内容(富文本)
     */
    private String content;

    /**
     * 关联表单编号
     */
    private Long formId;

    /**
     * 招募类型(数据字典)
     */
    private String volunteerType;

}
