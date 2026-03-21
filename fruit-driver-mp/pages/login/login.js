
const myApp = getApp();
Page({
  data: {

  },
  onLoad(options) {

  },
  onShow() {
    wx.hideHomeButton()
  },
  // 号码一键登录
  getUserPhonenumber(val) {
    myApp.getWechatOpenId()
    if (val.detail.errMsg === "getPhoneNumber:ok") {
      setTimeout(()=>{
        myApp.getUerLogin(val.detail)
      }, 1000)
    } else {
      myApp.showToast('取消了授权')
    }
  },
  // 手机验证码登录
  loginByPhoneCode() {
    wx.navigateTo({
      url: '/pages/codeLogin/codeLogin',
    });
  },
})
