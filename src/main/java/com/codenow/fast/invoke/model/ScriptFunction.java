package com.codenow.fast.invoke.model;

public class ScriptFunction {

    /**
     * 函数模板
     */
    private String funcTpl;

    /**
     * 函数全名
     */
    private String funcFullName;

    /**
     * 函数注释
     */
    private String funcComment;

    public static ScriptFunction getObjFunc() {
        ScriptFunction func = new ScriptFunction();
        func.setFuncTpl("\ndef obj =  getObj(Object.class)");
        func.setFuncFullName("Object getObj(Class<?> clazz)");
        func.setFuncComment(" // 获取某个class在jvm中当前存活的实例");
        return func;
    }

    public static ScriptFunction putFunc(){
        ScriptFunction func = new ScriptFunction();
        func.setFuncTpl("\nput(\"\",\"\");");
        func.setFuncFullName("void put(String key,String value)");
        func.setFuncComment(" // ");
        return func;
    }

    public String getFuncTpl() {
        return funcTpl;
    }

    public void setFuncTpl(String funcTpl) {
        this.funcTpl = funcTpl;
    }

    public String getFuncFullName() {
        return funcFullName;
    }

    public void setFuncFullName(String funcFullName) {
        this.funcFullName = funcFullName;
    }

    public String getFuncComment() {
        return funcComment;
    }

    public void setFuncComment(String funcComment) {
        this.funcComment = funcComment;
    }
}
