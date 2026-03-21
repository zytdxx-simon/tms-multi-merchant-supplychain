package com.baqiandou.fruit.common.exceptions;

import com.baqiandou.fruit.common.enumm.Code;

/**
 * 业务异常基类
 *
 * @author wp
 * @date 2020/3/3
 */
public class BizException extends RuntimeException {

    /**
     * 异常信息
     */
    protected String msg;

    /**
     * 异常状态码
     */
    protected Code code;



    public Code getCode() {
        return code;
    }

    public void setCode(Code code) {
        this.code = code;
    }

    public BizException(String msg){
        super(msg);
        this.code = Code.FAIL;
        this.msg = msg;
    }

    public BizException(Code code, String msg){
        super(msg);
        this.code = code;
        this.msg = msg;
    }
}
