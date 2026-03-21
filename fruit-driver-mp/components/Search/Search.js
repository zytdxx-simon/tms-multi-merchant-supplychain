// components/Search/Search.js
Component({
  /**
   * 组件的属性列表
   */
  properties: {

  },

  /**
   * 组件的初始数据
   */
  data: {
    inputValue: ''
  },

  /**
   * 组件的方法列表
   */
  methods: {
    search(e) {
      this.triggerEvent('handleSearch',e.detail.value)
    },
    handleInputText(e) {
      this.setData({ inputValue: e.detail.value })
    },
  }
})
