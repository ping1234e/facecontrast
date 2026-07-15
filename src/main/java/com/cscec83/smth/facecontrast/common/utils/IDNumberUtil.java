package com.cscec83.smth.facecontrast.common.utils;

import org.apache.commons.lang.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

public class IDNumberUtil {
    // 权重因子（对应18位身份证的前17位）
    private static final int[] WEIGHT_FACTOR = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};

    // 校验码对应表
    private static final char[] CHECK_CODE_TABLE = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    public static void parseIdNumber(String certificateNumber, Map<String, Object> map) {
        if (certificateNumber == null || certificateNumber.trim().isEmpty()) {
            return;
        }

        // 清理空格
        certificateNumber = certificateNumber.trim();

        try {
            // 处理15位和18位身份证
            if (certificateNumber.length() == 15) {
                // 15位转18位
                certificateNumber = convert15To18(certificateNumber);
            }

            if (certificateNumber.length() != 18 || !isValidIdCard(certificateNumber)) {
                throw new IllegalArgumentException("无效的身份证号码");
            }

            // 出生日期
            String birthDateStr = certificateNumber.substring(6, 14);
            LocalDate birthDate = LocalDate.parse(birthDateStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
            map.put("bornTime", birthDate.atStartOfDay() + ":00Z");

            // 性别（第17位数字，奇数为男，偶数为女）
            int genderCode = Character.getNumericValue(certificateNumber.charAt(16));
            map.put("sex", genderCode % 2 == 1 ? "male" : "female"); // 1:男, 2:女

            // 行政区划代码
            String provinceCode = certificateNumber.substring(0, 2);
            String cityCode = certificateNumber.substring(2, 4);

            // 建议：使用行政区划代码映射表
            map.put("province", provinceCode);
            map.put("city", cityCode);
            // 将身份证返回
            map.put("idNumber", certificateNumber);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("身份证出生日期格式错误", e);
        } catch (Exception e) {
            throw new IllegalArgumentException("身份证号码解析失败", e);
        }
    }

    public static boolean isValidIdCard(String idCard18) {
        if (StringUtils.isEmpty(idCard18)) {
            return false;
        }
        // 简单的格式校验（实际项目应使用更完整的校验）
        if (!idCard18.matches("^[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$")) {
            return false;
        }
        // 校验码验证
        // 1. 提取前17位和第18位
        String idCard17 = idCard18.substring(0, 17);
        char actualCheckCode = idCard18.charAt(17);

        // 2. 计算正确的校验码
        char expectedCheckCode = calculateCheckCode(idCard17);

        // 3. 比较校验码
        return actualCheckCode == expectedCheckCode;
    }

    private static String convert15To18(String idCard15) {
        if (idCard15 == null || idCard15.length() != 15) {
            throw new IllegalArgumentException("身份证号码必须为15位");
        }

        // 1. 验证前15位是否全是数字
        if (!idCard15.matches("\\d{15}")) {
            throw new IllegalArgumentException("15位身份证必须全为数字");
        }
        // 提取2位年份
        String year2 = idCard15.substring(6, 8);
        int shortYear = Integer.parseInt(year2);
        // 确定世纪前缀
        String centuryPrefix;

        // 规则：
        // 1. 如果年份>=00且<=当前年份后两位，优先用20
        // 2. 否则用19
        int currentYearShort = LocalDate.now().getYear() % 100;
        if (shortYear >= 0 && shortYear <= currentYearShort) {
            // 可能是2000年后的
            centuryPrefix = "20";
        } else {
            // 其他情况用19
            centuryPrefix = "19";
        }
        // 2. 在第6位后插入"19"（出生年份补全）
        StringBuilder sb = new StringBuilder(idCard15);
        sb.insert(6, centuryPrefix);

        // 3. 计算校验码
        char checkCode = calculateCheckCode(sb.toString());

        // 4. 拼接校验码
        sb.append(checkCode);

        return sb.toString();
    }

    /**
     * 计算18位身份证的校验码（前17位已确定）
     *
     * @param idCard17 身份证的前17位
     * @return 校验码
     */
    private static char calculateCheckCode(String idCard17) {
        if (idCard17.length() != 17) {
            throw new IllegalArgumentException("需要17位数字计算校验码");
        }

        int sum = 0;

        // 计算加权和
        for (int i = 0; i < 17; i++) {
            // 获取每一位的数字
            int digit = Character.getNumericValue(idCard17.charAt(i));
            // 累加：数字 × 权重因子
            sum += digit * WEIGHT_FACTOR[i];
        }

        // 取模得到校验码索引
        int mod = sum % 11;

        // 返回对应的校验码
        return CHECK_CODE_TABLE[mod];
    }

}
