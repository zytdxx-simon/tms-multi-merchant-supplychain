package com.baqiandou.fruit.common.util;

import cn.hutool.core.date.DatePattern;

import java.util.*;

/**
 * @author surjur
 */
public class StringUtil {

    private final static Integer DATA_UNIQUE_CODE_RANDOM_LENGTH = 15;

    private final static String MIN_KEY = "min";

    /**
     * 判断某个字符串是否在某个数组中
     * @param strs 数组
     * @param s 字符串
     * @return boole
     */
    public static boolean isHave(String[] strs, String s) {
        int i = strs.length;
        while (i --> 0) {
            if(strs[i].equals(s)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从map中取出最大或最小value对应的key
     * @param map
     * @param choose
     * @return
     */
    public static String getMapMinorMaxValueKey(Map<String, Integer> map, String choose) {
        List<Map.Entry<String, Integer>> list = new ArrayList(map.entrySet());
        Collections.sort(list, (Comparator.comparingInt(o -> o.getValue().intValue())));
        String key;
        if (MIN_KEY.equals(choose)) {
            key = list.get(0).getKey();
        } else {
            key = list.get(list.size() - 1).getKey();
        }

        return key;
    }

    public static String getChannelByAgent(String agent) {
        if (agent == null) {
            return "";
        }
        List<String> strings = Arrays.asList(agent.split("/"));
        if (strings.size() > 0) {
            return strings.get(0);
        }
        return "";
    }

    public static String getVersionByAgent(String agent) {
        if (agent == null) {
            return "";
        }
        List<String> strings = Arrays.asList(agent.split("/"));
        if (strings.size() > 1) {
            return strings.get(1);
        }
        return "";
    }

    /**
     * 生成数据唯一编码
     */
    public static String generateDataUniqueCode() {
        return generateUniqueCode(DATA_UNIQUE_CODE_RANDOM_LENGTH);
    }

    /**
     * 生成唯一code
     * @return
     */
    public static String generateUniqueCode(Integer length) {
        return CodeUtil.getNewCode(CodeUtil.getFormatTypeDate(), DatePattern.PURE_DATE_PATTERN, length,
                "", "");
    }
}
