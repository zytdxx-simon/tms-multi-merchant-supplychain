package com.baqiandou.fruit.common.util;

import com.baqiandou.fruit.common.enumm.Code;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * @author surjur
 */
@Slf4j
public class ShiroUtil {

    public static UserDTO getUser(){
        Subject subject = SecurityUtils.getSubject();
        if(subject.getPrincipals() != null) {
            return (UserDTO) subject.getPrincipals().getPrimaryPrincipal();
        }else {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = Objects.requireNonNull(servletRequestAttributes).getRequest();
            log.warn("登录后获取用户信息失败:" + request.getPathInfo());
            throw new BizException(Code.NON_AUTHORITATIVE_INFORMATION, Code.NON_AUTHORITATIVE_INFORMATION.getMsg());
        }
    }

    public static UserDTO getUserOrNull(){
        Subject subject = SecurityUtils.getSubject();
        if(subject.getPrincipals() != null) {
            return (UserDTO)subject.getPrincipals().getPrimaryPrincipal();
        }else {
            return null;
        }
    }
}
