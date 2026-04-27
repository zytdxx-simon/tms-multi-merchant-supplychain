const TransformPages = require('uni-read-pages')
const {
	webpack
} = new TransformPages()
module.exports = {
	productionSourceMap: false, // 关闭生产环境source map，减小包体积
	configureWebpack: {
		plugins: [
			new webpack.DefinePlugin({
				ROUTES: webpack.DefinePlugin.runtimeValue(() => {
					const tfPages = new TransformPages({
						includes: ['path', 'name', 'aliasPath', 'meta']
					});
					return JSON.stringify(tfPages.routes)
				}, true)
			})
		]
	},
	chainWebpack: (config) => {
		// 生产环境关闭source map
		if (process.env.NODE_ENV === 'production') {
			config.devtool(false)
		}
	}
}
