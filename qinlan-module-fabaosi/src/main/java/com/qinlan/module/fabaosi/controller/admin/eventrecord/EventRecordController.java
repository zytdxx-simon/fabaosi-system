package com.qinlan.module.fabaosi.controller.admin.eventrecord;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordRespVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.eventrecord.EventRecordDO;
import com.qinlan.module.fabaosi.service.eventrecord.EventRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 大事记录 Controller
 *
 * @author 法宝寺
 */
@Tag(name = "管理后台 - 大事记录")
@RestController
@RequestMapping("/fabaosi/event-record")
@Validated
public class EventRecordController {

    @Resource
    private EventRecordService eventRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建大事记录")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:create')")
    public CommonResult<Long> createEventRecord(@Valid @RequestBody EventRecordSaveReqVO reqVO) {
        return success(eventRecordService.createEventRecord(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新大事记录")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:update')")
    public CommonResult<Boolean> updateEventRecord(@Valid @RequestBody EventRecordSaveReqVO reqVO) {
        eventRecordService.updateEventRecord(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除大事记录")
    @Parameter(name = "id", description = "记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:delete')")
    public CommonResult<Boolean> deleteEventRecord(@RequestParam("id") Long id) {
        eventRecordService.deleteEventRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得大事记录")
    @Parameter(name = "id", description = "记录编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:query')")
    public CommonResult<EventRecordRespVO> getEventRecord(@RequestParam("id") Long id) {
        EventRecordDO eventRecord = eventRecordService.getEventRecord(id);
        return success(BeanUtils.toBean(eventRecord, EventRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得大事记录分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:query')")
    public CommonResult<PageResult<EventRecordRespVO>> getEventRecordPage(@Valid EventRecordPageReqVO reqVO) {
        PageResult<EventRecordDO> pageResult = eventRecordService.getEventRecordPage(reqVO);
        return success(BeanUtils.toBean(pageResult, EventRecordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出大事记录 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportEventRecordExcel(@Valid EventRecordPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<EventRecordDO> list = eventRecordService.getEventRecordPage(reqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "大事记录.xls", "数据", EventRecordRespVO.class,
                BeanUtils.toBean(list, EventRecordRespVO.class));
    }

    @PostMapping("/import-excel")
    @Operation(summary = "导入大事记录 Excel")
    @Parameters({
            @Parameter(name = "file", description = "Excel 文件", required = true),
            @Parameter(name = "updateSupport", description = "是否支持更新，默认为 false", example = "true")
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:import')")
    public CommonResult<Boolean> importExcel(@RequestParam("file") MultipartFile file,
                                             @RequestParam(value = "updateSupport", required = false, defaultValue = "false") Boolean updateSupport) throws Exception {
        List<EventRecordRespVO> list = ExcelUtils.read(file, EventRecordRespVO.class);
        int count = eventRecordService.importEventRecordList(list, updateSupport);
        return success(count > 0);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取大事统计数据")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:query')")
    public CommonResult<List<EventRecordStatisticsRespVO>> getEventRecordStatistics(@Valid EventRecordStatisticsReqVO reqVO) {
        List<EventRecordStatisticsRespVO> statistics = eventRecordService.getEventRecordStatistics(reqVO);
        return success(statistics);
    }

    @GetMapping("/export-statistics-excel")
    @Operation(summary = "导出大事统计 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportStatisticsExcel(@Valid EventRecordStatisticsReqVO reqVO, HttpServletResponse response) throws IOException {
        List<EventRecordStatisticsRespVO> statistics = eventRecordService.getEventRecordStatistics(reqVO);
        // 导出 Excel
        ExcelUtils.write(response, "大事统计.xls", "统计数据", EventRecordStatisticsRespVO.class, statistics);
    }

}
