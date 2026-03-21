// pages/makeCollectionsCheck/subPage/CollectionResult/CollectionResult.js
import { getDeliveryDetail, } from '../../../../request/delivery'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    tallySheetCode: '',
    tallySheetDetail: {}
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.setData({
      tallySheetCode: options.tallySheetCode
    })
    this.getDetail()
  },
  // 送货单详情
  async getDetail() {
    let data = {
      tallySheetCode: this.data.tallySheetCode
    }
    let res = await getDeliveryDetail(data)
    this.setData({
      tallySheetDetail: res.payload.tallySheet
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

  },
  // 查看详情
  handleSeeDetail() {
    wx.navigateTo({
      url: '/pages/deliveryOrderDetails/deliveryOrderDetails?tallySheetCode='+this.data.tallySheetCode,
      success: (result) => {
        
      },
      fail: () => {},
      complete: () => {}
    });
      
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