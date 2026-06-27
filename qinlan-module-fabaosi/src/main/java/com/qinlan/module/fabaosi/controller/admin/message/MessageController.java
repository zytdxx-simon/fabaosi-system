package com.qinlan.module.fabaosi.controller.admin.message;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.message.vo.*;
import com.qinlan.module.fabaosi.service.message.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 消息管理
 *
 * @author 法宝寺
 */
@Tag(name = "管理后台 - 消息管理")
@RestController
@RequestMapping("/fabaosi/message")
@Validated
@Slf4j
public class MessageController {

    @Resource
    private MessageService messageService;

    @PostMapping("/create")
    @Operation(summary = "创建并发送消息")
    @PreAuthorize("@ss.hasPermission('fabaosi:message:create')")
    public CommonResult<Boolean> createMessage(@Valid @RequestBody MessageCreateReqVO reqVO) {
        messageService.createMessage(reqVO);
        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "更新消息")
    @PreAuthorize("@ss.hasPermission('fabaosi:message:update')")
    public CommonResult<Boolean> updateMessage(@Valid @RequestBody MessageUpdateReqVO reqVO) {
        messageService.updateMessage(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除消息")
    @PreAuthorize("@ss.hasPermission('fabaosi:message:delete')")
    public CommonResult<Boolean> deleteMessage(@RequestParam("id") Long id) {
        messageService.deleteMessage(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取消息详情")
    @PreAuthorize("@ss.hasPermission('fabaosi:message:query')")
    public CommonResult<MessageRespVO> getMessage(@RequestParam("id") Long id) {
        return success(messageService.getMessage(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获取消息分页列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:message:query')")
    public CommonResult<PageResult<MessageRespVO>> getMessagePage(@Valid MessagePageReqVO reqVO) {
        return success(messageService.getMessagePage(reqVO));
    }

}
