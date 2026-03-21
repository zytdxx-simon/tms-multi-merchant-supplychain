// app.js
import { getWechatOpenId,getUerLogin } from './request/user'
App({
  onLaunch() {
    // wx.reLaunch({
    //   url: '/pages/login/login',
    // });
    // this.getWechatOpenId()
  },
  globalData: {
    openId: null
  },
  /**
   * toast提示
   * @param {*} title   文案
   * @param {*} duration  延时
  */
  showToast(title, icon = 'none', duration = 3000) {
    if(title){
      wx.showToast({
        title,
        icon,
        duration,
      });  
    }
  },
  /**
   * 加载
   * @param {*} title   文案
  */
  showLoading(title = '加载中') {
    wx.showLoading({
      title,
    });
  },
  /**
   * 获取滑动高度
   * @param {Array} nodeIdArray   固定元素节点数组
   * @param {*} that   当前页面组件
  */
  getSlideHeight(nodeIdArray, that) {
    let fixedHeight = 0 // 固定高度
    let slideHeight = 0 // 滑动高度
    let query = wx.createSelectorQuery().in(that)
    wx.getSystemInfo({
      success: (res) => {
        let windowHeight = res.windowHeight // 窗口高度
        console.log(windowHeight, '窗口高度');
        nodeIdArray.map( item => query.select(`#${item}`).boundingClientRect()) //获取固定元素节点
        query.exec( res => {
          res.forEach(el => fixedHeight += el.height); // 获取固定元素高度
          console.log(fixedHeight, '固定高度');
          slideHeight = windowHeight - fixedHeight
          that.setData({
            slideHeight
          })
          console.log(slideHeight, '滑动高度');
        })
      },
    });
  },
  /**
   * 获取 微信openid
   * @param {function} callback 回调函数
   */
  getWechatOpenId(callback) {
    wx.login({
      success: res => {
        let data = {
          code: res.code,
          userType: 'driver',
        }
        getWechatOpenId(data).then( res => {
          this.globalData.openId = res.payload.openId
        })
      },
      fail: (err) => {},
    });
  },
  /**
   * 用户登陆
   * 
   */
  async getUerLogin(value) {
    let data = {
      loginType: value.type === 2 ? 'sms' : 'auth',
      userType: 'driver',
      openId: this.globalData.openId,
    }
    if (value.type === 2) {
      // 短信登陆
      let {phoneNumber:phone, codeNumber:verifyCode} = value
      Object.assign(data,{phone,verifyCode})
    } else {
      // 授权登陆
      let {encryptedData, iv} = value
      Object.assign(data,{encryptedData, iv})
    }
    let res = await getUerLogin(data)
    if (res.code === 0) {
      if (res.payload?.userInfoId) {
        wx.setStorageSync("user_token", res.payload.token);
        wx.setStorageSync("userInfo", res.payload);
      }
      wx.redirectTo({
        url: '/pages/index/index',
      }); 
    }
  },
})
