package com.baqiandou.fruit.wechat.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.wechat.param.LoginParam;
import com.baqiandou.fruit.wechat.service.WechatService;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.api.WxMpMessageRouter;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author surjur
 */
@RestController
@RequestMapping(value = "/wechat")
@Validated
@Slf4j
public class WechatController {

    @Resource
    private WechatService wechatService;

    @Resource
    private WxMpService wxMpService;

    @Resource
    private WxMpMessageRouter wxMpMessageRouter;

    /**
     * 微信登录
     * @param loginParam
     * @return
     */
    @PostMapping("/login")
    public JsonResult login(@RequestBody @Valid LoginParam loginParam) {
        log.info("========== 【微信登录接口调试】 ==========");
        log.info("请求参数: code={}, userType={}", loginParam.getCode(), loginParam.getUserType());
        
        try {
            String openId = wechatService.login(loginParam);
            log.info("获取openId成功: {}", openId);
            
            Map<String, String> map = new HashMap<>(1);
            map.put("openId", openId);
            
            log.info("返回结果: {}", map);
            log.info("=========================================");
            
            return JsonResult.success(map);
        } catch (Exception e) {
            log.error("微信登录失败", e);
            log.error("错误信息: {}", e.getMessage());
            log.info("=========================================");
            throw e;
        }
    }


    /**
     * 运费支付回调
     * @param request
     * @param response
     * @throws IOException
     */
    @PostMapping("/notify")
    public void notify(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuffer sb;
        BufferedReader br = request.getReader();
        sb = new StringBuffer("");
        String tmp = "";
        while ((tmp = br.readLine()) != null) {
            sb.append(tmp);
        }
        wechatService.notify(sb.toString());

        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(WxPayNotifyResponse.success("成功"));
    }

    /**
     * 货款支付回调
     * @param request
     * @param response
     * @throws IOException
     */
    @PostMapping("/goodsNotify")
    public void goodsNotify(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuffer sb;
        BufferedReader br = request.getReader();
        sb = new StringBuffer("");
        String tmp = "";
        while ((tmp = br.readLine()) != null) {
            sb.append(tmp);
        }
        Map<String,String> map = (Map<String,String>)JSON.parse(sb.toString());
        System.out.println("map="+map);
        wechatService.goodsNotify(map.get("tallySheetCode"));

        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(WxPayNotifyResponse.success("成功"));
    }

    @PostMapping(value = "/refundNotify")
    public void refundNotify(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuffer sb;
        BufferedReader br = request.getReader();
        sb = new StringBuffer("");
        String tmp = "";
        while ((tmp = br.readLine()) != null) {
            sb.append(tmp);
        }
        wechatService.refundNotify(sb.toString());

        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(WxPayNotifyResponse.success("成功"));
    }

    @PostMapping(value = "/tallySheetRefundNotify")
    public void tallySheetRefundNotify(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuffer sb;
        BufferedReader br = request.getReader();
        sb = new StringBuffer("");
        String tmp = "";
        while ((tmp = br.readLine()) != null) {
            sb.append(tmp);
        }
        wechatService.tallySheetRefundNotify(sb.toString());

        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(WxPayNotifyResponse.success("成功"));
    }

    /**
     * 认证服务器
     * https://developers.weixin.qq.com/doc/offiaccount/Basic_Information/Access_Overview.html
     *
     * @param signature
     * @param timestamp
     * @param nonce
     * @param echostr
     * @return
     */
    @GetMapping(value = "/mpMessage")
    public void mpMessage(@RequestParam(name = "signature", required = false) String signature,
                          @RequestParam(name = "timestamp", required = false) String timestamp,
                          @RequestParam(name = "nonce", required = false) String nonce,
                          @RequestParam(name = "echostr", required = false) String echostr,
                          HttpServletResponse response
    ) throws IOException {

        log.info("\n接收到来自微信服务器的认证消息：[{}, {}, {}, {}]", signature,
                timestamp, nonce, echostr);
        if (StringUtils.isAnyBlank(signature, timestamp, nonce, echostr)) {
            throw new BizException("请求参数非法，请核实!");
        }

        response.setContentType("text/plain;charset=utf-8");
        if (!wxMpService.checkSignature(timestamp, nonce, signature)) {
            echostr = "非法请求";
        }

        response.getWriter().write(echostr);
    }

    /**
     * 公众号触发事件
     *
     * @param signature
     * @param timestamp
     * @param nonce
     * @param openid
     * @param encType
     * @param msgSignature
     * @return
     */
    @PostMapping(value = "/mpMessage")
    public void mpMessage(@RequestParam("signature") String signature,
                          @RequestParam("timestamp") String timestamp,
                          @RequestParam("nonce") String nonce,
                          @RequestParam("openid") String openid,
                          @RequestParam(name = "encrypt_type", required = false) String encType,
                          @RequestParam(name = "msg_signature", required = false) String msgSignature,
                          HttpServletRequest request,
                          HttpServletResponse response
    ) throws IOException {
        response.setContentType("application/xml;charset=UTF-8");
        StringBuffer sb;
        BufferedReader br = request.getReader();
        sb = new StringBuffer("");
        String tmp = "";
        while ((tmp = br.readLine()) != null) {
            sb.append(tmp);
        }
        log.info("\n接收微信请求：[openid=[{}], [signature=[{}], encType=[{}], msgSignature=[{}],"
                        + " timestamp=[{}], nonce=[{}], requestBody=[\n{}\n] ",
                openid, signature, encType, msgSignature, timestamp, nonce, sb);

        if (!wxMpService.checkSignature(timestamp, nonce, signature)) {
            throw new BizException("非法请求，可能属于伪造的请求！");
        }

        String out = null;
        if (encType == null) {
            // 明文传输的消息
            WxMpXmlMessage inMessage = WxMpXmlMessage.fromXml(sb.toString());
            WxMpXmlOutMessage outMessage = wxMpMessageRouter.route(inMessage);
            if (outMessage == null) {
                response.getWriter().write("");
                return;
            }
            out = outMessage.toXml();
        } else if ("aes".equalsIgnoreCase(encType)) {
            // aes加密的消息
            WxMpXmlMessage inMessage = WxMpXmlMessage.fromEncryptedXml(sb.toString(), wxMpService.getWxMpConfigStorage(),
                    timestamp, nonce, msgSignature);
            log.debug("\n消息解密后内容为：\n{} ", inMessage.toString());
            WxMpXmlOutMessage outMessage = wxMpMessageRouter.route(inMessage);
            if (outMessage == null) {
                response.getWriter().write("");
                return;
            }

            out = outMessage.toEncryptedXml(wxMpService.getWxMpConfigStorage());
        }

        log.debug("\n组装回复信息：{}", out);
        response.getWriter().write(out);
    }
}
