// pages/makeCollectionsCheck/makeCollectionsCheck.js
import {
  getDeliveryDetail,
  changeCheckRemark,
  cfmd,
} from '../../request/delivery'
import OssUploadModel from '../../utils/oss.js'
const ossUploadModel = new OssUploadModel()
Page({

  /**
   * 页面的初始数据
   */
  data: {
    tallySheet: {}, // 
    tallySheetDetail: {}, // 送货单详情
    fileList: []
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    const _this = this
    const eventChannel = this.getOpenerEventChannel()
    eventChannel.on('sendData', function(data) {
      console.log(data);
      _this.getDeliveryDetail(data.data.tallySheetCode)
      _this.setData({
        tallySheet: data.data,
      })
    })
  },
  // 送货单详情
  async getDeliveryDetail(tallySheetCode) {
    let data = {
      tallySheetCode
    }
    let res = await getDeliveryDetail(data)
    this.setData({
      tallySheetDetail: res.payload.tallySheet,
    })
  },
  // 图片上传oss
  afterRead(e) {
    let data = e.detail.file
    ossUploadModel.uploadImage(data).then((res)=>{
      let fileList = this.data.fileList
      let obj = {
        url: res,
      }
      fileList.push(obj)
      this.setData({
        fileList
      })
      console.log(res,'图片地址');
    })
  },
  // 删除图片
  deleteImg(e) {
    let index = e.detail.index
    let fileList = this.data.fileList
    fileList.splice(index, 1)
    this.setData({
      fileList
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
  // 备注修改
  async changeCheckRemark() {
    let tallySheet = this.data.tallySheet
    let fileList = this.data.fileList
    let data = {
      tallySheetCode: tallySheet.tallySheetCode,
      finishRemark: tallySheet.remark,
      remarkImg: fileList[0].url,
    }
    let res = await changeCheckRemark(data)
  },
  // 收款二维码
 showCode() {
    
      let _this = this
      let thetallySheetCode= _this.data.tallySheet.tallySheetCode;
      //console.log("run thetallySheetCode",thetallySheetCode);
      let data = {
        tallySheetCode: thetallySheetCode
      }
      let res = cfmd(data); 
      wx.navigateBack({
          delta: 1
      });
  },

  // 确认送达
  confirmDelivery(tally_sheet_code) {
   debugger;
    // 调用完成
    return request({
      url: BASE_URL + '/wechat/goodsNotify',
      method: 'POST',
      needToken: true,
      data:{"tally_sheet_code":tally_sheet_code}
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