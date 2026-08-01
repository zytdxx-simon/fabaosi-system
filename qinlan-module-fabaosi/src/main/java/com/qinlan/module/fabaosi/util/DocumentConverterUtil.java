package com.qinlan.module.fabaosi.util;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.RectangleReadOnly;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * 文档转换工具类：将 Word(docx) / PPT(pptx) 转换为 PDF
 *
 * @author fabaosi
 */
@Slf4j
public class DocumentConverterUtil {

    /**
     * 将文档内容转换为 PDF 字节数组
     *
     * @param content  文件内容字节数组
     * @param fileName 文件名（含后缀，小写）
     * @return PDF 字节数组
     */
    public static byte[] convertToPdf(byte[] content, String fileName) throws Exception {
        if (fileName.endsWith(".docx")) {
            return convertDocxToPdf(content);
        } else if (fileName.endsWith(".pptx")) {
            return convertPptxToPdf(content);
        } else if (fileName.endsWith(".doc")) {
            throw new UnsupportedOperationException("暂不支持 .doc 格式，请转换为 .docx 格式后上传");
        } else if (fileName.endsWith(".ppt")) {
            throw new UnsupportedOperationException("暂不支持 .ppt 格式，请转换为 .pptx 格式后上传");
        }
        throw new UnsupportedOperationException("不支持的文件格式: " + fileName);
    }

    /**
     * 将 DOCX 转换为 PDF
     * 使用 Apache POI 读取文档内容，使用 iText 生成 PDF
     */
    private static byte[] convertDocxToPdf(byte[] content) throws Exception {
        log.info("[convertDocxToPdf] 开始转换 DOCX 文件, 大小: {} 字节", content.length);
        long startTime = System.currentTimeMillis();

        try (XWPFDocument document = new XWPFDocument(new java.io.ByteArrayInputStream(content));
             ByteArrayOutputStream pdfOut = new ByteArrayOutputStream()) {

            // 创建 PDF 文档，使用 A4 页面
            com.itextpdf.text.Document pdfDoc = new com.itextpdf.text.Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter writer = PdfWriter.getInstance(pdfDoc, pdfOut);
            pdfDoc.open();

            // 注册中文字体支持（使用 iText 内置的 CJK 字体）
            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            com.itextpdf.text.Font chineseFont = new com.itextpdf.text.Font(bfChinese, 12, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font chineseBoldFont = new com.itextpdf.text.Font(bfChinese, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(bfChinese, 16, com.itextpdf.text.Font.BOLD);

            // 遍历文档段落
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                String text = paragraph.getText();
                if (text == null || text.trim().isEmpty()) {
                    pdfDoc.add(Chunk.NEWLINE);
                    continue;
                }

                // 根据样式判断标题级别
                String style = paragraph.getStyle();
                com.itextpdf.text.Font fontToUse = chineseFont;
                if (style != null) {
                    if (style.startsWith("Heading1") || style.equals("1")) {
                        fontToUse = titleFont;
                    } else if (style.startsWith("Heading") || style.matches("[2-9]")) {
                        fontToUse = chineseBoldFont;
                    }
                }

                // 检查是否有加粗
                boolean isBold = false;
                for (XWPFRun run : paragraph.getRuns()) {
                    if (run.isBold()) {
                        isBold = true;
                        break;
                    }
                }
                if (isBold && fontToUse == chineseFont) {
                    fontToUse = chineseBoldFont;
                }

                Paragraph pdfParagraph = new Paragraph();
                pdfParagraph.setSpacingAfter(6);
                pdfParagraph.setSpacingBefore(2);

                // 如果有 runs，逐个处理以保留格式
                if (!paragraph.getRuns().isEmpty()) {
                    for (XWPFRun run : paragraph.getRuns()) {
                        String runText = run.getText(0);
                        if (runText != null && !runText.isEmpty()) {
                            int fontStyle = com.itextpdf.text.Font.NORMAL;
                            if (run.isBold()) fontStyle |= com.itextpdf.text.Font.BOLD;
                            if (run.isItalic()) fontStyle |= com.itextpdf.text.Font.ITALIC;
                            float fontSize = 12f;
                            try {
                                double fs = run.getFontSize();
                                if (fs > 0) fontSize = (float) fs;
                            } catch (Exception e) { /* ignore */ }
                            com.itextpdf.text.Font runFont = new com.itextpdf.text.Font(bfChinese, fontSize, fontStyle);
                            Chunk chunk = new Chunk(runText, runFont);
                            pdfParagraph.add(chunk);
                        }
                    }
                } else {
                    pdfParagraph.add(new Chunk(text, fontToUse));
                }

                pdfDoc.add(pdfParagraph);
            }

            // 处理表格
            List<XWPFTable> tables = document.getTables();
            for (XWPFTable table : tables) {
                int numCols = table.getRow(0) != null ? table.getRow(0).getTableCells().size() : 1;
                PdfPTable pdfTable = new PdfPTable(numCols);
                pdfTable.setWidthPercentage(100);
                pdfTable.setSpacingBefore(10);
                pdfTable.setSpacingAfter(10);

                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String cellText = cell.getText();
                        PdfPCell pdfCell = new PdfPCell(new Phrase(cellText != null ? cellText : "", chineseFont));
                        pdfCell.setPadding(5);
                        pdfCell.setBorderWidth(0.5f);

                        // 检查单元格背景色
                        String bgColorStr = cell.getColor();
                        if (bgColorStr != null && !bgColorStr.isEmpty()) {
                            try {
                                // POI 5.x 返回十六进制颜色字符串，如 "FF0000"
                                String hex = bgColorStr.startsWith("#") ? bgColorStr.substring(1) : bgColorStr;
                                if (hex.length() == 6) {
                                    int r = Integer.parseInt(hex.substring(0, 2), 16);
                                    int g = Integer.parseInt(hex.substring(2, 4), 16);
                                    int b = Integer.parseInt(hex.substring(4, 6), 16);
                                    pdfCell.setBackgroundColor(new BaseColor(r, g, b));
                                }
                            } catch (Exception e) {
                                // 忽略颜色解析错误
                            }
                        }
                        pdfTable.addCell(pdfCell);
                    }
                }
                pdfDoc.add(pdfTable);
            }

            pdfDoc.close();
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("[convertDocxToPdf] DOCX 转换完成, PDF 大小: {} 字节, 耗时: {}ms", pdfOut.size(), elapsed);
            return pdfOut.toByteArray();
        }
    }

    /**
     * 将 PPTX 转换为 PDF
     * 使用 Apache POI 读取幻灯片，将每张幻灯片渲染为图片，然后放入 PDF 页面
     */
    private static byte[] convertPptxToPdf(byte[] content) throws Exception {
        log.info("[convertPptxToPdf] 开始转换 PPTX 文件, 大小: {} 字节", content.length);
        long startTime = System.currentTimeMillis();

        try (XMLSlideShow pptx = new XMLSlideShow(new java.io.ByteArrayInputStream(content));
             ByteArrayOutputStream pdfOut = new ByteArrayOutputStream()) {

            // 获取幻灯片尺寸
            Dimension pageSize = pptx.getPageSize();
            int slideWidth = pageSize.width;
            int slideHeight = pageSize.height;

            // 创建 PDF 文档，使用与 PPT 匹配的尺寸
            com.itextpdf.text.Document pdfDoc = new com.itextpdf.text.Document(
                    new RectangleReadOnly(slideWidth * 0.75f, slideHeight * 0.75f), 0, 0, 0, 0);
            PdfWriter writer = PdfWriter.getInstance(pdfDoc, pdfOut);
            pdfDoc.open();

            List<XSLFSlide> slides = pptx.getSlides();
            log.info("[convertPptxToPdf] 共 {} 张幻灯片", slides.size());

            for (int i = 0; i < slides.size(); i++) {
                XSLFSlide slide = slides.get(i);

                // 渲染幻灯片为图片
                BufferedImage image = new BufferedImage(slideWidth, slideHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // 填充白色背景
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, slideWidth, slideHeight);

                // 绘制幻灯片内容
                try {
                    slide.draw(graphics);
                } catch (Exception e) {
                    log.warn("[convertPptxToPdf] 绘制第 {} 张幻灯片时出错: {}", i + 1, e.getMessage());
                    graphics.setColor(Color.RED);
                    graphics.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 24));
                    graphics.drawString("(幻灯片内容渲染失败)", 50, slideHeight / 2);
                }
                graphics.dispose();

                // 将图片写入 PDF
                try {
                    ByteArrayOutputStream imgOut = new ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(image, "png", imgOut);
                    byte[] imgBytes = imgOut.toByteArray();
                    Image pdfImage = Image.getInstance(imgBytes);
                    pdfImage.scaleToFit(slideWidth * 0.75f, slideHeight * 0.75f);
                    pdfImage.setAbsolutePosition(0, 0);
                    pdfDoc.add(pdfImage);
                } catch (Exception e) {
                    log.warn("[convertPptxToPdf] 将幻灯片 {} 写入 PDF 时出错: {}", i + 1, e.getMessage());
                }

                // 如果不是最后一张，添加新页
                if (i < slides.size() - 1) {
                    pdfDoc.newPage();
                }
            }

            pdfDoc.close();
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("[convertPptxToPdf] PPTX 转换完成, PDF 大小: {} 字节, 耗时: {}ms", pdfOut.size(), elapsed);
            return pdfOut.toByteArray();
        }
    }
}
