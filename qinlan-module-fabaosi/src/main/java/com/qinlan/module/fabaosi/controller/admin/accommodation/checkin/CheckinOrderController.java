package com.qinlan.module.fabaosi.controller.admin.accommodation.checkin;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderSaveReqVO;
import com.qinlan.module.fabaosi.service.accommodation.checkin.CheckinOrderService;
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
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 入住管理
 */
@Tag(name = "管理后台 - 入住管理")
@RestController
@RequestMapping("/fabaosi/accommodation/checkin-order")
@Validated
public class CheckinOrderController {

    @Resource
    private CheckinOrderService checkinOrderService;

    @PostMapping("/create-reservation")
    @Operation(summary = "新增预定")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:create')")
    public CommonResult<Long> createReservation(@Valid @RequestBody CheckinOrderSaveReqVO reqVO) {
        return success(checkinOrderService.createReservation(reqVO));
    }

    @PostMapping("/direct-check-in")
    @Operation(summary = "直接入住")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:create')")
    public CommonResult<Long> directCheckIn(@Valid @RequestBody CheckinOrderSaveReqVO reqVO) {
        return success(checkinOrderService.directCheckIn(reqVO));
    }

    @PutMapping("/confirm-check-in")
    @Operation(summary = "确认入住（预定转在住）")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> confirmCheckIn(@RequestParam("id") Long id,
                                                 @Valid @RequestBody CheckinOrderSaveReqVO reqVO) {
        checkinOrderService.confirmCheckIn(id, reqVO);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "退订")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id,
                                              @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        checkinOrderService.cancelOrder(id, cancelReason);
        return success(true);
    }

    @PutMapping("/check-out")
    @Operation(summary = "退房")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> checkOut(@RequestParam("id") Long id,
                                           @Valid @RequestBody CheckinOrderSaveReqVO reqVO) {
        checkinOrderService.checkOut(id, reqVO);
        return success(true);
    }

    @PutMapping("/mark-cleaned")
    @Operation(summary = "标记已打扫")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> markCleaned(@RequestParam("id") Long id) {
        checkinOrderService.markCleaned(id);
        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "编辑订单")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> updateOrder(@Valid @RequestBody CheckinOrderSaveReqVO reqVO) {
        checkinOrderService.updateOrder(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除已退房订单")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:delete')")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        checkinOrderService.deleteCheckedOutOrder(id);
        return success(true);
    }

    @GetMapping("/get-bed-reservation")
    @Operation(summary = "查询床位的活跃预定订单")
    @Parameter(name = "bedId", description = "床位ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:query')")
    public CommonResult<CheckinOrderRespVO> getBedReservation(@RequestParam("bedId") Long bedId) {
        com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderDO order = checkinOrderService.getActiveReservationByBedId(bedId);
        if (order == null) {
            return success(null);
        }
        CheckinOrderRespVO vo = new CheckinOrderRespVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setResidentName(order.getResidentName());
        vo.setResidentId(order.getResidentId());
        vo.setPhone(order.getPhone());
        vo.setBedId(order.getBedId());
        vo.setCheckInDate(order.getCheckInDate());
        vo.setExpectedCheckOutDate(order.getExpectedCheckOutDate());
        vo.setStatus(order.getStatus());
        vo.setStatusName(com.qinlan.module.fabaosi.enums.CheckinOrderStatusEnum.getStatusName(order.getStatus()));
        return success(vo);
    }

    @GetMapping("/get")
    @Operation(summary = "获取订单详情（含操作流水）")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:query')")
    public CommonResult<CheckinOrderRespVO> getOrderDetail(@RequestParam("id") Long id) {
        return success(checkinOrderService.getOrderDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获取订单分页列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:query')")
    public CommonResult<PageResult<CheckinOrderRespVO>> getOrderPage(@Valid CheckinOrderPageReqVO reqVO) {
        return success(checkinOrderService.getOrderPage(reqVO));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出订单Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOrders(@Valid CheckinOrderPageReqVO reqVO, HttpServletResponse response) throws IOException {
        checkinOrderService.exportOrders(reqVO, response);
    }

    @PutMapping("/temporary-leave")
    @Operation(summary = "暂时离寺")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> temporaryLeave(@RequestParam("id") Long id) {
        checkinOrderService.temporaryLeave(id);
        return success(true);
    }

    @PutMapping("/return-from-leave")
    @Operation(summary = "返回寺庙")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> returnFromLeave(@RequestParam("id") Long id) {
        checkinOrderService.returnFromLeave(id);
        return success(true);
    }

    @GetMapping("/swap-available-beds")
    @Operation(summary = "查询可调换的床位列表")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:query')")
    public CommonResult<List<Map<String, Object>>> getSwapAvailableBeds(@RequestParam("id") Long id) {
        return success(checkinOrderService.getSwapAvailableBeds(id));
    }

    @PutMapping("/swap-bed")
    @Operation(summary = "调换床位")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:update')")
    public CommonResult<Boolean> swapBed(@RequestParam("id") Long id,
                                          @RequestParam("targetBedId") Long targetBedId) {
        checkinOrderService.swapBed(id, targetBedId);
        return success(true);
    }

    @PostMapping("/batch-import")
    @Operation(summary = "批量导入入住人员（从Excel导入当前在住记录）")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:create')")
    public CommonResult<String> batchImport(@RequestParam("file") MultipartFile file) throws IOException {
        return success(checkinOrderService.batchImport(file));
    }

    @GetMapping("/active-occupants")
    @Operation(summary = "获取有床位分配的活跃住宿人员列表（用于消息发送目标筛选）")
    @PreAuthorize("@ss.hasPermission('fabaosi:checkin-order:query')")
    public CommonResult<List<CheckinOrderRespVO>> getActiveOccupants() {
        return success(checkinOrderService.getActiveOccupants());
    }

}
