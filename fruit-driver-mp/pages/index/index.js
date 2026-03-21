// pages/index/index.js
import { getDeliveryList,getBatchDelivery,getCollectDelivery } from '../../request/delivery'
const myApp = getApp();
Page({
  /**
   * 页面的初始数据
   */
  data: {
    slideHeight: 0, // 滑动窗口高度
    tabs: [ '待校核', '待确认送达', '已完结', '全部' ],
    activeTab: 0, // 活跃tab
    activeBtn: 0, // 活跃btn(待校核状态下列表顶部的三个按钮)
    orderList: [],
    trigger: false, // 下拉刷新状态
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    myApp.getSlideHeight(['nav_bar', 'tabs'], this) // 获取滑动高度
    this.getDeliveryList()
  },
  // 送货单列表
  async getDeliveryList(status = 1, deliveryStatus) {
    let data = {
      currentLon: '113.3114676',
      currentLat: '23.163292',
      status,
      deliveryStatus,
    }
    let res = await getDeliveryList(data)
    this.setData({
      orderList: res.payload.rows
    })
  },
  // 跳转我的
  handleToMyInfo() {
    wx.navigateTo({
      url: '/pages/user/user',
    });  
  },
  // 搜索
  handleToSearch() {
    wx.navigateTo({
      url: '/pages/searchIndex/searchIndex',
    });
      
  },
  // 扫码采集
  handCollectByScanCode() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode', 'datamatrix', 'pdf417'],
      success: (res) => {
        console.log(res,'采集数据');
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
        res.eventChannel.emit('sendData', { data: result })
      }
    });
  },
  // tab切换
  handleTabClick(e) {
    const { index } = e.detail
    if (index !== this.data.activeTab) {
      index === 0 && this.getDeliveryList(1, this.data.activeBtn)
      index === 1 && this.getDeliveryList(2)
      index === 2 && this.getDeliveryList(4)
      index === 3 && this.getDeliveryList(0)
    }
    this.setData({
      activeTab: index
    })
  },
  // 全部
  getWholeList() {
    if (this.data.activeBtn !== 0) {
      this.setData({
        activeBtn: 0
      })
      this.getDeliveryList(1, this.data.activeBtn)
    }
  },
  // 待配送
  getToBeDeliveryList() {
    if (this.data.activeBtn !== 1) {
      this.setData({
        activeBtn: 1
      })
      this.getDeliveryList(1, this.data.activeBtn)
    }
  },
  // 待送达
  getDeliveryingList() {
    if (this.data.activeBtn !== 2) {
      this.setData({
        activeBtn: 2
      })
      this.getDeliveryList(1, this.data.activeBtn)
    }
  },
  // 批量配送
  async getBatchDelivery() {
    wx.showModal({
      title: '开始配送',
      content: '确认开始配送所有待配送订单？',
      cancelText: '点错了',
      confirmColor: '#FF822E',
      confirmText: '确认',
      success: (res) => {
        if (res.confirm) {
          let data = {
            tallySheetCodeList: []
          }
          this.data.orderList.forEach(item => {
            data.tallySheetCodeList.push(item.tallySheetCode)
          });
          getBatchDelivery(data).then(res => {
            console.log('配送成功');
            res.code === 0 && myApp.showToast('配送成功')
            this.refresherrefresh()
          })
        } else if (res.cancel) {
          console.log('用户点击取消')
        }
      }
    })
  },
  // 下拉刷新
  refresherrefresh() {
    setTimeout(() => {
      this.data.activeTab === 0 && this.getDeliveryList(1, this.data.activeBtn)
      this.data.activeTab === 1 && this.getDeliveryList(2)
      this.data.activeTab === 2 && this.getDeliveryList(4)
      this.data.activeTab === 3 && this.getDeliveryList(0)
      this.setData({
        trigger: false
      })
    },1000)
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
    wx.hideHomeButton()
    this.refresherrefresh()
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