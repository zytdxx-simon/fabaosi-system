package com.qinlan.module.fabaosi.service.wechatlink;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.wechatlink.WechatLinkDO;
import com.qinlan.module.fabaosi.dal.mysql.wechatlink.WechatLinkMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.WECHAT_LINK_NOT_EXISTS;

/**
 * 公众号链接 Service 实现类
 *
 * @author 法报寺
 */
@Service
@Validated
public class WechatLinkServiceImpl implements WechatLinkService {

    @Resource
    private WechatLinkMapper wechatLinkMapper;

    @Override
    public Long createWechatLink(WechatLinkSaveReqVO reqVO) {
        WechatLinkDO wechatLink = BeanUtils.toBean(reqVO, WechatLinkDO.class);
        wechatLinkMapper.insert(wechatLink);
        return wechatLink.getId();
    }

    @Override
    public void updateWechatLink(WechatLinkSaveReqVO reqVO) {
        // 校验存在
        validateWechatLinkExists(reqVO.getId());
        // 更新
        WechatLinkDO updateObj = BeanUtils.toBean(reqVO, WechatLinkDO.class);
        wechatLinkMapper.updateById(updateObj);
    }

    @Override
    public void deleteWechatLink(Long id) {
        // 校验存在
        validateWechatLinkExists(id);
        // 删除
        wechatLinkMapper.deleteById(id);
    }

    @Override
    public void deleteWechatLinkList(List<Long> ids) {
        wechatLinkMapper.deleteByIds(ids);
    }

    @Override
    public WechatLinkDO getWechatLink(Long id) {
        return wechatLinkMapper.selectById(id);
    }

    @Override
    public PageResult<WechatLinkDO> getWechatLinkPage(WechatLinkPageReqVO reqVO) {
        return wechatLinkMapper.selectPage(reqVO);
    }

    @Override
    public WechatLinkDO validateWechatLinkExists(Long id) {
        WechatLinkDO wechatLink = wechatLinkMapper.selectById(id);
        if (wechatLink == null) {
            throw exception(WECHAT_LINK_NOT_EXISTS);
        }
        return wechatLink;
    }

}
