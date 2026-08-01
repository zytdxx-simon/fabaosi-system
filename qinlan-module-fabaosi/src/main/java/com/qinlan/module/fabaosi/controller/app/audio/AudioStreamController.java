package com.qinlan.module.fabaosi.controller.app.audio;

import cn.iocoder.yudao.module.infra.service.file.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * 音频/视频流式播放 Controller
 * 支持 HTTP Range 请求（206 Partial Content），解决移动端拖动进度条需要等待的体验问题
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 音视频流")
@RestController
@RequestMapping("/fabaosi/audio")
@Validated
@Slf4j
public class AudioStreamController {

    @Resource
    private FileService fileService;

    /**
     * 默认文件配置ID（本地存储）
     */
    private static final Long DEFAULT_CONFIG_ID = 1L;

    /**
     * 每次读取的缓冲区大小：64KB
     */
    private static final int BUFFER_SIZE = 65536;

    @GetMapping("/stream")
    @PermitAll
    @Operation(summary = "流式播放音视频文件（支持 Range 请求）")
    @Parameter(name = "path", description = "文件相对路径（需 URL 编码）", required = true)
    public void stream(HttpServletRequest request,
                       HttpServletResponse response,
                       @RequestParam("path") String path) throws Exception {
        // 1. 解码路径
        String decodedPath = URLDecoder.decode(path, StandardCharsets.UTF_8.name());

        // 2. 获取文件物理路径
        String filePath = fileService.getFilePath(DEFAULT_CONFIG_ID, decodedPath);
        if (filePath == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            log.warn("[stream] 文件不存在: path={}, filePath={}", decodedPath, filePath);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        long fileLength = file.length();
        String fileName = file.getName();

        // 3. 根据文件扩展名设置 Content-Type
        String contentType = getContentType(fileName);
        response.setContentType(contentType);
        response.setHeader("Accept-Ranges", "bytes");

        // 4. 处理 Range 请求
        String rangeHeader = request.getHeader("Range");
        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            handleRangeRequest(response, file, fileLength, rangeHeader);
        } else {
            // 无 Range 头，返回完整文件
            handleFullRequest(response, file, fileLength);
        }
    }

    /**
     * 处理 Range 请求，返回 206 Partial Content
     */
    private void handleRangeRequest(HttpServletResponse response, File file,
                                     long fileLength, String rangeHeader) throws IOException {
        // 解析 Range: bytes=start-end（end 可能为空表示到末尾）
        String rangeValue = rangeHeader.substring("bytes=".length());
        String[] parts = rangeValue.split("-");
        long start = Long.parseLong(parts[0]);
        long end = (parts.length > 1 && !parts[1].isEmpty())
                ? Long.parseLong(parts[1])
                : fileLength - 1;

        // 边界修正
        if (end >= fileLength) {
            end = fileLength - 1;
        }
        if (start > end) {
            response.setStatus(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
            response.setHeader("Content-Range", "bytes */" + fileLength);
            return;
        }

        long contentLength = end - start + 1;

        // 设置 206 响应头
        response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
        response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
        response.setHeader("Content-Length", String.valueOf(contentLength));

        // 流式输出指定范围的数据
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            raf.seek(start);
            OutputStream out = response.getOutputStream();
            byte[] buffer = new byte[BUFFER_SIZE];
            long remaining = contentLength;
            while (remaining > 0) {
                int bytesToRead = (int) Math.min(remaining, BUFFER_SIZE);
                int bytesRead = raf.read(buffer, 0, bytesToRead);
                if (bytesRead == -1) break;
                out.write(buffer, 0, bytesRead);
                remaining -= bytesRead;
            }
            out.flush();
        }
    }

    /**
     * 处理完整文件请求，返回 200
     */
    private void handleFullRequest(HttpServletResponse response, File file,
                                    long fileLength) throws IOException {
        response.setHeader("Content-Length", String.valueOf(fileLength));
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        }
    }

    /**
     * 根据文件扩展名获取 Content-Type
     */
    private String getContentType(String fileName) {
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".mp3")) return "audio/mpeg";
        if (lowerName.endsWith(".wav")) return "audio/wav";
        if (lowerName.endsWith(".ogg") || lowerName.endsWith(".oga")) return "audio/ogg";
        if (lowerName.endsWith(".m4a")) return "audio/mp4";
        if (lowerName.endsWith(".flac")) return "audio/flac";
        if (lowerName.endsWith(".aac")) return "audio/aac";
        if (lowerName.endsWith(".mp4")) return "video/mp4";
        if (lowerName.endsWith(".webm")) return "video/webm";
        if (lowerName.endsWith(".mov")) return "video/quicktime";
        if (lowerName.endsWith(".avi")) return "video/x-msvideo";
        if (lowerName.endsWith(".mkv")) return "video/x-matroska";
        return "application/octet-stream";
    }
}