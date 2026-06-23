package com.codenow.fast.invoke.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.codenow.fast.invoke.model.Response;

public class InvokeHttpClient {

    private static final String INVOKE_URL = "http://localhost:{}/api/invoke";

    public static Response sendInvoke(int port, String body) {
        try {
            String result = HttpUtil.post(StrUtil.format(INVOKE_URL, port), body, 600000); // 10 分钟
            return JSON.parseObject(result, Response.class);
        } catch (Exception e) {
            return Response.buildError(e.getMessage());
        }
    }
}
