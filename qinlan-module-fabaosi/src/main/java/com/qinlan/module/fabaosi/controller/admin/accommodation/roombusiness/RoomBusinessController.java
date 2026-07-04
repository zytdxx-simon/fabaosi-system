package com.qinlan.module.fabaosi.controller.admin.accommodation.roombusiness;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.DailyStatsSummaryVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.ResidentInfoVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.RoomBusinessDetailVO;
import com.qinlan.module.fabaosi.service.accommodation.roombusiness.RoomBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 房间业务管理")
@RestController
@RequestMapping("/fabaosi/accommodation/room-business")
@Validated
public class RoomBusinessController {

    @Resource
    private RoomBusinessService roomBusinessService;

    @GetMapping("/monthly-stats")
    @Operation(summary = "获取月度日历统计")
    @Parameters({
            @Parameter(name = "year", description = "年份", required = true, example = "2026"),
            @Parameter(name = "month", description = "月份", required = true, example = "6")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public CommonResult<List<DailyStatsSummaryVO>> getMonthlyStats(@RequestParam("year") Integer year,
                                                                    @RequestParam("month") Integer month) {
        return success(roomBusinessService.getMonthlyStats(year, month));
    }

    @GetMapping("/daily-stats")
    @Operation(summary = "获取某天的统计详情")
    @Parameter(name = "date", description = "日期", required = true, example = "2026-06-04")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public CommonResult<DailyStatsSummaryVO> getDailyStats(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return success(roomBusinessService.getDailyStats(date));
    }

    @GetMapping("/room-list")
    @Operation(summary = "获取某天的房间列表")
    @Parameters({
            @Parameter(name = "date", description = "日期", required = true, example = "2026-06-04"),
            @Parameter(name = "status", description = "房间状态过滤：OCCUPIED/DIRTY/VACANT/RESERVED，空则全部")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public CommonResult<List<RoomBusinessDetailVO>> getRoomListByDate(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(value = "status", required = false) String status) {
        return success(roomBusinessService.getRoomListByDate(date, status));
    }

    @PutMapping("/check-out")
    @Operation(summary = "退房操作")
    @Parameters({
            @Parameter(name = "bedId", description = "床位ID", required = true),
            @Parameter(name = "checkOutTime", description = "退房时间"),
            @Parameter(name = "remark", description = "退房备注")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> checkOutBed(@RequestParam("bedId") Long bedId,
                                              @RequestParam(value = "checkOutTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime checkOutTime,
                                              @RequestParam(value = "remark", required = false) String remark) {
        roomBusinessService.checkOutBed(bedId, checkOutTime, remark);
        return success(true);
    }

    @PutMapping("/mark-cleaned")
    @Operation(summary = "打扫完成")
    @Parameter(name = "bedId", description = "床位ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> markBedCleaned(@RequestParam("bedId") Long bedId) {
        roomBusinessService.markBedCleaned(bedId);
        return success(true);
    }

    @PutMapping("/check-in")
    @Operation(summary = "入住操作")
    @Parameters({
            @Parameter(name = "bedId", description = "床位ID", required = true),
            @Parameter(name = "residentId", description = "住户ID", required = true),
            @Parameter(name = "residentName", description = "住户姓名"),
            @Parameter(name = "checkInTime", description = "入住时间"),
            @Parameter(name = "expectedCheckOutTime", description = "预计离开时间"),
            @Parameter(name = "remark", description = "备注")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> checkInBed(@RequestParam("bedId") Long bedId,
                                            @RequestParam("residentId") Long residentId,
                                            @RequestParam(value = "residentName", required = false) String residentName,
                                            @RequestParam(value = "checkInTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime checkInTime,
                                            @RequestParam(value = "expectedCheckOutTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime expectedCheckOutTime,
                                            @RequestParam(value = "remark", required = false) String remark) {
        roomBusinessService.checkInBed(bedId, residentId, residentName, checkInTime, expectedCheckOutTime, remark);
        return success(true);
    }

    @PutMapping("/cancel-reservation")
    @Operation(summary = "退订操作")
    @Parameter(name = "bedId", description = "床位ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> cancelReservation(@RequestParam("bedId") Long bedId) {
        roomBusinessService.cancelReservation(bedId);
        return success(true);
    }

    @PutMapping("/reserved-check-in")
    @Operation(summary = "已预订房入住")
    @Parameter(name = "bedId", description = "床位ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> reservedCheckIn(@RequestParam("bedId") Long bedId) {
        roomBusinessService.reservedCheckIn(bedId);
        return success(true);
    }

    @GetMapping("/available-beds")
    @Operation(summary = "查询空闲床位（用于预定）")
    @Parameters({
            @Parameter(name = "startDate", description = "开始时间", required = true),
            @Parameter(name = "endDate", description = "结束时间", required = true),
            @Parameter(name = "gender", description = "性别：MAN/WOMAN"),
            @Parameter(name = "excludeResidentId", description = "排除的人员ID（该人员的预定不视为冲突）")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public CommonResult<List<Map<String, Object>>> getAvailableBeds(
            @RequestParam("startDate") LocalDateTime startDate,
            @RequestParam("endDate") LocalDateTime endDate,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "excludeResidentId", required = false) Long excludeResidentId) {
        return success(roomBusinessService.getAvailableBeds(startDate, endDate, gender, excludeResidentId));
    }

    @PostMapping("/reserve")
    @Operation(summary = "预定床位")
    @Parameters({
            @Parameter(name = "bedId", description = "床位ID", required = true),
            @Parameter(name = "startDate", description = "开始时间", required = true),
            @Parameter(name = "endDate", description = "结束时间", required = true),
            @Parameter(name = "residentName", description = "住户姓名"),
            @Parameter(name = "residentGender", description = "住户性别", required = true),
            @Parameter(name = "remark", description = "备注")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> reserveBed(
            @RequestParam("bedId") Long bedId,
            @RequestParam("startDate") LocalDateTime startDate,
            @RequestParam("endDate") LocalDateTime endDate,
            @RequestParam(value = "residentName", required = false) String residentName,
            @RequestParam("residentGender") String residentGender,
            @RequestParam(value = "remark", required = false) String remark) {
        roomBusinessService.reserveBed(bedId, startDate, endDate, residentName, residentGender, remark);
        return success(true);
    }

    @PutMapping("/generate-snapshot")
    @Operation(summary = "手动执行每日快照生成（刷新当天数据）")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:operate')")
    public CommonResult<Boolean> generateSnapshot() {
        roomBusinessService.generateDailySnapshot(LocalDate.now());
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "实时导出住宿明细Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public void exportAccommodationDetail(HttpServletResponse response) throws IOException {
        roomBusinessService.exportAccommodationDetail(response);
    }

    @GetMapping("/export-residents")
    @Operation(summary = "导出住宿人员Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public void exportResidents(HttpServletResponse response) throws IOException {
        roomBusinessService.exportResidents(response);
    }

    @GetMapping("/residents-by-category")
    @Operation(summary = "按人员类别获取在住人员列表")
    @Parameter(name = "categoryType", description = "类别类型：MALE_MONK-出家男众, FEMALE_MONK-出家女众, MALE_LAITY-在家男众, FEMALE_LAITY-在家女众, TEMPORARY_LEAVE-暂时离寺", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-business:query')")
    public CommonResult<List<ResidentInfoVO>> getResidentsByCategory(@RequestParam("categoryType") String categoryType) {
        return success(roomBusinessService.getResidentsByCategory(categoryType));
    }

}
