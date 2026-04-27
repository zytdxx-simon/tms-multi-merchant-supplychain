#!/usr/bin/python
# -*- coding: utf-8 -*-
"""B2B支付签名验证 - Python版本"""

import hmac
import hashlib
import json

def calc_signature(sign_data, session_key):
    """用户登录态signature签名算法"""
    need_sign_msg = sign_data
    signature = hmac.new(
        key=session_key.encode('utf-8'), 
        msg=need_sign_msg.encode('utf-8'),
        digestmod=hashlib.sha256
    ).hexdigest()
    return signature

def calc_pay_sig(uri, sign_data, app_key):
    """支付请求签名pay_sig算法"""
    need_sign_msg = uri + '&' + sign_data
    pay_sig = hmac.new(
        key=app_key.encode('utf-8'), 
        msg=need_sign_msg.encode('utf-8'),
        digestmod=hashlib.sha256
    ).hexdigest()
    return pay_sig

# 从日志中获取的真实数据
sign_data = '{"mchid":"1742617927","out_trade_no":"20260427725749787226114","description":"宝稀宝苏打水","amount":{"order_amount":1,"currency":"CNY"},"env":0}'
session_key = "IMo6z916G7zKse5N7oDcTA=="
app_key = "SjXLnts36mBqg3ZTZBwVH6RxGtY6IQHn"
uri = "requestCommonPayment"

print("=" * 60)
print("B2B支付签名验证 - Python版本")
print("=" * 60)
print()

# 1. 计算signature
signature = calc_signature(sign_data, session_key)
print("【1. 用户态签名 signature】")
print("signData:", sign_data)
print("sessionKey:", session_key)
print("signature:", signature)
print()

# 2. 计算paySig
pay_sig = calc_pay_sig(uri, sign_data, app_key)
print("【2. 支付签名 paySig】")
print("uri:", uri)
print("paySigMessage:", uri + '&' + sign_data)
print("appKey:", app_key)
print("paySig:", pay_sig)
print()

# 3. 与Java版本对比
expected_signature = "fdd04028bcae6a39a72d4b1fc78f6f93342b5a1bdbddfd8f48a439180ffea03c"
expected_pay_sig = "4b512ec75ff384fb8c4aa06b878da36802d6f81eed447b58f0128d3ee81aa2ac"

print("【3. 验证结果】")
print("Python计算的signature:   ", signature)
print("Java日志中的signature:   ", expected_signature)
print("signature是否一致:", expected_signature == signature)
print()
print("Python计算的paySig:      ", pay_sig)
print("Java日志中的paySig:      ", expected_pay_sig)
print("paySig是否一致:", expected_pay_sig == pay_sig)
print()

if expected_signature == signature and expected_pay_sig == pay_sig:
    print("✅ Python和Java签名计算完全一致！")
    print("说明签名算法本身没有问题")
else:
    print("❌ Python和Java签名计算不一致！")
    print("需要检查算法实现差异")
