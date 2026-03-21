// pages/deliveryOrderDetails/subPage/map.js
import amapFile from "../../../utils/amap-wx.130";
const myAmapFun = new amapFile.AMapWX({ key: GD_MAP_KEY });
import { GD_MAP_KEY } from "../../../config/index";
import { getDeliveryDetail, } from '../../../request/delivery'
Page({

  /**
   * 页面的初始数据
   */
  data: {
    showMap: false,
    tallySheetCode: '',
    longitude: '',
    latitude: '',// 当前位置
    markers: [],// 标记位置
    deliveryAddress: ''// 标记位置名称
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.setData({
      tallySheetCode: options.tallySheetCode
    })
    this.getLocation()
    this.getDetail()
    // this.getRegeoGD()
  },
  // 获取定位
  getLocation() {
    wx.getLocation({
      type: 'wgs84',
      success: (res)=>{
        const latitude = res.latitude
        const longitude = res.longitude
        this.setData({
          latitude,
          longitude
        })
      },
      fail: ()=>{},
      complete: ()=>{}
    });
  },
  // 送货单详情
  async getDetail() {
    let markers = this.data.markers
    let data = {
      tallySheetCode: this.data.tallySheetCode
    }
    let res = await getDeliveryDetail(data)
    let obj = {
      longitude: res.payload.tallySheet.deliveryAddressLon,
			latitude: res.payload.tallySheet.deliveryAddressLat,
			id: 0,
			width: 34,
			height: 49,
    }
    markers.push(obj)
    this.setData({
      markers,
      deliveryAddress: res.payload.tallySheet.deliveryAddress,
      showMap: true,
    })
    setTimeout(()=>{
      this.selectMarker()
    })
  },
  // 导航
  selectMarker() {
    // let id = e.markerId
    wx.openLocation({
      latitude: this.data.markers[0].latitude,
      longitude: this.data.markers[0].longitude,
      name: this.data.deliveryAddress
    })
  },

  // getRegeoGD() {
  //   myAmapFun.getRegeo({
  //   success: (data) => {
  //       let textData = {};
  //       textData.name = data[0].name;
  //       textData.desc = data[0].desc
  //       console.log(data);
  //       this.setData({
  //         textData: textData,
  //         longitude: data[0].longitude,
  //         latitude: data[0].latitude,
  //       })
  //     },
  //     fail: function(info){
  //       console.log("get Location fail");
  //     }    
  //   });
  // },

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