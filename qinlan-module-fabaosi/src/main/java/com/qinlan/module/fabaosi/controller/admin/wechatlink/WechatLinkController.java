package com.qinlan.module.fabaosi.controller.admin.wechatlink;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkRespVO;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.wechatlink.WechatLinkDO;
import com.qinlan.module.fabaosi.service.wechatlink.WechatLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 公众号链接
 *
 * @author 法报寺
 */
@Tag(name = "管理后台 - 公众号链接")
@RestController
@RequestMapping("/fabaosi/wechat-link")
@Validated
public class WechatLinkController {

    @Resource
    private WechatLinkService wechatLinkService;

    @PostMapping("/create")
    @Operation(summary = "创建公众号链接")
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:create')")
    public CommonResult<Long> createWechatLink(@Valid @RequestBody WechatLinkSaveReqVO reqVO) {
        return success(wechatLinkService.createWechatLink(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新公众号链接")
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:update')")
    public CommonResult<Boolean> updateWechatLink(@Valid @RequestBody WechatLinkSaveReqVO reqVO) {
        wechatLinkService.updateWechatLink(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除公众号链接")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:delete')")
    public CommonResult<Boolean> deleteWechatLink(@RequestParam("id") Long id) {
        wechatLinkService.deleteWechatLink(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除公众号链接")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:delete')")
    public CommonResult<Boolean> deleteWechatLinkList(@RequestParam("ids") List<Long> ids) {
        wechatLinkService.deleteWechatLinkList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得公众号链接")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:query')")
    public CommonResult<WechatLinkRespVO> getWechatLink(@RequestParam("id") Long id) {
        WechatLinkDO wechatLink = wechatLinkService.getWechatLink(id);
        return success(BeanUtils.toBean(wechatLink, WechatLinkRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得公众号链接分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:query')")
    public CommonResult<PageResult<WechatLinkRespVO>> getWechatLinkPage(@Valid WechatLinkPageReqVO reqVO) {
        PageResult<WechatLinkDO> pageResult = wechatLinkService.getWechatLinkPage(reqVO);
        return success(BeanUtils.toBean(pageResult, WechatLinkRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出公众号链接 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:wechat-link:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid WechatLinkPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WechatLinkDO> list = wechatLinkService.getWechatLinkPage(reqVO).getList();
        ExcelUtils.write(response, "公众号链接.xls", "数据", WechatLinkRespVO.class,
                BeanUtils.toBean(list, WechatLinkRespVO.class));
    }

}
