package com.codenow.fast.invoke.util;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.intellij.openapi.project.Project;
import com.codenow.fast.invoke.config.InvokeHistoryConfig;
import com.codenow.fast.invoke.model.InvokeBody;
import com.codenow.fast.invoke.model.InvokeHistory;

import java.util.ArrayList;
import java.util.List;

public class HistoryParamExtractor {

    public static List<InvokeHistory> findSuccessfulHistory(Project project, String className, String methodName, int paramCount) {
        InvokeHistoryConfig config = project.getService(InvokeHistoryConfig.class);
        List<InvokeHistory> result = new ArrayList<>();

        if (config == null || config.historyList == null) {
            return result;
        }

        for (InvokeHistory history : config.historyList) {
            if (isSuccessfulCall(history) && matchesMethod(history, className, methodName, paramCount)) {
                result.add(history);
            }
        }

        return result;
    }

    private static boolean isSuccessfulCall(InvokeHistory history) {
        String result = history.getInvokeResult();
        if (StrUtil.isBlank(result)) {
            return false;
        }

        String lowerResult = result.toLowerCase();
        if (lowerResult.contains("exception") || lowerResult.contains("error") || lowerResult.contains("failed")) {
            return false;
        }

        return true;
    }

    private static boolean matchesMethod(InvokeHistory history, String className, String methodName, int paramCount) {
        try {
            String bodyJson = history.getInvokeBody();
            if (StrUtil.isBlank(bodyJson)) {
                return false;
            }

            InvokeBody body = JSON.parseObject(bodyJson, InvokeBody.class);
            if (body == null) {
                return false;
            }

            boolean classMatch = className.equals(body.getClassName());
            boolean methodMatch = methodName.equals(body.getMethodName());
            boolean paramMatch = body.getParamList() != null && body.getParamList().size() == paramCount;

            return classMatch && methodMatch && paramMatch;
        } catch (Exception e) {
            return false;
        }
    }

    public static List<JSONArray> extractParamValues(List<InvokeHistory> historyList) {
        List<JSONArray> result = new ArrayList<>();

        for (InvokeHistory history : historyList) {
            try {
                String bodyJson = history.getInvokeBody();
                InvokeBody body = JSON.parseObject(bodyJson, InvokeBody.class);

                if (body != null && body.getParamList() != null) {
                    JSONArray params = new JSONArray();
                    body.getParamList().forEach(param -> {
                        JSONObject paramObj = new JSONObject();
                        paramObj.put("type", param.getType());
                        paramObj.put("value", param.getValue());
                        params.add(paramObj);
                    });
                    result.add(params);
                }
            } catch (Exception e) {
                // 忽略解析失败的记录
            }
        }

        return result;
    }
}
