package com.ramostear.util;

import com.ramostear.model.fiction.domain.Fiction;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @lastUpdate 20231122_180420
 */
public class FictionUtil {
    public static String convertListToJsonUsingStreamStr(List<Fiction> books) {
        return GsonUtils.toJson(convertListToJsonUsingStream(books));
    }

    public static List<Map<String, Object>> convertListToJsonUsingStream(List<Fiction> books) {
        // 使用Stream API按type分组books
        Map<String, List<Fiction>> groupedByType = books.stream()
                .collect(Collectors.groupingBy(Fiction::getCategories));

        // 构建最终的JSON结构
        List<Map<String, Object>> result = groupedByType.entrySet().stream().map(entry -> {
            Map<String, Object> typeGroup = new HashMap<>();
            typeGroup.put("categories", entry.getKey());
            List<Fiction> values = entry.getValue();
            typeGroup.put("books", values);
            typeGroup.put("sort", !values.isEmpty() ? values.get(0).getCategoriesId() : 0);
            return typeGroup;
        }).sorted(Comparator.comparingInt(o -> (Integer) o.get("sort"))).collect(Collectors.toList());
        return result;
    }
}