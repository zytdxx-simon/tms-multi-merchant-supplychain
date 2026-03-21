// pages/index/subPage/collectOrder/collectOrder.js
import {
  getCollectDelivery,
  getSingleGoodsDetail
} from '../../../../request/delivery'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    tallySheet: {}
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    const _this = this
    const eventChannel = this.getOpenerEventChannel()
    eventChannel.on('sendData', function(data) {
      console.log(data,'接受参数');
      _this.setData({
        tallySheet: data.data.payload,
      })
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
  // 扫码录入商品
  scanCodeToEnterGoods() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode', 'datamatrix', 'pdf417'],
      success: (res) => {
        console.log(res, '扫码录入商品');
        this.getSingleGoodsDetail(res.result)
      },
    })
  },
  // 录入单个商品跳转
  async getSingleGoodsDetail(result) {
    let data = {}
    if (/^[a-zA-Z]/.test(result)) {
      //按件
      data.tallySheetCode = this.data.tallySheet.tallySheetCode
      data.goodsCode = result.split('@')[1]
      data.goodsType = result.split('@')[0]
      let resData = await getSingleGoodsDetail(data)
      console.log(resData);
      wx.navigateTo({
        url: '/pages/index/subPage/collectGoods/collectGoods?type='+ 1,
        success: (res) => {
          res.eventChannel.emit('sendData', {
            data: resData.payload
          })
        }
      });
    } else {
      // 按斤
      data.tallySheetCode = this.data.tallySheet.tallySheetCode
      data.goodsCode = result.split('@')[0]
      let resData = await getSingleGoodsDetail(data)
      console.log(resData, '按斤商品数据');
      resData.payload.checkWeight = result.split('@')[2] * 2 // 校核重量
      wx.navigateTo({
        url: '/pages/index/subPage/collectGoods/collectGoods?type=' + 2,
        success: (res) => {
          res.eventChannel.emit('sendData', {
            data: resData.payload
          })
        }
      });
    }
  },
  // 继续采集订单
  continueCollect() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode', 'datamatrix', 'pdf417'],
      success: (res) => {
        console.log(res, '继续采集订单');
        this.getCollectDelivery(res.result)
      },
    })
  },
  // 采集送货单
  async getCollectDelivery(tallySheetCode) {
    let data = {
      tallySheetCode
    }
    let result = await getCollectDelivery(data)
    wx.navigateTo({
      url: '/pages/index/subPage/collectOrder/collectOrder',
      success: (res) => {
        res.eventChannel.emit('sendData', {
          data: result
        })
      }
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