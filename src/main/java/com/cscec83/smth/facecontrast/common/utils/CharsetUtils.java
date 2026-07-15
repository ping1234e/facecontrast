package com.cscec83.smth.facecontrast.common.utils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class CharsetUtils {

    /**
     * 智能检测并转换字节数组为字符串
     *
     * @param bytes 原始字节数组
     * @return 转换后的字符串
     */
    public static String smartConvert(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }

        // 尝试常见的字符集
        Charset[] charsets = {
                StandardCharsets.UTF_8,
                StandardCharsets.ISO_8859_1,
                Charset.forName("GBK"),
                Charset.forName("GB2312"),
                StandardCharsets.UTF_16,
                StandardCharsets.UTF_16BE,
                StandardCharsets.UTF_16LE
        };

        // 如果是海康威视设备，默认使用GBK
        String hikvisionResult = tryConvert(bytes, Charset.forName("GBK"));
        if (isValidText(hikvisionResult)) {
            return hikvisionResult;
        }

        // 尝试所有字符集
        for (Charset charset : charsets) {
            String result = tryConvert(bytes, charset);
            if (isValidText(result)) {
                return result;
            }
        }

        // 都不行，返回UTF-8的尝试结果
        return tryConvert(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 尝试用指定字符集转换
     */
    private static String tryConvert(byte[] bytes, Charset charset) {
        try {
            return new String(bytes, charset);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 判断是否为有效文本（简单验证）
     */
    private static boolean isValidText(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        // 检查是否包含常见的中文字符
        boolean hasChinese = text.matches(".*[\\u4e00-\\u9fa5].*");

        // 检查乱码字符比例
        long weirdCharCount = text.chars()
                .filter(c -> c < 32 && c != 9 && c != 10 && c != 13) // 控制字符
                .count();

        double weirdRatio = (double) weirdCharCount / text.length();

        return hasChinese && weirdRatio < 0.1; // 中文比例高，乱码比例低
    }

    /**
     * 修复常见的错误转换（ISO-8859-1转UTF-8）
     */
    public static String fixIso88591ToUtf8(String isoString) {
        if (isoString == null) return null;

        try {
            // 将ISO-8859-1字符串转回字节
            byte[] isoBytes = isoString.getBytes(StandardCharsets.ISO_8859_1);

            // 尝试用UTF-8解码
            return new String(isoBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return isoString;
        }
    }

    /**
     * 专门处理海康威视设备的字符编码
     * 海康设备通常使用GBK编码
     */
    public static String convertHikvisionBytes(byte[] bytes) {
        if (bytes == null) return "";

        try {
            // 尝试GBK（海康常用）
            String result = new String(bytes, "GBK");

            // 如果GBK解码有乱码，尝试UTF-8
            if (hasGarbledChars(result)) {
                result = new String(bytes, StandardCharsets.UTF_8);
            }

            return result;
        } catch (Exception e) {
            try {
                return new String(bytes, StandardCharsets.UTF_8);
            } catch (Exception ex) {
                return new String(bytes, StandardCharsets.ISO_8859_1);
            }
        }
    }

    /**
     * 检查字符串是否包含乱码字符
     */
    private static boolean hasGarbledChars(String text) {
        if (text == null) return false;

        // 常见乱码字符：��、�、�等
        return text.contains("�") ||
                text.contains("?") && countOccurrences(text, '?') > text.length() / 4;
    }

    private static int countOccurrences(String str, char ch) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == ch) count++;
        }
        return count;
    }

    /**
     * 检查是否为有效的中文字符串
     */
    public static boolean isValidChinese(String text) {
        if (text == null || text.isEmpty()) return false;

        // 检查是否包含中文字符
        boolean hasChinese = text.matches(".*[\\u4e00-\\u9fa5].*");

        // 检查乱码字符（替换字符 �）
        boolean hasReplacementChar = text.contains("�");

        // 检查控制字符（除了常见的空白符）
        boolean hasControlChars = text.matches(".*[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F].*");

        return hasChinese && !hasReplacementChar && !hasControlChars;
    }

    /**
     * 调试工具：显示所有可能的解码结果
     */
    public static void debugAllDecodings(byte[] data) {
        System.out.println("\n=== 所有编码尝试 ===");

        String[] encodings = {
                "GBK", "GB2312", "GB18030",
                "UTF-8", "UTF-16", "UTF-16BE", "UTF-16LE",
                "ISO-8859-1", "Windows-1252",
                "Big5", "Shift_JIS"
        };

        for (String encoding : encodings) {
            try {
                String result = new String(data, encoding);
                System.out.printf("%-15s: %-20s | 有效中文: %-5s | 乱码: %-5s%n",
                        encoding,
                        result.length() > 10 ? result.substring(0, 10) + "..." : result,
                        isValidChinese(result) ? "是" : "否",
                        hasGarbledChars(result) ? "是" : "否");
            } catch (Exception e) {
                System.out.printf("%-15s: 错误 - %s%n", encoding, e.getMessage());
            }
        }
    }
}
