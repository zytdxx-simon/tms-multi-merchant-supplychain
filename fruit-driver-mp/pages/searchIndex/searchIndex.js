// pages/Search/Search.js
const myApp =  getApp();
import { getDeliveryList } from '../../request/delivery'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    windowHeight: 0, //窗口高度
    keyWords: [], // 搜索历史关键字
    orderList: [],
    inputValue: '',
    showHistory: false, // 显示历史记录
    showClearIcon: false, // 显示清空icon
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    myApp.getSlideHeight(['search'], this)
  },
  // 送货单列表
  async getDeliveryList(keyword) {
    let data = {
      currentLon: '113.3114676',
      currentLat: '23.163292',
      keyword
    }
    let res = await getDeliveryList(data)
    this.setData({
      orderList: res.payload.rows
    })
  },
  // 输入框输入
  handleInputText(e) {
    this.setData({
      inputValue: e.detail.value
    })
  },
  // 清空输入框
  clearInputValue() {
    this.setData({
      inputValue: '',
      showHistory: true,
    })
  },
  // 搜索
  handleSearch() {
    let value = this.data.inputValue
    if (value) {
      this.getDeliveryList(value)
      this.handleSetSearchHistory()
      this.setData({
        showHistory: false,
        keyWords: wx.getStorageSync('history').slice(0, 8) 
      })
    } else {
      myApp.showToast('请搜索输入内容')
    }
  },
  // 设置搜索历史
  handleSetSearchHistory() {
    let value = wx.getStorageSync('history')
    if(value){
      // 去重添加历史记录,最多八个
      if (value.indexOf(this.data.inputValue) === -1 && value.length <= 8) {
        value.push(this.data.inputValue)
        wx.setStorageSync('history',value)
      }
    } else {
      // 创建历史记录
      let keyWords = []
      keyWords.push(this.data.inputValue)
      wx.setStorageSync('history',keyWords)
    }
  },
  // 删除历史搜索记录
  deleteHistory() {
    wx.removeStorageSync('history')
    this.setData({
      keyWords: []
    })
  },
  // 选择关键字
  handleChooseKeyWords(e) {
    this.setData({
      inputValue: e.currentTarget.dataset.keyword
    })
    this.handleSearch()
  },
  // 输入框聚焦
  onInputFocus() {
    this.setData({
      showClearIcon: true,
      showHistory: true,
    })
  },
  // 输入框失焦
  onInputBlur() {
    this.setData({
      showHistory: false,
      showClearIcon: false,
    })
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
    this.setData({
      keyWords: wx.getStorageSync('history').slice(0, 8) 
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