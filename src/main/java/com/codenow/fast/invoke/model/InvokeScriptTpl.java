package com.codenow.fast.invoke.model;

public class InvokeScriptTpl {
    private String scriptName;
    private String scriptContent;


    public static InvokeScriptTpl noScript(){
        InvokeScriptTpl scriptTpl = new InvokeScriptTpl();
        scriptTpl.setScriptName("<No Script>");
        scriptTpl.setScriptContent("");
        return scriptTpl;
    }

    public String getScriptName() {
        return scriptName;
    }

    public void setScriptName(String scriptName) {
        this.scriptName = scriptName;
    }

    public String getScriptContent() {
        return scriptContent;
    }

    public void setScriptContent(String scriptContent) {
        this.scriptContent = scriptContent;
    }

    @Override
    public String toString() {
        return scriptName;
    }
}
