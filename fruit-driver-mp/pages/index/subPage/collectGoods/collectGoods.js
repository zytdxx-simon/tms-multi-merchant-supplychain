// pages/index/subPage/collectGoods/collectGoods.js
import {
  getGoodsScanCheck
} from '../../../../request/delivery'
const myApp = getApp();
Page({

  /**
   * 页面的初始数据
   */
  data: {
    tallySheetSingleDetail: {},
    type: '' // 1按件，2按斤
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    const _this = this
    _this.setData({
      type: options.type
    })
    console.log(options,'按件or按斤');
    const eventChannel = this.getOpenerEventChannel()
    eventChannel.on('sendData', function(data) {
      console.log(data);
      data.data.checkChangeNumber = 1
      _this.setData({
        tallySheetSingleDetail: data.data,
      })
    })
  },
  // 确认添加
  async handleAddCheck() {
    let singleDetail = this.data.tallySheetSingleDetail
    let type = this.data.type
    let data = {
      action: 'scan_check',
      goodsCode: singleDetail.goodsInfoCode,
      goodsType: singleDetail.goodsType,
      tallySheetCode: singleDetail.tallSheetCode,
      actualTotalWeight: type == 1 ? singleDetail.checkChangeNumber : singleDetail.checkWeight,
      goodsNum: singleDetail.checkChangeNumber,
    }
    let res = await getGoodsScanCheck(data)
    if (res.code === 0) {
      myApp.showToast('添加成功')
      wx.navigateTo({
        url: '/pages/deliveryOrderDetails/deliveryOrderDetails?tallySheetCode=' + this.data.tallySheetSingleDetail.tallSheetCode,
      });
    }
  },
  // 修改校核数量
  changeInputNumbr(e) {
    let tallySheetSingleDetail = this.data.tallySheetSingleDetail
    tallySheetSingleDetail.checkChangeNumber = e.detail.value
    this.setData({
      tallySheetSingleDetail
    })
  },
  // 修改校核重量
  changeInputWeight(e) {
    let tallySheetSingleDetail = this.data.tallySheetSingleDetail
    tallySheetSingleDetail.checkWeight = e.detail.value
    this.setData({
      tallySheetSingleDetail
    })
  },
  // 修改校核件数
  changeInputFrameNumber(e) {
    let tallySheetSingleDetail = this.data.tallySheetSingleDetail
    tallySheetSingleDetail.checkChangeNumber = e.detail.value
    this.setData({
      tallySheetSingleDetail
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