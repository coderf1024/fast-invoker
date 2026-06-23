package com.codenow.fast.invoke.model;


public class Response {

    /**
     * 1 成功
     */
    private int status;

    private String message;

    // private int rt;

    private Object data;

    public static Response buildSuccess(Object data){
        Response response = new Response();
        response.setStatus(1);
        response.setMessage("ok");
        response.setData(data);
        return response;
    }

    public static Response buildError(String error){
        Response response = new Response();
        response.setStatus(0);
        response.setMessage(error);
        return response;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // public int getRt() {
    //     return rt;
    // }
    //
    // public void setRt(int rt) {
    //     this.rt = rt;
    // }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
