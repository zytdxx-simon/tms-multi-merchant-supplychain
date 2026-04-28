import http from '@/config/requestConfig'
import config from "@/config/index.config.js";

// 公共配置
export const general = (data) => http.post(`${config.baseUrl}/config/general`, data, {
	ignoreToken: true
}, );
// ----------------user
// 微信登录
export const wxlogin = (data) => http.post(`${config.baseUrl}/wechat/login`, data, {
	ignoreToken: true
}, );

// 用户登录
export const login = (data) => http.post(`${config.baseUrl}/user/login`, data, {
	ignoreToken: true
});

// 续登
export const refreshLogin = (data) => http.post(`${config.baseUrl}/user/refreshLogin`, data);

// 城市开通区域
export const openCity = (data) => http.post(`${config.baseUrl}/store/openCity`, data);

// oss
export const uploadSign = (data) => http.post(`${config.baseUrl}/oss/uploadSign`, data, {
	ignoreToken: true
});

// 发送短信 
export const send = (data) => http.post(`${config.baseUrl}/sms/send`, data, {
	ignoreToken: true
});
// 用户信息
export const getInfo = (data) => http.post(`${config.baseUrl}/user/getInfo`, data, {
	ignoreToken: true
});

// 轮播图
export const banner = (data) => http.post(`${config.baseUrl}/banner/list`, data, {
	ignoreToken: true
});

// 门店申请列表
export const applyList = (data) => http.post(`${config.baseUrl}/store/applyList`, data);

// 门店申请详情
export const applyDetail = (data) => http.post(`${config.baseUrl}/store/applyDetail`, data);

// 门店申请提交(增加/修改)
export const applySubmit = (data) => http.post(`${config.baseUrl}/store/applySubmit`, data);

// B2B门店助手授权提交
export const b2bAuthSubmit = (data) => http.post(`${config.baseUrl}/store/b2bAuth`, data);

// 门店切换列表
export const switchList = (data) => http.post(`${config.baseUrl}/store/switchList`, data, {
	ignoreToken: true
});

// 门店详情
export const stroeDetail = (data) => http.post(`${config.baseUrl}/store/detail`, data);

// 首页分类
export const indexList = (data) => http.post(`${config.baseUrl}/category/indexList`, data, {
	ignoreToken: true
});

// 普通分类
export const categoryList = (data) => http.post(`${config.baseUrl}/category/list`, data, {
	ignoreToken: true
});

// 商品列表(包含购物车的顺便带点商品列表)
export const goodsList = (data) => http.post(`${config.baseUrl}/goods/list`, data, {
	ignoreToken: true
});

// 活动商品列表
export const activityGoodsList = (data) => http.post(`${config.baseUrl}/goods/activityGoodsList`, data, {
	ignoreToken: true
});

// 商品详情
export const goodsDetail = (data) => http.post(`${config.baseUrl}/goods/detail`, data, {
	ignoreToken: true
});

// 活动商品详情
export const activityGoodsDetail = (data) => http.post(`${config.baseUrl}/goods/activityGoodsDetail`, data, {
	ignoreToken: true
});

// 购物车增加商品
export const addGoods = (data) => http.post(`${config.baseUrl}/shoppingCart/addGoods`, data, {
	load: true
});

// 购物车删除商品
export const delGoods = (data) => http.post(`${config.baseUrl}/shoppingCart/delGoods`, data);

// 购物车商品数量变动
export const goodsCountChange = (data) => http.post(`${config.baseUrl}/shoppingCart/goodsCountChange`,
	data, {
		load: true
	})

// 购物车刷新
export const refresh = (data) => http.post(`${config.baseUrl}/shoppingCart/refresh`, data, {
	load: true
})

// 运费模板
export const freightTemplate = (data) => http.post(`${config.baseUrl}/shoppingCart/freightTemplate`, data);

// 运费和实付订单总金额(用于前端在购物车页面实时计算运费)
export const freightAndRealPayAmount = (data) => http.post(`${config.baseUrl}/shoppingCart/freightAndRealPayAmount`,
	data);

// 订单确认
export const confirm = (data) => http.post(`${config.baseUrl}/order/confirm`, data);

// 订单红点
export const redDot = (data) => http.post(`${config.baseUrl}/order/redDot`, data);


// 订单创建
export const create = (data) => http.post(`${config.baseUrl}/order/create`, data);

// 订单支付
export const payFreight = (data) => http.post(`${config.baseUrl}/order/payFreight`, data);

// B2B支付成功后更新订单状态
export const updateB2bPayStatus = (data) => http.post(`${config.baseUrl}/order/updateB2bPayStatus`, data);

// 订单列表
export const orderList = (data) => http.post(`${config.baseUrl}/order/list`, data);

// 订单详情
export const orderDetail = (data) => http.post(`${config.baseUrl}/order/detail`, data);

// 订单取消
export const orderCancel = (data) => http.post(`${config.baseUrl}/order/cancel`, data);

// 收货单打点日期
export const dateSignList = (data) => http.post(`${config.baseUrl}/tallySheet/dateSignList`, data, {
	load: true
});

// 收货单详情 /
export const tallySheetDetail = (data) => http.post(`${config.baseUrl}/tallySheet/detail`, data);

// 收货单支付货款
export const tallyPay = (data) => http.post(`${config.baseUrl}/tallySheet/goodsPay`, data);

// 门店地址修改
export const modifyAddress = (data) => http.post(`${config.baseUrl}/store/modifyAddress`, data);