// pages/user/user.js
import { MINI_VERSIONS } from '../../config/index'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    versions: null,
    userInfo: {},
    topButtonBounding: '',
    heightButtonBounding: '',
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.setData({
      versions: MINI_VERSIONS,
    })
    this.getWxButtonBoundingClientRect()
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady: function () {

  },
  // 设备管理
  handleDeviceManage() {
    wx.navigateTo({
      url: '/pages/deviceManage/deviceManage',
    });
  },
  // 隐私协议
  getPrivacyAgreement() {
    wx.navigateTo({
      url: '/pages/user/subPage/PrivacyAgreement',
    });
  },
  // 退出登陆
  logOutChange() {
    wx.clearStorage();
    wx.reLaunch({
      url: "/pages/login/login",
    });
  },
  // 获取胶囊按钮位置
  getWxButtonBoundingClientRect() {
    let data = wx.getMenuButtonBoundingClientRect();
    console.log(data);
    let topButtonBounding = data.top * 2;
    let heightButtonBounding = data.height * 2;
    this.setData({
      topButtonBounding: topButtonBounding + 'rpx',
      heightButtonBounding: heightButtonBounding + 'rpx'
    })
    console.log(topButtonBounding, heightButtonBounding,'胶囊按钮位置');
  },
  // 返回上一页
  handleGoBack() {
    wx.navigateBack({
      delta: 1
    });
  },
  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {
    this.setData({
      userInfo: wx.getStorageSync("userInfo")
    })
    console.log(this.data.userInfo);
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