package com.codenow.fast.invoke.util;

import com.alibaba.fastjson2.JSONArray;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiParameter;
import com.codenow.fast.invoke.config.LLMConfig;
import com.codenow.fast.invoke.model.InvokeHistory;

import java.util.List;

public class SmartParamGenerator {

    public static String generateSmartParams(PsiMethod method, Project project) throws Exception {
        LLMConfig config = LLMConfig.getInstance();
        if (!config.enabled) {
            throw new Exception("LLM 功能未启用，请在设置中启用");
        }

        if (method == null) {
            throw new Exception("未定位到方法位置");
        }

        PsiClass containingClass = method.getContainingClass();
        String className = containingClass != null ? containingClass.getQualifiedName() : "UnknownClass";
        String methodName = method.getName();
        PsiParameter[] parameters = method.getParameterList().getParameters();
        MethodInfo methodInfo = new MethodInfo(className, methodName, parameters.length);

        List<InvokeHistory> historyList = HistoryParamExtractor.findSuccessfulHistory(
                project, methodInfo.className, methodInfo.methodName, methodInfo.paramCount);

        String prompt = buildPrompt(method, historyList);

        String llmResponse = LLMHttpClient.generateParams(prompt);

        return llmResponse;
    }

    private static String buildPrompt(PsiMethod method, List<InvokeHistory> historyList) {
        StringBuilder prompt = new StringBuilder();

        PsiClass containingClass = method.getContainingClass();
        String className = containingClass != null ? containingClass.getQualifiedName() : "UnknownClass";
        String methodName = method.getName();
        PsiParameter[] parameters = method.getParameterList().getParameters();

        prompt.append("请为以下 Java 方法生成测试参数：\n\n");
        prompt.append("类名: ").append(className).append("\n");
        prompt.append("方法名: ").append(methodName).append("\n");
        prompt.append("参数列表:\n");

        for (int i = 0; i < parameters.length; i++) {
            PsiParameter param = parameters[i];
            prompt.append("  ").append(i + 1).append(". ")
                    .append(param.getName()).append(": ")
                    .append(param.getType().getCanonicalText()).append("\n");
        }

        if (!historyList.isEmpty()) {
            prompt.append("\n历史成功调用记录（共 ").append(historyList.size()).append(" 条）:\n");
            List<JSONArray> historicalParams = HistoryParamExtractor.extractParamValues(historyList);

            int count = 0;
            for (JSONArray params : historicalParams) {
                if (count >= 3) break;
                prompt.append("  示例 ").append(count + 1).append(": ").append(params.toJSONString()).append("\n");
                count++;
            }

            prompt.append("\n请基于这些历史参数生成新的测试参数，保持参数值的真实性和有效性。");
        } else {
            prompt.append("\n没有找到历史调用记录，请根据参数类型和名称推断合理的测试数据。");
            prompt.append("\n注意：");
            prompt.append("\n- 对于 ID 类型的参数，生成常见的测试 ID（如 1, 100, 999）");
            prompt.append("\n- 对于字符串参数，根据参数名推断合理的值");
            prompt.append("\n- 对于日期时间，使用当前或近期的日期");
        }

        prompt.append("\n\n返回格式要求：");
        prompt.append("\n返回一个 JSON 数组，每个元素包含 type 和 value 字段。");
        prompt.append("\n示例：[{\"type\":\"java.lang.Long\",\"value\":123},{\"type\":\"java.lang.String\",\"value\":\"test\"}]");
        prompt.append("\n不要包含任何其他说明文字，只返回 JSON 数组。");

        return prompt.toString();
    }

    private static class MethodInfo {
        final String className;
        final String methodName;
        final int paramCount;

        MethodInfo(String className, String methodName, int paramCount) {
            this.className = className;
            this.methodName = methodName;
            this.paramCount = paramCount;
        }
    }
}
