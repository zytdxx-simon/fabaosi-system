package com.qinlan.module.fabaosi.controller.admin.eventrecord.converter;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Excel 日期单元格 -> String 转换器
 * <p>
 * 兼容所有可能的单元格类型：STRING、NUMBER、DATE 等，
 * 将各种日期格式统一转换为 yyyy-MM-dd 字符串。
 * </p>
 */
@Slf4j
public class DateStringConverter implements Converter<String> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("yyyy年MM月dd日"),
            DateTimeFormatter.ofPattern("yyyy-M-d"),
            DateTimeFormatter.ofPattern("yyyy/M/d"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        // 显式指定 converter 时，此值不影响调用
        return CellDataTypeEnum.STRING;
    }

    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        if (cellData == null) {
            log.warn("[DateStringConverter] cellData 为 null");
            return null;
        }

        CellDataTypeEnum cellType = cellData.getType();
        log.info("[DateStringConverter] 单元格类型={}, stringValue={}, numberValue={}", 
                cellType, cellData.getStringValue(), cellData.getNumberValue());

        if (cellType == null) {
            return null;
        }

        switch (cellType) {
            case STRING:
                return parseStringDate(cellData.getStringValue());

            case NUMBER:
                return convertNumberToDate(cellData.getNumberValue());

            case DATE:
                return convertDateCell(cellData);

            case BOOLEAN:
                return cellData.getBooleanValue() != null ? cellData.getBooleanValue().toString() : null;

            case EMPTY:
                return null;

            default:
                // 兜底：尝试 getStringValue
                String fallback = cellData.getStringValue();
                if (fallback != null && !fallback.trim().isEmpty()) {
                    return parseStringDate(fallback);
                }
                log.warn("[DateStringConverter] 未处理的单元格类型: {}, 尝试 getDataFormatData: {}", 
                        cellType, cellData.getDataFormatData());
                return null;
        }
    }

    /**
     * 处理 DATE 类型的单元格（底层也是数值存储）
     */
    private String convertDateCell(ReadCellData<?> cellData) {
        // DATE 类型底层也是数值，用 getNumberValue 获取
        if (cellData.getNumberValue() != null) {
            return convertNumberToDate(cellData.getNumberValue());
        }

        // 兜底：尝试 getStringValue
        String strVal = cellData.getStringValue();
        if (strVal != null && !strVal.trim().isEmpty()) {
            return parseStringDate(strVal);
        }

        log.warn("[DateStringConverter] DATE类型单元格所有取值方式均为null");
        return null;
    }

    /**
     * 处理 NUMBER 类型的单元格（Excel 日期底层存储为数字）
     */
    private String convertNumberToDate(BigDecimal numberValue) {
        if (numberValue == null) {
            return null;
        }
        double numValue = numberValue.doubleValue();
        if (numValue <= 0) {
            return numberValue.toPlainString();
        }
        try {
            // Excel epoch 偏移量：25569 = 1899-12-30 到 1970-01-01 的天数差
            LocalDate date = LocalDate.ofEpochDay(Math.round(numValue) - 25569);
            String result = date.format(DATE_FORMATTER);
            log.info("[DateStringConverter] NUMBER类型 -> {} -> {}", numValue, result);
            return result;
        } catch (Exception e) {
            log.warn("[DateStringConverter] NUMBER日期转换失败: {}", numValue);
            return numberValue.toPlainString();
        }
    }

    /**
     * 解析字符串日期，支持多种格式
     */
    private String parseStringDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return value;
        }
        value = value.trim();

        // 尝试各种日期格式
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                LocalDate date = LocalDate.parse(value, formatter);
                String result = date.format(DATE_FORMATTER);
                log.info("[DateStringConverter] STRING类型格式 {} 匹配: {} -> {}", formatter, value, result);
                return result;
            } catch (DateTimeParseException e) {
                // 继续尝试
            }
        }

        // 尝试解析为 LocalDateTime 取日期部分
        try {
            LocalDateTime dateTime = LocalDateTime.parse(value);
            String result = dateTime.toLocalDate().format(DATE_FORMATTER);
            log.info("[DateStringConverter] LocalDateTime解析: {} -> {}", value, result);
            return result;
        } catch (DateTimeParseException e) {
            // 忽略
        }

        // 尝试作为数字字符串（可能是 Excel 日期数字的文本形式）
        try {
            double numValue = Double.parseDouble(value);
            if (numValue > 0) {
                LocalDate date = LocalDate.ofEpochDay(Math.round(numValue) - 25569);
                String result = date.format(DATE_FORMATTER);
                log.info("[DateStringConverter] 数字字符串解析: {} -> {}", value, result);
                return result;
            }
        } catch (NumberFormatException e) {
            // 不是数字
        }

        // 所有格式都不匹配，返回原始值（而不是 null），至少保留数据
        log.warn("[DateStringConverter] 无法解析日期字符串 '{}', 返回原始值", value);
        return value;
    }

    @Override
    public WriteCellData<String> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) {
        return new WriteCellData<>(value != null ? value : "");
    }
}
