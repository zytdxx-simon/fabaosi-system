package com.qinlan.module.fabaosi.controller.app.message;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageRespVO;
import com.qinlan.module.fabaosi.service.message.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 消息
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 消息")
@RestController
@RequestMapping("/fabaosi/message")
@Validated
@Slf4j
public class AppMessageController {

    @Resource
    private MessageService messageService;

    @GetMapping("/unread-count")
    @Operation(summary = "获取未读消息数量")
    public CommonResult<Long> getUnreadCount(@RequestParam("userId") Long userId) {
        return success(messageService.getUnreadCount(userId));
    }

    @GetMapping("/total-count")
    @Operation(summary = "获取总消息数量")
    public CommonResult<Long> getTotalCount(@RequestParam("userId") Long userId) {
        return success(messageService.getTotalCount(userId));
    }

    @GetMapping("/list")
    @Operation(summary = "获取我的消息列表")
    public CommonResult<List<AppMessageRespVO>> getMyMessages(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        return success(messageService.getMyMessages(userId, pageNo, pageSize));
    }

    @GetMapping("/detail")
    @Operation(summary = "获取消息详情（标记已读）")
    public CommonResult<AppMessageDetailRespVO> getMyMessageDetail(
            @RequestParam("messageUserId") Long messageUserId,
            @RequestParam("userId") Long userId) {
        return success(messageService.getMyMessageDetail(messageUserId, userId));
    }

}
