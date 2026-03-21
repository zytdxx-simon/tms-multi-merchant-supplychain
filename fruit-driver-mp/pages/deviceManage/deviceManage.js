// pages/deviceManage/deviceManage.js
import {getDeviceDelete, getDeviceList} from '../../request/device.js'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    showBind: false,
    bindDevice: {},
    bindInfo: {}
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    
  },
  // 解除绑定
  clearBind() {
    wx.removeStorageSync('bindDevice');
    this.getDeviceDelete()
  },
  getDeviceDelete() {
    let data = {
      deviceName: this.data.bindDevice.name,
      deviceSerialNumber: this.data.bindDevice.deviceId
    }
    getDeviceDelete(data).then(()=>{
      wx.showToast({
        title: '解除绑定成功',
        icon: 'none',
      });
      this.reloadThisPage()
    })
  },
  // 刷新页面
  reloadThisPage() {
    let currentPages = getCurrentPages()
    let lastRoute = currentPages[currentPages.length - 1].route
    let options = currentPages[currentPages.length - 1].options
    let optionsStr = ""
    for (let key in options) {
      optionsStr += '?' + key + '=' + options[key]
    }
    wx.redirectTo({
      url: '/' + lastRoute + optionsStr,
    })
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady: function () {

  },
  // 添加设备
  addDevice() {
    wx.navigateTo({
      url: '/pages/deviceManage/deviceLsit/deviceLsit',
    });
      
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {
    let storageInfo = wx.getStorageSync('bindDevice');
    if (storageInfo) {
      this.setData({
        showBind: true,
        bindDevice: storageInfo
      })
    }
    console.log(storageInfo, '设备信息');
    this.getDeviceList()
  },
  // 设备信息
  getDeviceList() {
    let data = {}
    getDeviceList(data).then((res) => { 
      if (res.payload.rows.length !== 0) {
        console.log(res.payload.rows[0]);
        this.setData({
          bindInfo: res.payload.rows[0]
        })
      }
    })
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