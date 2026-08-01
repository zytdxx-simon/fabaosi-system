package cn.iocoder.yudao.framework.excel.core.convert;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Excel LocalDate 转换器
 * 支持多种日期格式：yyyy-MM-dd, yyyy/MM/dd, yyyy年MM月dd日, 以及 Excel 日期数字
 *
 * @author 法宝寺
 */
@Slf4j
public class LocalDateConvert implements Converter<LocalDate> {

    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("yyyy年MM月dd日"),
            DateTimeFormatter.ofPattern("yyyy-M-d"),
            DateTimeFormatter.ofPattern("yyyy/M/d"),
            DateTimeFormatter.ISO_LOCAL_DATE
    };

    @Override
    public Class<?> supportJavaTypeKey() {
        return LocalDate.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public WriteCellData<?> convertToExcelData(LocalDate value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }

    @Override
    public LocalDate convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                       GlobalConfiguration globalConfiguration) {
        if (cellData == null) {
            log.debug("[LocalDateConvert] cellData 为 null");
            return null;
        }

        log.info("[LocalDateConvert] 单元格类型: {}, 字符串值: {}, 数字值: {}", 
                cellData.getType(), cellData.getStringValue(), cellData.getNumberValue());

        // 处理数字类型（Excel 日期存储为数字）
        if (cellData.getType() == CellDataTypeEnum.NUMBER) {
            // Excel 日期数字转换为 LocalDate
            // Excel 的日期系统从 1900-01-01 开始（实际是 1899-12-30）
            double numValue = cellData.getNumberValue().doubleValue();
            LocalDate result = LocalDate.ofEpochDay((long) (numValue - 25569));
            log.info("[LocalDateConvert] 数字类型转换: {} -> {}", numValue, result);
            return result;
        }

        String value = cellData.getStringValue();
        if (value == null || value.trim().isEmpty()) {
            log.debug("[LocalDateConvert] 字符串值为空");
            return null;
        }
        value = value.trim();

        // 尝试多种日期格式
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                LocalDate result = LocalDate.parse(value, formatter);
                log.info("[LocalDateConvert] 格式 {} 匹配成功: {} -> {}", formatter, value, result);
                return result;
            } catch (DateTimeParseException e) {
                // 继续尝试下一个格式
            }
        }

        // 尝试解析为 LocalDateTime 然后取日期部分
        try {
            LocalDate result = LocalDateTime.parse(value).toLocalDate();
            log.info("[LocalDateConvert] LocalDateTime 解析成功: {} -> {}", value, result);
            return result;
        } catch (DateTimeParseException e) {
            // 忽略
        }

        // 所有格式都不匹配，返回 null 并记录警告
        log.warn("[LocalDateConvert] 无法解析日期: '{}'", value);
        return null;
    }
}
