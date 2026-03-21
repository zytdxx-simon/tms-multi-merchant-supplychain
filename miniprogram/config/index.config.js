const CONFIG = {
	//开发环境配置
	development: {
		loginTitleTxt: "xxxx", // 登录页标题
		copyrightTxt: "XXXv1.0", // 版本信息
		assetsPath: "http://cdn.com/img", // 静态资源路径
		baseUrl: "https://fruit.qinrongyi.com",//http://39.105.18.209:18000 https://fruit.xianqinrong.com
		//baseUrl: "http://localhost:18000",//http://39.105.18.209:18000 https://fruit.xianqinrong.com
		tokenKey: "WECHAT_TRADE", // 登录标识
		testOpenId: "wx315eac1bb655c150", // 小程序测试openId
		forcedLogin: false, // touristMode游客模式下APP是否强制用户登录 场景：当用户进入登录页面后无法后退。
		touristMode: true, // APP是否开启游客模式， 游客模式true开启：APP打开后可以进入首页和无权限的页面，游客模式false关闭：APP打开后首先需要登录才能进入， 此时forcedLogin配置项失效。
	},

	//生产环境配置
	production: {
		loginTitleTxt: "xxxxx", // 登录页标题
		copyrightTxt: "XXXv1.0", // 版本信息
		assetsPath: "/static/img", // 静态资源路径
		baseUrl: "https://fruit.qinrongyi.com",
		tokenKey: "WECHAT_TRADE", // 登录标识
		testOpenId: "wx315eac1bb655c150", // 小程序测试openId
		forcedLogin: false, // touristMode游客模式下APP是否强制用户登录 场景：当用户进入登录页面后无法后退。
		touristMode: true, // APP是否开启游客模式， 游客模式true开启：APP打开后可以进入首页和无权限的页面，游客模式false关闭：APP打开后首先需要登录才能进入， 此时forcedLogin配置项失效。
	}

}
export default CONFIG[process.env.NODE_ENV];
