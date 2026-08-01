package com.qinlan.module.fabaosi.dal.dataobject.appuser;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 移动端用户 DO
 * 映射 fabaosi_app_user 表
 *
 * @author 法宝寺
 */
@TableName("fabaosi_app_user")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUserDO extends BaseDO {

    /** 用户ID */
    @TableId
    private Long id;

    /** 微信OpenID（已弃用） */
    private String openid;

    /** 微信UnionID（已弃用） */
    private String unionId;

    /** 微信昵称 */
    private String nickname;

    /** 头像地址 */
    private String avatar;

    /** 真实姓名 */
    private String name;

    /** 手机号码 */
    private String mobile;

    /** 密码（BCrypt加密） */
    private String password;

    /** 生日 */
    private LocalDate birthday;

    /** 性别：male-男 female-女 */
    private String gender;

    /** 文化程度（字典：fabaosi_education） */
    private String education;

    /** 籍贯 */
    private String nativePlace;

    /** 身份证号 */
    private String idCard;

    /** 年龄 */
    private Integer age;

    /** 地址 */
    private String address;

    /** 学佛经历 */
    private String buddhistExperience;

    /** 分类（字典：fabaosi_resident_category，与住宿管理共用） */
    private String category;

    /** 最后Token生成时间 */
    private LocalDateTime lastTokenTime;

    /** 状态：0-正常 1-禁用 */
    private Integer status;

    /** 审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 */
    private String auditStatus;

    /** 注册IP */
    private String registerIp;

    /** 注册来源 */
    private String registerSource;

    /** 注册时间 */
    private LocalDateTime registerTime;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
}
