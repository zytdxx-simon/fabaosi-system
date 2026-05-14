package com.qinlan.module.fabaosi.service.wxauth;

import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthReqVO;
import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthRespVO;

/**
 * 微信授权服务接口
 *
 * @author 法宝寺
 */
public interface WxAuthService {

    /**
     * 微信静默授权登录
     * 
     * 流程：
     * 1. 如果已登录，直接返回用户信息
     * 2. 如果有 code，调用微信 API 获取 OpenID
     * 3. 根据 OpenID 查找或创建用户
     * 4. 生成 Token 并返回
     * 
     * @param reqVO 授权请求
     * @return 授权结果
     */
    WxAuthRespVO silentLogin(WxAuthReqVO reqVO);

    /**
     * 检查登录状态
     * 
     * @return 登录状态
     */
    WxAuthRespVO checkLoginStatus();

    /**
     * 获取微信公众号授权 URL
     * 
     * @param redirectUri 授权回调地址
     * @return 授权 URL
     */
    String getMpAuthUrl(String redirectUri);

}
