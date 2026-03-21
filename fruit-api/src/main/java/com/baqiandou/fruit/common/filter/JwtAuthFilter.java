package com.baqiandou.fruit.common.filter;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.json.JSONUtil;
import com.baqiandou.fruit.common.enumm.Code;
import com.baqiandou.fruit.common.jwt.JWTToken;
import com.baqiandou.fruit.common.jwt.JwtUtils;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.AuthenticatingFilter;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * jwt 过滤器
 * @author surjur
 */
@Slf4j
public class JwtAuthFilter extends AuthenticatingFilter {

    private final static String ACCESS_CONTROL_REQUEST_HEADERS = "Access-Control-Request-Headers";

    private final static String ACCESS_CONTROL_ALLOW_METHODS = "Access-Control-Allow-Methods";
    private final static String ACCESS_CONTROL_ALLOW_ORIGIN = "Access-control-Allow-Origin";
    private final static String ACCESS_CONTROL_ALLOW_HEADERS = "Access-Control-Allow-Headers";

    private Integer jwtRefreshInterval;

    private UserService userService;

    public JwtAuthFilter(UserService userService, Integer jwtRefreshInterval){
        this.jwtRefreshInterval = jwtRefreshInterval;
        this.userService = userService;
    }

    @Override
    protected boolean preHandle(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpServletRequest = WebUtils.toHttp(request);
        //对于OPTION请求做拦截，不做token校验
        if (httpServletRequest.getMethod().equals(RequestMethod.OPTIONS.name())) {
            return false;
        }

        return super.preHandle(request, response);
    }

    @Override
    protected void postHandle(ServletRequest request, ServletResponse response){
        this.fillCorsHeader(WebUtils.toHttp(request), WebUtils.toHttp(response));
        request.setAttribute("jwtShiroFilter.FILTERED", true);
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        if(this.isLoginRequest(request, response)) {
            return true;
        }
        Boolean afterFiltered = (Boolean)(request.getAttribute("jwtShiroFilter.FILTERED"));
        if( BooleanUtil.isTrue(afterFiltered)) {
            return true;
        }

        boolean allowed = false;
        try {
            allowed = executeLogin(request, response);
        } catch(IllegalStateException e){ //not found any token
            log.info("Not found any token");
        }catch (Exception e) {
            log.warn("Error occurs when login", e);
        }
        return allowed || super.isPermissive(mappedValue);
    }

    @Override
    protected AuthenticationToken createToken(ServletRequest servletRequest, ServletResponse servletResponse) {
        String jwtToken = getAuthzHeader(servletRequest);

        if(StrUtil.isNotBlank(jwtToken)&&!JwtUtils.isTokenExpired(jwtToken)) {
            return new JWTToken(jwtToken, StringUtil.getChannelByAgent(servletRequest.getParameter("useragent")));
        }

        return null;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest servletRequest, ServletResponse servletResponse) throws Exception {
        HttpServletResponse httpResponse = WebUtils.toHttp(servletResponse);
        httpResponse.setCharacterEncoding("UTF-8");
        httpResponse.setContentType("application/json;charset=UTF-8");
        httpResponse.setStatus(HttpStatus.SC_OK);
        PrintWriter out = httpResponse.getWriter();
        out.write(JSONUtil.toJsonStr(JsonResult.error(Code.NON_AUTHORITATIVE_INFORMATION, Code.NON_AUTHORITATIVE_INFORMATION.getMsg())));
        fillCorsHeader(WebUtils.toHttp(servletRequest), httpResponse);
        return false;
    }

    @Override
    protected boolean onLoginSuccess(AuthenticationToken token, Subject subject, ServletRequest request, ServletResponse response) {
        return true;
    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e, ServletRequest request, ServletResponse response) {
        log.info("Validate token fail, token:{}, error:{}", token.toString(), e.getMessage());
        return false;
    }

    protected String getAuthzHeader(ServletRequest request) {
        HttpServletRequest httpRequest = WebUtils.toHttp(request);
        String header = httpRequest.getHeader("x-auth-token");
        return StringUtils.removeStart(header, "Bearer ");
    }

    protected boolean shouldTokenRefresh(Date issueAt){
        LocalDateTime issueTime = LocalDateTime.ofInstant(issueAt.toInstant(), ZoneId.systemDefault());
        return LocalDateTime.now().minusSeconds(jwtRefreshInterval).isAfter(issueTime);
    }

    protected void fillCorsHeader(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse){
        if(httpServletRequest.getHeader(Header.ORIGIN.getValue()) != null) {
            httpServletResponse.setHeader(ACCESS_CONTROL_ALLOW_ORIGIN, httpServletRequest.getHeader(Header.ORIGIN.getValue()));
        }
        httpServletResponse.setHeader(ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,OPTIONS,HEAD");

        if(httpServletRequest.getHeader(ACCESS_CONTROL_REQUEST_HEADERS) != null) {
            httpServletResponse.setHeader(ACCESS_CONTROL_ALLOW_HEADERS, httpServletRequest.getHeader(ACCESS_CONTROL_REQUEST_HEADERS));
        }
    }
}
