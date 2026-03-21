// pages/makeCollectionsCheck/subPage/Result/Result.js
import { getShowPaymentCode, getDeliveryDetail, } from '../../../../request/delivery'
import drawQrcode from '../../../../utils/weapp.qrcode.esm'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    actualRealPayAmount: '',
    tallySheetCode: '',
    
  },
  timer: null,

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.setData({
      actualRealPayAmount: options.actualRealPayAmount,
      tallySheetCode: options.tallySheetCode
    })
    this.showPaymentCode()
  },
  getCode(codeUrl) {
    console.log(codeUrl);
    drawQrcode({
      width: 200,
      height: 200,
      canvasId: 'myQrcode',
      // ctx: wx.createCanvasContext('myQrcode'),
      text: codeUrl,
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
    let _this = this
    _this.timer = setInterval(()=>{
      let data = {
        tallySheetCode: _this.data.tallySheetCode,
        silencePolling: true
      }
      getDeliveryDetail(data).then((res)=>{
        if (res.payload.tallySheet.status === 4) {
          _this.getResult(_this.data.tallySheetCode)
          clearInterval(_this.timer)
        }
      })
    },3000)
  },
  // 收款结果跳转
  getResult(tallySheetCode) {
    wx.navigateTo({
      url: '/pages/makeCollectionsCheck/subPage/CollectionResult/CollectionResult?tallySheetCode='+tallySheetCode,
    });
  },
  // 出示付款码
  async showPaymentCode() {
    let data = {
      tallySheetCode: this.data.tallySheetCode
    }
    let res = await getShowPaymentCode(data)
    this.getCode(res.payload.codeUrl)
  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide: function () {
    clearInterval(this.timer);
  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload: function () {
    clearInterval(this.timer);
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