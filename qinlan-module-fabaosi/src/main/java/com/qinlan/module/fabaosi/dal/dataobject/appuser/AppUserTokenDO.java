package com.qinlan.module.fabaosi.dal.dataobject.appuser;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 移动端用户Token DO
 * 映射 fabaosi_app_user_token 表
 *
 * @author 法宝寺
 */
@TableName("fabaosi_app_user_token")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUserTokenDO {

    /** 主键ID */
    @TableId
    private Long id;

    /** 用户ID */
    private Long userId;

    /** Token值 */
    private String token;

    /** 过期时间 */
    private LocalDateTime expiresTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 是否删除 */
    private Boolean deleted;
}
