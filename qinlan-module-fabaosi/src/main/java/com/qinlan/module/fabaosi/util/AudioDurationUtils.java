package com.qinlan.module.fabaosi.util;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

/**
 * 音频时长检测工具类
 * <p>
 * 使用 ffprobe（FFmpeg 套件）读取音频文件头部信息获取精确时长。
 * 支持 MP3、WAV、M4A、AAC、OGG、FLAC 等常见格式。
 * 仅读取头部元数据，不转码，长短文件均秒出。
 * </p>
 * <p>
 * 前置条件：服务器需安装 FFmpeg，确保 ffprobe 命令在 PATH 中可用。
 * </p>
 *
 * @author fabaosi
 */
@Slf4j
public class AudioDurationUtils {

    private static final String FFPROBE_CMD = "ffprobe";

    /**
     * 根据音频文件 URL 检测时长（秒）
     * <p>
     * 音频 URL 格式如：/admin-api/infra/file/29/get/20260711/xxx.mp3
     * 会通过本地 HTTP 接口下载文件内容，再用 ffprobe 解析时长。
     * </p>
     *
     * @param audioUrl 音频文件的访问 URL（相对路径或完整 URL）
     * @return 时长（秒），检测失败返回 0
     */
    public static int detectDurationSeconds(String audioUrl) {
        if (audioUrl == null || audioUrl.isEmpty()) {
            return 0;
        }
        try {
            // 1. 从 URL 中提取 configId 和 path，构造本地 API 地址
            String localUrl = resolveLocalUrl(audioUrl);
            if (localUrl == null) {
                log.warn("[detectDurationSeconds] 无法解析音频 URL: {}", audioUrl);
                return 0;
            }

            // 2. 下载文件到临时文件
            String ext = getFileExtension(audioUrl);
            File tempFile = downloadToTempFile(localUrl, ext);
            if (tempFile == null || !tempFile.exists() || tempFile.length() == 0) {
                log.warn("[detectDurationSeconds] 文件下载失败: {}", localUrl);
                return 0;
            }

            try {
                // 3. 用 ffprobe 检测时长
                return runFfprobe(tempFile);
            } finally {
                // 4. 清理临时文件
                tempFile.delete();
            }
        } catch (Exception e) {
            log.error("[detectDurationSeconds] 检测音频时长失败: {}", audioUrl, e);
            return 0;
        }
    }

    /**
     * 将音频 URL 解析为本地可访问的 URL
     * <p>
     * 输入: /admin-api/infra/file/29/get/20260711/xxx.mp3
     *       或 http://xxx/admin-api/infra/file/29/get/20260711/xxx.mp3
     * 输出: 以 /admin-api/infra/file/ 开头的相对路径
     * </p>
     */
    private static String resolveLocalUrl(String audioUrl) {
        if (audioUrl == null) return null;
        // 提取 /admin-api/infra/file/ 之后的部分
        int idx = audioUrl.indexOf("/admin-api/infra/file/");
        if (idx < 0) {
            // 尝试直接作为相对路径使用
            if (audioUrl.startsWith("/")) {
                return audioUrl;
            }
            return "/" + audioUrl;
        }
        return audioUrl.substring(idx);
    }

    /**
     * 通过本地 HTTP 接口下载文件到临时文件
     */
    private static File downloadToTempFile(String localUrl, String ext) throws IOException {
        // 构造完整的本地 URL（通过后端自身访问文件接口）
        // 对路径中的中文等特殊字符进行 URL 编码（保留 / 分隔符）
        String encodedPath = encodeUrlPath(localUrl);
        String fullUrl = "http://localhost:58080" + encodedPath;
        log.info("[downloadToTempFile] 下载音频文件: {}", fullUrl);

        HttpURLConnection conn = (HttpURLConnection) new URL(fullUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(60000);

        if (conn.getResponseCode() != 200) {
            log.warn("[downloadToTempFile] 文件下载失败, HTTP {}: {}", conn.getResponseCode(), fullUrl);
            conn.disconnect();
            return null;
        }

        // 写入临时文件
        File tempFile = File.createTempFile("audio_detect_", "." + ext);
        try (InputStream is = conn.getInputStream();
             FileOutputStream fos = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        } finally {
            conn.disconnect();
        }

        log.info("[downloadToTempFile] 下载完成, 大小: {} 字节, 临时文件: {}", tempFile.length(), tempFile.getAbsolutePath());
        return tempFile;
    }

    /**
     * 使用 ffprobe 检测音频文件时长
     * <p>
     * 命令: ffprobe -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 file
     * 输出: 纯数字秒数，如 5797.120000
     * </p>
     */
    private static int runFfprobe(File audioFile) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
                FFPROBE_CMD,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                audioFile.getAbsolutePath()
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line.trim());
            }
            output = sb.toString();
        }

        boolean finished = process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            log.warn("[runFfprobe] ffprobe 执行超时");
            return 0;
        }

        if (output.isEmpty() || "N/A".equals(output)) {
            log.warn("[runFfprobe] ffprobe 无法获取时长, 输出: '{}'", output);
            return 0;
        }

        double duration = Double.parseDouble(output);
        int seconds = (int) Math.ceil(duration);
        log.info("[runFfprobe] 检测到音频时长: {} 秒 (原始: {})", seconds, output);
        return seconds;
    }

    /**
     * 获取文件扩展名
     */
    private static String getFileExtension(String url) {
        if (url == null) return "mp3";
        // 去掉查询参数
        int queryIdx = url.indexOf('?');
        String cleanUrl = queryIdx > 0 ? url.substring(0, queryIdx) : url;
        int dotIdx = cleanUrl.lastIndexOf('.');
        if (dotIdx >= 0 && dotIdx < cleanUrl.length() - 1) {
            return cleanUrl.substring(dotIdx + 1).toLowerCase();
        }
        return "mp3";
    }

    /**
     * 对 URL 路径中的每个段进行 URL 编码（保留 / 分隔符）
     * 解决中文文件名等特殊字符导致 Tomcat 拒绝请求的问题
     */
    private static String encodeUrlPath(String path) {
        if (path == null) return "";
        String[] segments = path.split("/", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < segments.length; i++) {
            if (i > 0) sb.append('/');
            String segment = segments[i];
            if (!segment.isEmpty()) {
                try {
                    sb.append(java.net.URLEncoder.encode(segment, "UTF-8"));
                } catch (java.io.UnsupportedEncodingException e) {
                    sb.append(segment);
                }
            }
        }
        return sb.toString();
    }
}
