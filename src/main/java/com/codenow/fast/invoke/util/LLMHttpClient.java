package com.codenow.fast.invoke.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.codenow.fast.invoke.config.LLMConfig;

public class LLMHttpClient {

    public static String generateParams(String prompt) throws Exception {
        LLMConfig config = LLMConfig.getInstance();

        if (StrUtil.isBlank(config.apiKey)) {
            throw new Exception("LLM API Key 未配置，请在设置中配置");
        }

        if (StrUtil.isBlank(config.baseUrl)) {
            throw new Exception("LLM Base URL 未配置");
        }

        String url = config.baseUrl.endsWith("/")
            ? config.baseUrl + "chat/completions"
            : config.baseUrl + "/chat/completions";

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", config.model);
        requestBody.put("temperature", config.temperature);

        JSONArray messages = new JSONArray();

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个 Java 方法参数生成助手。根据用户提供的方法信息和历史调用记录，生成合理的测试参数。" +
                "返回格式必须是纯 JSON 数组，不要包含任何其他文字说明。例如：[{\"type\":\"java.lang.Long\",\"value\":123}]");
        messages.add(systemMessage);

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBody.put("messages", messages);

        HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + config.apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toJSONString())
                .timeout(30000)
                .execute();

        if (!response.isOk()) {
            throw new Exception("LLM API 调用失败: " + response.getStatus() + " - " + response.body());
        }

        JSONObject responseBody = JSON.parseObject(response.body());
        JSONArray choices = responseBody.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new Exception("LLM 返回数据格式错误");
        }

        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject message = firstChoice.getJSONObject("message");
        String content = message.getString("content");

        content = content.trim();
        if (content.startsWith("```json")) {
            content = content.substring(7);
        }
        if (content.startsWith("```")) {
            content = content.substring(3);
        }
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3);
        }
        content = content.trim();

        return content;
    }
}
