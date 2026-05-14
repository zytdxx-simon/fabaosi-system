package com.qinlan.module.fabaosi.controller.admin.blacklist;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistCreateReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistRespVO;
import com.qinlan.module.fabaosi.controller.admin.blacklist.vo.BlacklistUpdateReqVO;
import com.qinlan.module.fabaosi.service.blacklist.BlacklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 黑名单")
@RestController
@RequestMapping("/fabaosi/blacklist")
@Validated
public class BlacklistController {

    @Resource
    private BlacklistService blacklistService;

    @PostMapping("/page")
    @Operation(summary = "获得黑名单分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:blacklist:query')")
    public CommonResult<PageResult<BlacklistRespVO>> getBlacklistPage(@Valid @RequestBody BlacklistPageReqVO pageReqVO) {
        return success(blacklistService.getBlacklistPage(pageReqVO));
    }

    @PostMapping("/create")
    @Operation(summary = "创建黑名单")
    @PreAuthorize("@ss.hasPermission('fabaosi:blacklist:create')")
    public CommonResult<Long> createBlacklist(@Valid @RequestBody BlacklistCreateReqVO createReqVO) {
        return success(blacklistService.createBlacklist(createReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除黑名单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:blacklist:delete')")
    public CommonResult<Boolean> deleteBlacklist(@RequestParam("id") Long id) {
        blacklistService.deleteBlacklist(id);
        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "更新黑名单")
    @PreAuthorize("@ss.hasPermission('fabaosi:blacklist:update')")
    public CommonResult<Boolean> updateBlacklist(@Valid @RequestBody BlacklistUpdateReqVO updateReqVO) {
        blacklistService.updateBlacklist(updateReqVO);
        return success(true);
    }

}
