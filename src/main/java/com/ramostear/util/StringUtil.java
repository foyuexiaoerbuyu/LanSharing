package com.ramostear.util;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtil {
    /**
     * 匹配字符串中的url
     */
    public static String matchLink(String str) {
        Pattern pattern = Pattern.compile("(?i)\\b((?:https?|ftp)://|www\\.)[-a-z0-9+&@#/%?=~_|!:,.;]*[-a-z0-9+&@#/%=~_|]");
        Matcher matcher = pattern.matcher(str);
        if (matcher.find()) {
            return matcher.group();
        }
        return str;
    }

    public static String defVal(String val) {
        if (val == null) return "";
        return val;
    }

    public static String defVal(String val, String defVal) {
        if (val == null) return defVal;
        return val;
    }

    public interface URLMatchCallback {
        void onURLMatched(String url);
    }

    /**
     * 批量 匹配字符串中的url
     * List<Share> allItems = shareService.getAllItems();
     * <p>
     * StringUtil.extractURLs(allItems, Share::getContent, url -> {
     * System.out.println("URL matched: " + url);
     * });
     */
    public static <T> void matchLink(List<T> dataList, Function<T, String> getContentFn, URLMatchCallback callback) {
        for (T data : dataList) {
            String content = getContentFn.apply(data);
            Pattern pattern = Pattern.compile("(?i)\\b((?:https?|ftp)://|www\\.)[-a-z0-9+&@#/%?=~_|!:,.;]*[-a-z0-9+&@#/%=~_|]");
            Matcher matcher = pattern.matcher(content);

            while (matcher.find()) {
                String url = matcher.group();
                callback.onURLMatched(url);
            }
        }
    }

    /**
     * 判断字符串是否有值，不为空
     */
    public static boolean isNotEmpty(String value) {
        return !isEmpty(value);
    }

    /**
     * 判断字符串是否有值，如果为null或者是空字符串或者只有空格，则返回true，否则则返回false
     */
    public static boolean isEmpty(String value) {
        return value == null || "".equalsIgnoreCase(value.trim());
    }

}
