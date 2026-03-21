// components/OrderItem/OrderItem.js
import {
  getDeliveryDetail,
  getSingleGoodsDetail,
  getBatchDelivery
} from '../../request/delivery'
const myApp = getApp();
Component({
  options:{
    multipleSlots:true //在组件定义时的选项中启用多slot支持
  },
  /**
   * 组件的属性列表
   */
  properties: {
    orderList: {
      type: Array,
      default: []
    }
  },

  /**
   * 组件的初始数据
   */
  data: {
    showCheckSubmit: false,
    tallySheet: {}, // 校核提交数据
  },

  /**
   * 组件的方法列表
   */
  methods: {
    // 详情跳转
    handleToOrderDetail(e) {
      let { tallysheetcode } = e.currentTarget.dataset
      wx.navigateTo({
        url: '/pages/deliveryOrderDetails/deliveryOrderDetails?tallySheetCode=' + tallysheetcode,
      });
    },
    // 扫码校核
    handleScanCheck(e) {
      const index = e.currentTarget.dataset.index;
      wx.scanCode({
        onlyFromCamera: false,
        scanType: ['qrCode', 'barCode', 'datamatrix', 'pdf417'],
        success: (res) => {
          console.log(res);
          this.getSingleGoodsDetail(res.result, index)
        },
      })
    },
    // 校核详情跳转
    async getSingleGoodsDetail(result, index) {
      let data = {}
      //按件
      if (/^[a-zA-Z]/.test(result)) {
        data.tallySheetCode = this.data.orderList[index].tallySheetCode
        data.goodsCode = result.split('@')[1]
        data.goodsType = result.split('@')[0]
        let resData = await getSingleGoodsDetail(data)
        console.log(resData);
        wx.navigateTo({
          url: '/pages/index/subPage/collectGoods/collectGoods?type=' + 1,
          success: (res) => {
            res.eventChannel.emit('sendData', {
              data: resData.payload
            })
          }
        });
      } else {
        data.tallySheetCode = this.data.orderList[index].tallySheetCode
        data.goodsCode = result.split('@')[0]
        let resData = await getSingleGoodsDetail(data)
        console.log(resData);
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
    // 开始配送
    handleStartDelivery(e) {
      const index = e.currentTarget.dataset.index;
      wx.showModal({
        title: '开始配送',
        content: '确认商品已录入完成，开始送货？',
        cancelText: '点错了',
        confirmColor: '#FF822E',
        confirmText: '确认',
        success: (res)=> {
          if (res.confirm) {
            let data = {
              tallySheetCodeList: []
            }
            console.log(this.data.orderList[index].tallySheetCode);
            data.tallySheetCodeList.push(this.data.orderList[index].tallySheetCode)
            getBatchDelivery(data).then(res => {
              res.code === 0 && myApp.showToast('配送成功')
              this.reloadThisPage()
            })
          } else if (res.cancel) {
            console.log('用户点击取消')
          }
        }
      })
    },
    // 复制
    handleCopy(e) {
      wx.setClipboardData({
        data: e.currentTarget.dataset.tallysheetcode,
      })
    },
    // 校核提交
    async handleCheckSubmit(e) {
      const index = e.currentTarget.dataset.index;
      let data = {
        tallySheetCode: this.data.orderList[index].tallySheetCode
      }
      let res = await getDeliveryDetail(data)
      this.setData({
        showCheckSubmit: true,
        tallySheet: res.payload.tallySheet
      })
    },
    // 收取货款
    handleToCollectPayment(e) {
      const index = e.currentTarget.dataset.index
      wx.navigateTo({
        url: '/pages/makeCollectionsCheck/makeCollectionsCheck',
        success: (res) => {
          // 通过eventChannel向被打开页面传送数据
          res.eventChannel.emit('sendData', { data: this.data.orderList[index] })
        }
      });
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
  },
})
