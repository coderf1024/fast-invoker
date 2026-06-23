package com.codenow.fast.invoke.util;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.intellij.psi.*;
import com.codenow.fast.invoke.model.InvokeParam;

import java.util.*;

public class InvokeParamGenerator {

    private final ThreadLocal<Set<String>> visitedClasses = ThreadLocal.withInitial(HashSet::new);

    public List<InvokeParam> generateInvokeParam(PsiMethod method) {
        List<InvokeParam> paramList = new ArrayList<>();
        PsiParameter[] parameters = method.getParameterList().getParameters();

        for (PsiParameter param : parameters) {
            PsiType type = param.getType();
            Object sampleValue = generateSampleValue(type, method);

            InvokeParam invokeParam = new InvokeParam();
            // invokeParam.setType(type.getCanonicalText().split("<")[0]);
            invokeParam.setType(type.getCanonicalText());
            invokeParam.setValue(sampleValue);
            paramList.add(invokeParam);
        }

        return paramList;
    }

    private Object generateSampleValue(PsiType type, PsiElement context) {
        if (type instanceof PsiEllipsisType) {
            type = ((PsiEllipsisType) type).toArrayType();
        }

        if (type instanceof PsiArrayType) {
            return generateArraySample((PsiArrayType) type, context);
        }

        if (type instanceof PsiClassType) {
            return generateClassSample((PsiClassType) type, context);
        }

        return generatePrimitiveSample(type);
    }

    private Object generateClassSample(PsiClassType classType, PsiElement context) {
        PsiClass resolved = classType.resolve();
        if (resolved == null) {
            return new JSONObject(Map.of("$unknown", classType.getCanonicalText()));
        }

        String qn = resolved.getQualifiedName();
        if (qn == null)
            return new JSONObject(Map.of("$type", "anonymous"));

        // JDK 类型特殊处理
        if (qn.startsWith("java.")) {
            return handleJdkClass(classType, context);
        }

        // 自定义类 → 递归生成对象
        Set<String> visited = visitedClasses.get();
        if (visited.contains(qn)) {
            return new JSONObject(Map.of("$ref", qn));
        }

        visited.add(qn);
        try {
            JSONObject obj = new JSONObject();
            for (PsiField field : resolved.getAllFields()) {
                if (field.hasModifierProperty(PsiModifier.STATIC) || field.hasModifierProperty(PsiModifier.TRANSIENT)) {
                    continue;
                }
                String name = field.getName();
                PsiType fieldType = field.getType();
                Object val = generateSampleValue(fieldType, context);
                obj.put(name, val);
            }
            return obj;
        } finally {
            visited.remove(qn);
        }
    }

    private Object handleJdkClass(PsiClassType type, PsiElement context) {
        String name = Objects.requireNonNull(type.resolve()).getQualifiedName();
        if (name == null)
            return new JSONObject(Map.of("$type", "unknown"));

        if ("java.util.List".equals(name) || "java.util.Set".equals(name)) {
            PsiType[] params = type.getParameters();
            PsiType elemType = params.length > 0
                    ? params[0]
                    : PsiType.getJavaLangObject(context.getManager(), context.getResolveScope());
            JSONArray arr = new JSONArray();
            arr.add(generateSampleValue(elemType, context));
            return arr;
        }

        if ("java.util.Map".equals(name)) {
            JSONObject map = new JSONObject();
            PsiType[] params = type.getParameters();
            PsiType valueType = params.length > 1
                    ? params[1]
                    : PsiType.getJavaLangObject(context.getManager(), context.getResolveScope());
            map.put("key", generateSampleValue(valueType, context));
            return map;
        }

        return generatePrimitiveSample(type);
    }

    private Object generateArraySample(PsiArrayType arrayType, PsiElement context) {
        JSONArray arr = new JSONArray();
        arr.add(generateSampleValue(arrayType.getComponentType(), context));
        return arr;
    }

    private Object generatePrimitiveSample(PsiType type) {
        if (type == null)
            return null;
        String canonical = type.getCanonicalText();

        return switch (canonical) {
            case "int", "java.lang.Integer" -> 0;
            case "long", "java.lang.Long" -> 0L;
            case "double", "java.lang.Double" -> 0.0;
            case "float", "java.lang.Float" -> 0.0f;
            case "boolean", "java.lang.Boolean" -> false;
            case "char", "java.lang.Character" -> 'c';
            case "byte", "java.lang.Byte" -> (byte) 0;
            case "short", "java.lang.Short" -> (short) 0;
            case "java.lang.String", "java.lang.CharSequence" -> "";
            case "java.util.Date", "java.time.LocalDateTime" -> "2025-01-01T00:00:00";
            case "java.time.LocalDate" -> "2025-01-01";
            case "java.time.LocalTime" -> "00:00:00";
            case "java.math.BigDecimal" -> "0.00";
            case "java.math.BigInteger" -> "0";
            default -> new JSONObject(Map.of("$type", canonical));
        };
    }
}