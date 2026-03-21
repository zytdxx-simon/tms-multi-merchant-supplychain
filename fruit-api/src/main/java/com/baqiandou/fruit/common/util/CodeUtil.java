package com.baqiandou.fruit.common.util;

import cn.hutool.core.date.DateUtil;
import com.baqiandou.fruit.common.util.id.impl.Snowflake;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 生成code.
 *
 * @author surjur
 */
@Data
@Component
public class CodeUtil {

    public static final int INT_SIX = 6;
    public static final String FORMAT = "yyyyMM";

    private final static String FORMAT_TYPE_STRING = "string";
    private final static String FORMAT_TYPE_DATE = "date";

    public static String getFormatTypeString() {
        return FORMAT_TYPE_STRING;
    }

    public static String getFormatTypeDate() {
        return FORMAT_TYPE_DATE;
    }

    private static Snowflake snowflake;

    @Autowired
    public void setSnowflake(Snowflake snowflake) {
        CodeUtil.snowflake = snowflake;
    }

    /**
     * 根据ID生成code.
     *
     * @param num
     * @return
     */
    public static String makeCode(Integer num) {
        String date = DateUtil.format(new Date(), FORMAT);
        if (num == null) {
            return "";
        }
        int length = num.toString().length();
        return length >= INT_SIX ? date + num.toString().substring(length - 6, length) : date + String.format("%06d", num);
    }

    /**
     * id生成code
     *
     * @param prefixType
     * @param prefixFormat
     * @param codeLength
     * @param postfixType
     * @param postfixFormat
     * @param num
     * @return
     */
    public static String makeCode(String prefixType, String prefixFormat, Integer codeLength, String postfixType, String postfixFormat, Integer num) {

        String prefix = formatFix(prefixType, prefixFormat);
        String postfix = formatFix(postfixType, postfixFormat);
        String code = String.format("%0" + codeLength + "d", num);
        return prefix + code + postfix;

    }

    /**
     * id生成code
     *
     * @param prefixType    {@link #getFormatTypeDate()} {@link #getFormatTypeString()}
     * @param prefixFormat
     * @param codeLength
     * @param postfixType
     * @param postfixFormat
     * @return
     */
    public static String getNewCode(String prefixType, String prefixFormat, Integer codeLength, String postfixType, String postfixFormat) {

        String prefix = formatFix(prefixType, prefixFormat);
        String postfix = formatFix(postfixType, postfixFormat);
        Long num = snowflake.id();

        String code = num.toString();

        if (codeLength > code.length()) {
            code = String.format("%0" + codeLength + "d", num);
        } else if (codeLength < code.length()) {
            code = code.substring(code.length() - codeLength);
        }

        return prefix + code + postfix;

    }

    /**
     * 前后缀格式化
     *
     * @param fixType
     * @param fixFormat
     * @return
     */
    private static String formatFix(String fixType, String fixFormat) {

        /* 字符串模式 */
        if (FORMAT_TYPE_STRING.equals(fixType)) {
            return fixFormat;
        }

        /* 字符串模式 */
        if (FORMAT_TYPE_DATE.equals(fixType)) {
            return DateUtil.format(new Date(), fixFormat);
        }

        return "";

    }

}
