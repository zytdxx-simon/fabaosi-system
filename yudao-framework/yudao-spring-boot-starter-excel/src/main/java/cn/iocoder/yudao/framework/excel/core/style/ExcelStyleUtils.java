package cn.iocoder.yudao.framework.excel.core.style;

import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.write.metadata.style.WriteCellStyle;
import cn.idev.excel.write.metadata.style.WriteFont;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import java.util.List;

/**
 * Excel 样式工具类
 * 
 * 提供与导入模板一致的表头和内容样式
 *
 * @author 法宝寺
 */
public class ExcelStyleUtils {

    /**
     * 获取表头样式：无背景色，仅加粗，居中对齐，11号字
     */
    public static WriteCellStyle getHeadStyle() {
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        
        // 字体：加粗，11号
        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setBold(true);
        headWriteFont.setFontHeightInPoints((short) 11);
        headWriteCellStyle.setWriteFont(headWriteFont);
        
        // 完全去除背景色（不设置任何填充）
        headWriteCellStyle.setFillPatternType(FillPatternType.NO_FILL);
        
        // 居中对齐
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        return headWriteCellStyle;
    }

    /**
     * 获取内容样式：居中对齐
     */
    public static WriteCellStyle getContentStyle() {
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        
        // 字体：11号
        WriteFont contentWriteFont = new WriteFont();
        contentWriteFont.setFontHeightInPoints((short) 11);
        contentWriteCellStyle.setWriteFont(contentWriteFont);
        
        // 居中对齐
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        contentWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        return contentWriteCellStyle;
    }
}
