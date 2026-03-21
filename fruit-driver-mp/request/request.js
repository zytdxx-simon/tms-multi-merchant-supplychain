import { MINI_VERSIONS } from '../config/index';
import BASE_URL from '../config/index'

export default function request(params) {
  let ajaxTimes = 0, header = {}
  params.needToken === true && (header = { "x-auth-token": wx.getStorageSync("user_token") }) // 携带token
  params.data['useragent'] = `wechat_mini_program/${MINI_VERSIONS}`; // 必传参数useragent
  ajaxTimes++;
  if (params.data.silencePolling === undefined) {
    getApp().showLoading('加载中'); //显示 加载中 的效果
  }// 轮询不显示加载中效果
  return new Promise((resolve, reject) => {
    console.log('start request',params.data);
    wx.request({
      ...params,
      header,
      timeout: 10000,
      success: res => {
        console.log('success request', res);
        if (res.statusCode === 200) {
          // 接口200
          if (res.data.code === 0) {
            //  code 为0
            resolve(res.data);
          } else {
            //code 非 0  处理异常
            if (res.data.code === 203) {
              // token过期，无痕刷新token
              getContinueLogin(params, header).then(res => {
                console.log('token刷新');
                request(params)
              })
            } else {
              // 错误提示
              setTimeout(()=> {
                getApp().showToast(res.data.msg)
              },0)
            }
          }
        } else {
          // 接口非200
          console.log(res.errMsg, '接口非200');
          setTimeout(()=> {
            getApp().showToast(res.errMsg)
          },0)
        }
      },
      fail: err => {
        // 接口出错
        console.log(err, '接口请求fail');
        setTimeout(()=> {
          getApp().showToast(err.errMsg);
        })
        // reject(err);
      },
      complete: () => {
        ajaxTimes--
        ajaxTimes === 0 && wx.hideLoading(); //隐藏 加载中 的效果
      }
    });
  })
}

// token过期or登陆失效
function getContinueLogin(params, header) {
  return new Promise(resolve => {
    wx.request({
      url: BASE_URL + '/user/refreshLogin',
      method: 'POST',
      header,
      data: {
        useragent: params.data.useragent
      },
      success(res) {
        if (res.data.code === 0) {
          if (res?.data?.payload?.userInfoId) {
            console.log('refresh-token');
            wx.setStorageSync("user_token", res.data.payload.token);
            wx.setStorageSync("userInfo", res.data.payload);
            resolve(res)
          }
        } else {
          wx.reLaunch({
            url: '/pages/login/login',
            success() {
              setTimeout(()=> {
                getApp().showToast('登录已过期，请重新登陆');
              })
            }
          })
        }
      }
    })
  })
}

