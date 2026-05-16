package com.qinlan.module.fabaosi.dal.dataobject.activity;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Activity DO.
 */
@TableName("fabaosi_activity")
@KeySequence("fabaosi_activity_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityDO extends BaseDO {

    /**
     * ID.
     */
    @TableId
    private Long id;
    /**
     * Title.
     */
    private String title;
    /**
     * Author.
     */
    private String author;
    /**
     * Cover image URL.
     */
    private String coverImage;
    /**
     * Description.
     */
    private String description;
    /**
     * Graphic content.
     */
    private String graphicContent;
    /**
     * Activity introduction.
     */
    private String introduction;
    /**
     * Participant count.
     */
    private Integer participantCount;
    /**
     * Activity requirements.
     */
    private String requirements;
    /**
     * Whether accommodation is provided or needed.
     */
    private Boolean needAccommodation;
    /**
     * Related accommodation form ID.
     */
    private Long accommodationFormId;
    /**
     * Whether has registration form.
     */
    private Boolean hasRegistrationForm;
    /**
     * Related registration form ID.
     */
    private Long registrationFormId;
    /**
     * Activity type (e.g., 法会, 禅修, 文化, 公益).
     */
    private String activityType;
    /**
     * Activity start time.
     */
    private LocalDateTime startTime;
    /**
     * Activity end time.
     */
    private LocalDateTime endTime;
    /**
     * Activity location.
     */
    private String location;
    /**
     * Activity status (REGISTRATION_OPEN/UPCOMING/REGISTRATION_CLOSED).
     */
    private String status;

}
