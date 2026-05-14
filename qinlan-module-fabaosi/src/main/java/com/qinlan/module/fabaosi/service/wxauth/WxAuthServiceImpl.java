package com.qinlan.module.fabaosi.service.wxauth;

import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthReqVO;
import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthRespVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.security.PermitAll;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信授权服务实现
 * 
 * 使用微信公众号 OAuth2 静默授权获取 OpenID
 *
 * @author 法宝寺
 */
@Service
@Slf4j
public class WxAuthServiceImpl implements WxAuthService {

    /**
     * 微信公众号 AppID
     * 配置方式：在 application.yml 或 application-prod.yml 中配置 wx.mp.app-id
     */
    @Value("${wx.mp.app-id:}")
    private String appId;

    /**
     * 微信公众号 AppSecret
     * 配置方式：在 application.yml 或 application-prod.yml 中配置 wx.mp.app-secret
     */
    @Value("${wx.mp.app-secret:}")
    private String appSecret;

    @Override
    @PermitAll
    public WxAuthRespVO silentLogin(WxAuthReqVO reqVO) {
        WxAuthRespVO respVO = new WxAuthRespVO();
        
        // 1. 检查是否已登录（通过 Security Framework）
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId != null) {
            // 已登录，返回用户信息
            respVO.setIsLogin(true);
            respVO.setUserId(userId);
            log.info("[silentLogin] 用户已登录, userId={}", userId);
            return respVO;
        }

        // 2. 如果有 code，进行静默授权
        if (reqVO.getCode() != null && !reqVO.getCode().isEmpty()) {
            try {
                String openId = getOpenIdByCode(reqVO.getCode());
                if (openId != null) {
                    respVO.setOpenid(openId);
                    respVO.setIsLogin(false);
                    // TODO: 根据 OpenID 查找或创建用户
                    // Long bindUserId = findOrCreateUserByOpenId(openId);
                    // if (bindUserId != null) {
                    //     respVO.setUserId(bindUserId);
                    //     respVO.setIsLogin(true);
                    // }
                    log.info("[silentLogin] 静默授权成功, openId={}", openId);
                    return respVO;
                }
            } catch (Exception e) {
                log.error("[silentLogin] 静默授权失败, code={}", reqVO.getCode(), e);
            }
        }

        // 3. 未登录或授权失败，返回授权 URL
        respVO.setIsLogin(false);
        respVO.setAuthUrl(getMpAuthUrl(reqVO.getRedirectUri()));
        log.info("[silentLogin] 用户未登录，返回授权 URL");
        return respVO;
    }

    @Override
    @PermitAll
    public WxAuthRespVO checkLoginStatus() {
        WxAuthRespVO respVO = new WxAuthRespVO();
        
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId != null) {
            respVO.setIsLogin(true);
            respVO.setUserId(userId);
        } else {
            respVO.setIsLogin(false);
        }
        
        return respVO;
    }

    @Override
    @PermitAll
    public String getMpAuthUrl(String redirectUri) {
        Assert.notBlank(appId, "未配置微信公众号 AppID，请检查 wx.mp.app-id 配置");
        
        try {
            // 微信公众号 OAuth2 授权 URL
            // 使用 snsapi_base 静默授权，不需要用户点击确认
            String authUrl = "https://open.weixin.qq.com/connect/oauth2/authorize" +
                    "?appid=" + appId +
                    "&redirect_uri=" + URLEncoder.encode(redirectUri, "UTF-8") +
                    "&response_type=code" +
                    "&scope=snsapi_base" +
                    "&state=STATE" +
                    "#wechat_redirect";
            
            log.info("[getMpAuthUrl] 生成授权 URL: {}", authUrl);
            return authUrl;
        } catch (Exception e) {
            log.error("[getMpAuthUrl] 生成授权 URL 失败", e);
            return null;
        }
    }

    /**
     * 根据 code 获取 OpenID
     * 
     * @param code 微信授权码
     * @return OpenID
     */
    private String getOpenIdByCode(String code) {
        Assert.notBlank(appId, "未配置微信公众号 AppID");
        Assert.notBlank(appSecret, "未配置微信公众号 AppSecret");
        
        try {
            // 调用微信 API 获取 OpenID
            String url = "https://api.weixin.qq.com/sns/oauth2/access_token" +
                    "?appid=" + appId +
                    "&secret=" + appSecret +
                    "&code=" + code +
                    "&grant_type=authorization_code";
            
            String response = HttpUtil.get(url);
            log.info("[getOpenIdByCode] 微信 API 响应: {}", response);
            
            // 解析响应 JSON
            Map<String, Object> result = JsonUtils.parseObject(response, Map.class);
            if (result == null) {
                log.error("[getOpenIdByCode] 解析响应失败");
                return null;
            }
            
            // 检查是否有错误
            if (result.containsKey("errcode") && (Integer) result.get("errcode") != 0) {
                log.error("[getOpenIdByCode] 微信 API 返回错误: {}, {}", 
                        result.get("errcode"), result.get("errmsg"));
                return null;
            }
            
            String openId = (String) result.get("openid");
            log.info("[getOpenIdByCode] 获取 OpenID 成功: {}", openId);
            return openId;
        } catch (Exception e) {
            log.error("[getOpenIdByCode] 获取 OpenID 失败, code={}", code, e);
            return null;
        }
    }

    /**
     * 微信 API 响应结果
     */
    @Data
    private static class WeixinAccessTokenResult {
        private Integer errcode;
        private String errmsg;
        private String access_token;
        private Integer expires_in;
        private String refresh_token;
        private String openid;
        private String scope;
    }

}
