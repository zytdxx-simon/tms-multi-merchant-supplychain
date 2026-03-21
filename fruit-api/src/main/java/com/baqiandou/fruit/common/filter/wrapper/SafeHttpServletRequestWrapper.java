package com.baqiandou.fruit.common.filter.wrapper;

import cn.hutool.http.Method;
import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

/**
 * 重复读取HttpServletRequest中的InputStream
 * https://blog.csdn.net/qq_35246620/article/details/107387531
 * @author surjur
 */
public class SafeHttpServletRequestWrapper extends HttpServletRequestWrapper {

    private static final String CHARSET_UTF8 = "UTF-8";

    private static final String CONTENT_TYPE_KEY = "multipart/";

    private final byte[] body;
    private String requestBody;

    public SafeHttpServletRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        if (request.getMethod().equals(Method.POST.name()) && request.getContentType().contains(CONTENT_TYPE_KEY)) {
            this.requestBody = "";
        } else {
            this.requestBody = StreamUtils.copyToString(request.getInputStream(), Charset.forName(CHARSET_UTF8));
        }
        body = requestBody.getBytes(CHARSET_UTF8);
    }

    public String getRequestBody() {
        return this.requestBody;
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {

        final ByteArrayInputStream innerBAIS = new ByteArrayInputStream(body);

        return new ServletInputStream() {

            @Override
            public boolean isFinished() {
                return false;
            }

            @Override
            public boolean isReady() {
                return false;
            }

            @Override
            public void setReadListener(ReadListener readListener) {

            }

            @Override
            public int read() throws IOException {
                return innerBAIS.read();
            }
        };
    }
}
