// pages/codeLogin/codeLogin.js
import { debounce,validatePhone } from "../../utils/index";
import { getSmsCode } from "../../request/user";
const myApp = getApp();
Page({

  /**
   * 页面的初始数据
   */
  data: {
    phoneNumber: null, //手机号
    codeNumber: null, //验证码
    btnText: '获取验证码',
    btndisabled: false
  },
  btnTime: 60,
  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {

  },
  // 手机输入框事件
  inputPhoneChange(e) {
    this.setData({
      phoneNumber: e.detail.value
    })
  },
  // 验证码输入框事件
  inputCodeChange(e) {
    this.setData({
      codeNumber: e.detail.value
    })
  },
  // 获取短信验证码
  getPhoneCode: debounce(function () {
    if (validatePhone(this.data.phoneNumber)) {
      let data = {
        type: "phone_login_verify_code",
        phone: this.data.phoneNumber,
      }
      getSmsCode(data).then(res => {
        myApp.showToast('发送成功，请注意查收');
        this.btnTime --
        let time = setInterval(() => {
          this.setData({
            disabled: true,
            btnText: `(${this.btnTime})后获取`
          })
          this.btnTime --
          if (this.btnTime < 0) {
            clearInterval(time);
            this.btnTime = 60,
            this.setData({
              disabled: false,
              btnText: "获取验证码"
            })
          }
        }, 1000);
      })
    } else {
      myApp.showToast('请输入正确的手机号');
    }
  }),
  // 登录
  loginByPhone() {
    let data = {
      phoneNumber: this.data.phoneNumber, //手机号
      codeNumber: this.data.codeNumber, //验证码
      type: 2, //
    }
    myApp.getWechatOpenId()
    setTimeout(() => {
      myApp.getUerLogin(data)
    }, 1000)
  },
  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady: function () {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide: function () {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload: function () {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh: function () {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom: function () {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage: function () {

  }
})