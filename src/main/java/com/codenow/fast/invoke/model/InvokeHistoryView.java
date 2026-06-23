package com.codenow.fast.invoke.model;

import com.alibaba.fastjson2.JSONObject;

public class InvokeHistoryView {

    private InvokeBody invokeBody;
    private String invokeResult;
    private String invokeTime;

    public String getInvokeResult() {
        return invokeResult;
    }

    public void setInvokeResult(String invokeResult) {
        this.invokeResult = invokeResult;
    }

    public String getInvokeTime() {
        return invokeTime;
    }

    public void setInvokeTime(String invokeTime) {
        this.invokeTime = invokeTime;
    }

    public InvokeBody getInvokeBody() {
        return invokeBody;
    }

    public void setInvokeBody(InvokeBody invokeBody) {
        this.invokeBody = invokeBody;
    }

    public static InvokeHistoryView build(InvokeHistory invokeHistory){
        if(invokeHistory == null){
            return null;
        }
        InvokeHistoryView view = new InvokeHistoryView();
        view.setInvokeBody(JSONObject.parseObject(invokeHistory.getInvokeBody(), InvokeBody.class));
        view.setInvokeResult(invokeHistory.getInvokeResult());
        view.setInvokeTime(invokeHistory.getInvokeTime());
        return view;
    }
}
