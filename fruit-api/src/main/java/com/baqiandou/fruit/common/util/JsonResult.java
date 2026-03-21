package com.baqiandou.fruit.common.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.baqiandou.fruit.common.enumm.Code;

import java.io.Serializable;

/**
 *
 * 通用返回参数
 *
 * @Date 2020/3/3
 * @author wp
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonResult implements Serializable {

    private static final long serialVersionUID = -854550415330419857L;

    /**
     * 返回code
     */
    protected Integer code;

    /**
     * 返回信息
     */
    protected String msg;

    /**
     * 返回对象
     */
    protected Object payload;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    /**
     *
     * 构造函数
     * @param code
     * @param message 信息
     * @param payload
     */
    public JsonResult(Code code, String message, Object payload){
        this.code = code.getValue();
        this.msg = message;
        this.payload = payload;
    }

    /**
     *
     * 构造函数
     * @param code code
     * @param message 信息
     */
    public JsonResult(Code code, String message){
        this.code = code.getValue();
        this.msg = message;
    }


    /**
     * 成功返回
     * @param code
     * @param payload  返回数据
     * @return
     */
    public static JsonResult success(Code code, Object payload){
        return new JsonResult(code, "success", payload);
    }


    /**
     * 成功返回
     * @param payload
     * @return
     */
    public static JsonResult success(Object payload){
        return success(Code.SUCCESS, payload);
    }

    /**
     * 成功返回
     * @return
     */
    public static JsonResult success(){
        return success(Code.SUCCESS, null);
    }

    /**
     * 失败返回
     * @param code
     * @param message 返回信息
     * @return
     */
    public static JsonResult error(Code code, String message){
        return new JsonResult(code, message, null);
    }

    /**
     * 失败返回
     * @param message
     * @return
     */
    public static JsonResult error(String message){
        return new JsonResult(Code.FAIL, message, null);
    }

}
