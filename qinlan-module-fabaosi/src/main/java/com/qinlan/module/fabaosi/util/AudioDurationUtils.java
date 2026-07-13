package com.qinlan.module.fabaosi.util;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    /** 匹配 /admin-api/infra/file/{configId}/get/{path} 的正则 */
    private static final Pattern FILE_URL_PATTERN = Pattern.compile(
            "/admin-api/infra/file/(\\d+)/get/(.+)$");

    /** 匹配本地地址前缀的正则（localhost、127.0.0.1 或任何域名） */
    private static final Pattern LOCAL_PREFIX_PATTERN = Pattern.compile(
            "^https?://[^/]+");

    /**
     * 根据音频文件内容（字节数组）检测时长（秒）
     *
     * @param fileContent 文件内容
     * @param extension   文件扩展名（如 mp3、wav）
     * @return 时长（秒），检测失败返回 0
     */
    public static int detectDurationSeconds(byte[] fileContent, String extension) {
        if (fileContent == null || fileContent.length == 0) {
            return 0;
        }
        File tempFile = null;
        try {
            tempFile = File.createTempFile("audio_detect_", "." + extension);
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(fileContent);
            }
            return runFfprobe(tempFile);
        } catch (Exception e) {
            log.error("[detectDurationSeconds] 检测音频时长失败", e);
            return 0;
        } finally {
            if (tempFile != null) {
                tempFile.delete();
            }
        }
    }

    /**
     * 根据物理文件路径直接检测时长（秒），零拷贝，适用于本地存储的大文件
     * <p>
     * 直接将文件路径传给 ffprobe，无需将文件内容读入内存。
     * 对于 200MB+ 的音频文件，从原来的 2 分钟缩短到毫秒级。
     * </p>
     *
     * @param physicalPath 文件的物理路径（绝对路径）
     * @return 时长（秒），检测失败返回 0
     */
    public static int detectDurationByPath(String physicalPath) {
        if (physicalPath == null || physicalPath.isEmpty()) {
            return 0;
        }
        File file = new File(physicalPath);
        if (!file.exists()) {
            log.warn("[detectDurationByPath] 文件不存在: {}", physicalPath);
            return 0;
        }
        try {
            log.info("[detectDurationByPath] 直接检测本地文件, 路径: {}, 大小: {} 字节", physicalPath, file.length());
            return runFfprobe(file);
        } catch (Exception e) {
            log.error("[detectDurationByPath] 检测音频时长失败, path={}", physicalPath, e);
            return 0;
        }
    }

    /**
     * 从外部 URL 下载音频文件并检测时长（秒）
     * <p>
     * 适用于非本地文件系统的 URL（如 http://fqinf.weixiao51.com/mp3/xxx.mp3）
     * 策略：先尝试 Range 请求下载文件头部（快速），若 ffprobe 无法检测则降级为完整下载
     * </p>
     *
     * @param audioUrl 外部音频文件的完整 URL
     * @return 时长（秒），检测失败返回 0
     */
    public static int detectDurationFromUrl(String audioUrl) {
        if (audioUrl == null || audioUrl.isEmpty()) {
            return 0;
        }
        
        // 第一步：尝试 Range 请求下载文件头部（5MB），快速检测
        int duration = detectWithDurationRange(audioUrl, 5 * 1024 * 1024);
        if (duration > 0) {
            log.info("[detectDurationFromUrl] Range 请求检测成功: {} 秒", duration);
            return duration;
        }
        
        // 第二步：Range 请求失败，降级为完整下载
        log.info("[detectDurationFromUrl] Range 请求检测失败，降级为完整下载");
        return detectWithDurationRange(audioUrl, -1);
    }

    /**
     * 使用 Range 请求或完整下载检测时长
     * @param audioUrl 音频 URL
     * @param rangeBytes Range 大小（字节），-1 表示完整下载
     * @return 时长（秒），检测失败返回 0
     */
    private static int detectWithDurationRange(String audioUrl, long rangeBytes) {
        File tempFile = null;
        HttpURLConnection conn = null;
        try {
            String ext = getFileExtension(audioUrl);
            log.info("[detectDurationFromUrl] 下载外部音频文件: {}, Range={}", audioUrl, rangeBytes > 0 ? rangeBytes + "字节" : "完整");

            conn = (HttpURLConnection) new URL(audioUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(120000); // 完整下载需要更长的超时时间
            conn.setInstanceFollowRedirects(true);
            
            // 设置 Range 请求头（如果 rangeBytes > 0）
            if (rangeBytes > 0) {
                conn.setRequestProperty("Range", "bytes=0-" + (rangeBytes - 1));
            }
            
            int responseCode = conn.getResponseCode();
            // 206=部分内容 (Range 成功), 200=服务器不支持 Range 则返回全文
            if (responseCode != 206 && responseCode != 200) {
                log.warn("[detectDurationFromUrl] 下载失败, HTTP {}: {}", responseCode, audioUrl);
                return 0;
            }

            tempFile = File.createTempFile("audio_url_detect_", "." + ext);
            try (InputStream is = conn.getInputStream();
                 FileOutputStream fos = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
            log.info("[detectDurationFromUrl] 下载完成, 大小: {} 字节, HTTP {}", tempFile.length(), responseCode);
            return runFfprobe(tempFile);
        } catch (Exception e) {
            log.error("[detectDurationFromUrl] 检测外部音频时长失败: {}", audioUrl, e);
            return 0;
        } finally {
            if (tempFile != null) {
                boolean deleted = tempFile.delete();
                if (!deleted) {
                    tempFile.deleteOnExit();
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * 从音频 URL 中解析出 configId
     * <p>
     * 支持格式：
     * <ul>
     *   <li>/admin-api/infra/file/29/get/20260711/xxx.mp3</li>
     *   <li>http://localhost:58080/admin-api/infra/file/29/get/20260711/xxx.mp3</li>
     *   <li>https://eshare.top/admin-api/infra/file/29/get/20260711/xxx.mp3</li>
     *   <li>https://adm.fabaosi.cn/admin-api/infra/file/29/get/20260711/xxx.mp3</li>
     * </ul>
     * </p>
     *
     * @param audioUrl 音频文件的访问 URL
     * @return configId，返回 null 表示无法解析
     */
    public static Long parseConfigId(String audioUrl) {
        if (audioUrl == null) return null;
        // 先去除域名前缀（如果有）
        String normalizedUrl = normalizeUrl(audioUrl);
        Matcher matcher = FILE_URL_PATTERN.matcher(normalizedUrl);
        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        return null;
    }

    /**
     * 从音频 URL 中解析出文件路径（/get/ 之后的部分）
     *
     * @param audioUrl 音频文件的访问 URL
     * @return 文件路径，返回 null 表示无法解析
     */
    public static String parseFilePath(String audioUrl) {
        if (audioUrl == null) return null;
        // 先去除域名前缀（如果有）
        String normalizedUrl = normalizeUrl(audioUrl);
        Matcher matcher = FILE_URL_PATTERN.matcher(normalizedUrl);
        if (matcher.find()) {
            return matcher.group(2);
        }
        return null;
    }

    /**
     * 规范化 URL：去除域名前缀，只保留路径部分
     * 例如：https://adm.fabaosi.cn/admin-api/infra/file/29/get/xxx.mp3
     *      → /admin-api/infra/file/29/get/xxx.mp3
     */
    private static String normalizeUrl(String url) {
        if (url == null) return null;
        // 如果是 http:// 或 https:// 开头，去除域名部分
        if (url.startsWith("http://") || url.startsWith("https://")) {
            // 找到第三个斜杠的位置（http:// 或 https:// 之后）
            int protocolEnd = url.indexOf("://");
            if (protocolEnd > 0) {
                int pathStart = url.indexOf('/', protocolEnd + 3);
                if (pathStart > 0) {
                    return url.substring(pathStart);
                }
            }
        }
        return url;
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String url) {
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
     * 使用 ffprobe 检测音频文件时长
     * <p>
     * 命令: ffprobe -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 file
     * 输出: 纯数字秒数，如 5797.120000
     * </p>
     */
    private static int runFfprobe(File audioFile) throws Exception {
        log.info("[runFfprobe] 开始执行 ffprobe, 文件: {}, 大小: {} 字节", audioFile.getAbsolutePath(), audioFile.length());
        long startTime = System.currentTimeMillis();

        ProcessBuilder pb = new ProcessBuilder(
                FFPROBE_CMD,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                audioFile.getAbsolutePath()
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        log.info("[runFfprobe] ffprobe 进程已启动, pid 等待中...");

        // 先等待进程结束（带超时），再读取输出，避免 readLine 无限阻塞
        boolean finished = process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - startTime;
        log.info("[runFfprobe] ffprobe waitFor 返回, finished={}, 耗时={}ms", finished, elapsed);

        if (!finished) {
            process.destroyForcibly();
            log.warn("[runFfprobe] ffprobe 执行超时(30s), 已强制终止");
            return 0;
        }

        // 进程已结束，安全读取输出
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line.trim());
            }
            output = sb.toString();
        }
        log.info("[runFfprobe] ffprobe 输出: '{}'", output);

        if (output.isEmpty() || "N/A".equals(output)) {
            log.warn("[runFfprobe] ffprobe 无法获取时长, 输出: '{}'", output);
            return 0;
        }

        double duration = Double.parseDouble(output);
        int seconds = (int) Math.ceil(duration);
        log.info("[runFfprobe] 检测到音频时长: {} 秒 (原始: {})", seconds, output);
        return seconds;
    }
}
