package com.baqiandou.fruit.common.handler;


import com.baqiandou.fruit.common.enumm.Code;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.util.List;

/**
 * 全局异常处理类
 *
 * @author wp
 * @date 2020/3/3
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private LogUtil logUtil;

    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public JsonResult exceptionHandler(HttpServletRequest request, Exception e) {
        try {
            //对于自定义异常的处理
            if (e instanceof BizException) {
                BizException ex = (BizException) e;
                String message = ex.getMessage();

                log.error("系统异常", e);
                logUtil.sendExceptionLog(e, request);

                return JsonResult.error(ex.getCode(), message);
                //对于绑定异常的处理，使用jsr303中的自定义注解抛出的异常属于绑定异常
            } else if (e instanceof BindException) {
                BindException ex = (BindException) e;
                List<ObjectError> errors = ex.getAllErrors();
                ObjectError error = errors.get(0);
                String message = error.getDefaultMessage();

                log.error("系统异常", e);
                logUtil.sendExceptionLog(e, request);

                return JsonResult.error(message);
            } else if (e instanceof ConstraintViolationException) {
                ConstraintViolationException ex = (ConstraintViolationException) e;
                if (ex.getConstraintViolations().size() > 0) {
                    String message = ex.getConstraintViolations().iterator().next().getMessage();

                    log.error("系统异常", e);
                    logUtil.sendExceptionLog(e, request);

                    return JsonResult.error(message);
                }
                log.error("系统异常", e);
                logUtil.sendExceptionLog(e, request);
                return JsonResult.error(Code.SYSTEM_ERROR, e.getMessage());
            } else if (e instanceof MethodArgumentNotValidException) {
                log.error("系统异常", e);
                logUtil.sendExceptionLog(e, request);
                return JsonResult.error(Code.SYSTEM_ERROR, ((MethodArgumentNotValidException) e).getBindingResult().getAllErrors().get(0).getDefaultMessage());
            }
            else {
                log.error("系统异常", e);
                logUtil.sendExceptionLog(e, request);
                return JsonResult.error(Code.SYSTEM_ERROR, e.getMessage());
            }
        } catch (Exception r) {
            log.error("系统异常", r);
            logUtil.sendExceptionLog(r, request);
            return JsonResult.error(Code.SYSTEM_ERROR, r.getMessage());
        }
    }
}
