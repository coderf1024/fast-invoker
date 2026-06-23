package com.codenow.fast.invoke.model;

public class InvokeHistory {

    private String invokeBody;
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

    public String getInvokeBody() {
        return invokeBody;
    }

    public void setInvokeBody(String invokeBody) {
        this.invokeBody = invokeBody;
    }
}
