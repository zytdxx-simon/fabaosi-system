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
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
@Slf4j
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
        // 使用 POI 直接读取，避免 EasyExcel 转换器对日期单元格的兼容问题
        List<EventRecordRespVO> list = readExcelByPoi(file);
        log.info("[importExcel] POI读取完成，共 {} 条数据", list.size());
        if (!list.isEmpty()) {
            EventRecordRespVO first = list.get(0);
            log.info("[importExcel] 第一条数据: eventDate={}, weekday={}, eventType={}, content={}",
                    first.getEventDate(), first.getWeekday(), first.getEventType(), first.getContent());
        }
        int count = eventRecordService.importEventRecordList(list, updateSupport);
        return success(count > 0);
    }

    /**
     * 使用 POI 直接读取 Excel 文件，手动解析每一行数据
     * 能正确处理日期格式的单元格（不会被转为 null）
     */
    private List<EventRecordRespVO> readExcelByPoi(MultipartFile file) throws IOException {
        List<EventRecordRespVO> result = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                log.warn("[readExcelByPoi] Excel 无 sheet");
                return result;
            }

            // 读取表头，建立列索引 -> 字段名的映射
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                log.warn("[readExcelByPoi] 表头行为空");
                return result;
            }
            java.util.Map<Integer, String> colMap = new java.util.LinkedHashMap<>();
            for (int c = 0; c < headerRow.getLastCellNum(); c++) {
                String header = getCellString(headerRow.getCell(c));
                if (header != null && !header.trim().isEmpty()) {
                    colMap.put(c, header.trim());
                }
            }
            log.info("[readExcelByPoi] 表头映射: {}", colMap);
            // 调试：打印每个表头的字符编码，发现隐藏字符
            for (java.util.Map.Entry<Integer, String> e : colMap.entrySet()) {
                log.info("[readExcelByPoi] 表头列{}: '{}', chars={}", e.getKey(), e.getValue(), charsOf(e.getValue()));
            }

            // 遍历数据行
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                EventRecordRespVO vo = new EventRecordRespVO();
                boolean hasValue = false;
                for (java.util.Map.Entry<Integer, String> entry : colMap.entrySet()) {
                    int col = entry.getKey();
                    String fieldName = entry.getValue();
                    Cell cell = row.getCell(col);
                    if (cell == null) continue;

                    String value = getCellValueWithDate(cell);
                    if (value == null || value.trim().isEmpty()) continue;
                    hasValue = true;

                    if (fieldName.contains("日期")) {
                        vo.setEventDate(value);
                    } else if (fieldName.contains("事务") || fieldName.contains("类型")) {
                        vo.setEventType(value);
                    } else if (fieldName.contains("内容") || fieldName.contains("记录")) {
                        vo.setContent(value);
                    } else if (fieldName.contains("备注")) {
                        vo.setRemark(value);
                    } else if (fieldName.contains("星期") || fieldName.contains("周") || fieldName.contains("几周")) {
                        // 忽略 Excel 中的星期和第几周列，后续根据日期自动计算
                        log.debug("[readExcelByPoi] 跳过列 '{}'，将根据日期自动计算", fieldName);
                    } else {
                        log.debug("[readExcelByPoi] 未映射的列: '{}', chars={}", fieldName, charsOf(fieldName));
                    }
                }
                // 根据日期自动计算星期和第几周
                if (vo.getEventDate() != null && !vo.getEventDate().trim().isEmpty()) {
                    try {
                        LocalDate date = LocalDate.parse(vo.getEventDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                        // 计算星期几（中文格式，如“星期一”）
                        String[] weekdays = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
                        int dayOfWeek = date.getDayOfWeek().getValue(); // 1=周一 ... 7=周日
                        vo.setWeekday(weekdays[dayOfWeek - 1]);
                        // 计算第几周（ISO 8601，周一为一周开始）
                        WeekFields weekFields = WeekFields.of(Locale.CHINA);
                        vo.setWeekNumber(String.valueOf(date.get(weekFields.weekOfWeekBasedYear())));
                    } catch (Exception e) {
                        log.warn("[readExcelByPoi] 日期解析或计算失败: '{}', error={}", vo.getEventDate(), e.getMessage());
                    }
                }
                if (hasValue) {
                    result.add(vo);
                }
            }
        }
        return result;
    }

    /**
     * 获取单元格字符串值，特别处理日期类型
     */
    private String getCellValueWithDate(Cell cell) {
        if (cell == null) return null;
        CellType cellType = cell.getCellType();
        switch (cellType) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // 关键：判断是否是日期格式
                if (DateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    if (date != null) {
                        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                        return localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    }
                }
                // 普通数字，去掉小数点
                double numVal = cell.getNumericCellValue();
                if (numVal == Math.floor(numVal)) {
                    return String.valueOf((long) numVal);
                }
                return String.valueOf(numVal);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                // 公式单元格，尝试获取计算后的值
                try {
                    if (cell.getCachedFormulaResultType() == CellType.NUMERIC) {
                        if (DateUtil.isCellDateFormatted(cell)) {
                            Date date = cell.getDateCellValue();
                            if (date != null) {
                                LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                                return localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                            }
                        }
                        double val = cell.getNumericCellValue();
                        if (val == Math.floor(val)) {
                            return String.valueOf((long) val);
                        }
                        return String.valueOf(val);
                    } else if (cell.getCachedFormulaResultType() == CellType.STRING) {
                        return cell.getStringCellValue();
                    }
                } catch (Exception e) {
                    log.warn("[getCellValueWithDate] 公式单元格解析失败: {}", e.getMessage());
                }
                return cell.getCellFormula();
            case BLANK:
                return null;
            default:
                return null;
        }
    }

    /**
     * 安全获取单元格字符串值
     */
    private String getCellString(Cell cell) {
        if (cell == null) return null;
        CellType cellType = cell.getCellType();
        if (cellType == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cellType == CellType.NUMERIC) {
            double val = cell.getNumericCellValue();
            if (val == Math.floor(val)) {
                return String.valueOf((long) val);
            }
            return String.valueOf(val);
        }
        return null;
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

    @GetMapping("/distinct-event-types")
    @Operation(summary = "获取去重的事务类型列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:event-record:query')")
    public CommonResult<List<String>> getDistinctEventTypes() {
        return success(eventRecordService.getDistinctEventTypes());
    }

    /**
     * 调试用：输出字符串中每个字符的 Unicode 编码，用于发现隐藏字符
     */
    private String charsOf(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(String.format("[%d]='%c'(U+%04X) ", i, c, (int) c));
        }
        return sb.toString();
    }

}
