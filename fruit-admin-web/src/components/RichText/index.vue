<template>
  <div ref="editor" />
</template>

<script>
import E from 'wangeditor'
import { uploadImageToLocal } from '@/api/oss/ossApi'

export default {
  name: 'RichText',
  model: {
    prop: 'html',
    event: 'change'
  },
  props: {
    html: String
  },
  data() {
    return {
      isChange: false // 定义判读是否改变的变量
    }
  },
  watch: {
    html: {
      handler: function(nv, ov) {
        const _self = this
        if (nv == null) {
          _self.editor.txt.clear()
        } else {
          if (!_self.isChange) {
            _self.editor.txt.html(nv)
          }
          _self.isChange = false
        }
      },
      deep: true
    }
  },
  mounted() {
    const _self = this
    _self.$nextTick(() => {
      _self.init()
    })
  },
  created() {
  },
  destroyed() {
  },
  activated() {
  },
  updated() {
  },
  deactivated() {
  },
  methods: {
    init() {
      const _self = this
      _self.editor = new E(this.$refs.editor)
      const editor = this.editor
      editor.config.onchange = (html) => {
        _self.isChange = true
        _self.$emit('change', html) // 将内容同步到父组件中
      }
      editor.config.customUploadImg = function(files, insert) {
        // 使用本地上传接口
        uploadImageToLocal(files[0]).then(res => {
          console.log('富文本图片上传成功:', res)
          insert(res, '', '#')
        }).catch(e => {
          console.error('富文本图片上传失败:', e)
          _self.$message.error('图片上传失败')
        })
      }
      editor.txt.html(_self.html)
      editor.create() // 创建编辑器
    }
  }
}
</script>

<style scoped>

</style>
