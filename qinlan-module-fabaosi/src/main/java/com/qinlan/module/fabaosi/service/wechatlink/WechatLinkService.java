package com.qinlan.module.fabaosi.service.wechatlink;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.wechatlink.WechatLinkDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 公众号链接 Service
 *
 * @author 法报寺
 */
public interface WechatLinkService {

    /**
     * 创建公众号链接
     *
     * @param reqVO 创建信息
     * @return 编号
     */
    Long createWechatLink(@Valid WechatLinkSaveReqVO reqVO);

    /**
     * 更新公众号链接
     *
     * @param reqVO 更新信息
     */
    void updateWechatLink(@Valid WechatLinkSaveReqVO reqVO);

    /**
     * 删除公众号链接
     *
     * @param id 编号
     */
    void deleteWechatLink(Long id);

    /**
     * 批量删除公众号链接
     *
     * @param ids 编号列表
     */
    void deleteWechatLinkList(List<Long> ids);

    /**
     * 获得公众号链接
     *
     * @param id 编号
     * @return 公众号链接
     */
    WechatLinkDO getWechatLink(Long id);

    /**
     * 获得公众号链接分页
     *
     * @param reqVO 分页查询
     * @return 公众号链接分页
     */
    PageResult<WechatLinkDO> getWechatLinkPage(WechatLinkPageReqVO reqVO);

    /**
     * 校验公众号链接是否存在
     *
     * @param id 编号
     * @return 公众号链接
     */
    WechatLinkDO validateWechatLinkExists(Long id);

}
