package com.codenow.fast.invoke.model;

import cn.hutool.core.util.ObjUtil;

import java.util.List;

public class InvokeBody {
    private String className;
    private String methodName;
    private List<InvokeParam> paramList;
    private String preScript;

    public boolean hasEmpty() {
        return ObjUtil.hasEmpty(className, methodName) || paramList == null;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public List<InvokeParam> getParamList() {
        return paramList;
    }

    public void setParamList(List<InvokeParam> paramList) {
        this.paramList = paramList;
    }

    public String getPreScript() {
        return preScript;
    }

    public void setPreScript(String preScript) {
        this.preScript = preScript;
    }
}
