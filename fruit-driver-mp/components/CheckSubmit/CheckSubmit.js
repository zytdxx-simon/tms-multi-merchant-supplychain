// components/CheckSubmit/CheckSubmit.js
import { getGoodsCheckSubmit } from '../../request/delivery'
const myApp = getApp();

  
Component({
  /**
   * 组件的属性列表
   */
  properties: {
    showCheckSubmit: {
      type: Boolean,
      default: false
    },
    tallySheet: {
      type: Object,
      default: {}
    }
  },

  /**
   * 组件的初始数据
   */
  data: {
    beforeClose(action) {
      return new Promise((resolve) => {
        if (action === 'confirm') {
          // 拦截确认操作
           resolve(false);
        } else {
          resolve(true);
        }
      })
    }
  },

  /**
   * 组件的方法列表
   */
  methods: {
    // 确认提交校核
    handleSubmitCheck() {
      let data = {
        tallySheetCode: this.data.tallySheet.tallySheetCode
      }
      getGoodsCheckSubmit(data).then(res => {
        myApp.showToast('提交校核成功')
        this.setData({
          showCheckSubmit: false
        })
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
  }
})
