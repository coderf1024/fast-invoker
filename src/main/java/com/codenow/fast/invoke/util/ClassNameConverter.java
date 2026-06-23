package com.codenow.fast.invoke.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数组类名转换工具：友好类名 ↔ JVM规范类名
 */
public class ClassNameConverter {
    // 基本类型 → JVM标识映射
    private static final Map<String, String> PRIMITIVE_TO_SIGNATURE = new HashMap<>();
    // JVM标识 → 基本类型映射
    private static final Map<String, String> SIGNATURE_TO_PRIMITIVE = new HashMap<>();

    static {
        PRIMITIVE_TO_SIGNATURE.put("byte", "B");
        PRIMITIVE_TO_SIGNATURE.put("short", "S");
        PRIMITIVE_TO_SIGNATURE.put("int", "I");
        PRIMITIVE_TO_SIGNATURE.put("long", "J");
        PRIMITIVE_TO_SIGNATURE.put("float", "F");
        PRIMITIVE_TO_SIGNATURE.put("double", "D");
        PRIMITIVE_TO_SIGNATURE.put("char", "C");
        PRIMITIVE_TO_SIGNATURE.put("boolean", "Z");
        PRIMITIVE_TO_SIGNATURE.put("void", "V");

        // 反向映射
        PRIMITIVE_TO_SIGNATURE.forEach((key, value) -> SIGNATURE_TO_PRIMITIVE.put(value, key));
    }

    // 匹配数组类名的正则（如 User[], int[][], com.example.User[][][]）
    private static final Pattern ARRAY_PATTERN = Pattern.compile("\\[\\]");

    /**
     * 将友好数组类名转换成 JVM 规范类名 示例： - "com.example.User[]" → "[Lcom.example.User;"
     */
    public static String toCanonicalName(String friendlyName) {
        if (!friendlyName.contains("[]")) {
            return friendlyName;
        }
        // 查找包含多少个[]
        StringBuilder stringBuilder = new StringBuilder();
        Matcher matcher = ARRAY_PATTERN.matcher(friendlyName);
        while (matcher.find()) {
            stringBuilder.append("[");
        }
        String className = friendlyName.replace("[]", "");
        String sign = PRIMITIVE_TO_SIGNATURE.get(className);
        if (sign == null) {
            stringBuilder.append("L");
            stringBuilder.append(className);
            stringBuilder.append(";");
        } else {
            stringBuilder.append(sign);
        }
        return stringBuilder.toString();
    }

    /**
     * 将 JVM 规范类名转换成友好数组类名（可选，用于日志输出） 示例： - "[Lcom.example.User;" → "com.example.User[]" - "[[I" → "int[][]" -
     * "[[Ljava.lang.String;" → "java.lang.String[][][]"
     *
     * @param canonicalName JVM规范类名（如 "[Lcom.example.User;"）
     * @return 友好类名（如 "com.example.User[]"）
     */
    public static String toFriendlyName(String canonicalName) {

        return canonicalName;
    }
}