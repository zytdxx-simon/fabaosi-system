package com.qinlan.module.fabaosi.dal.dataobject.wechatlink;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 公众号链接 DO
 * 用于管理公众号菜单中的链接配置
 *
 * @author 法报寺
 */
@TableName("fabaosi_wechat_link")
@KeySequence("fabaosi_wechat_link_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WechatLinkDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 链接名称
     */
    private String name;

    /**
     * 链接URL
     */
    private String url;

    /**
     * 链接参数（JSON格式）
     */
    private String params;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态：0-启用 1-停用
     */
    private Integer status;

}
