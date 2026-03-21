import Vue from 'vue'
import App from './App'
import store from './common/store'
import * as $apis from './apis/index'
import _ from 'loadsh'
import uView from "uview-ui";
// import $mUtils from './common/utils.js'
import * as filter from './common/filter'; // global filter
import dayjs from 'dayjs'; 
// 引入路由
import {
	router,
	RouterMount
} from '@/common/router';
var fundebug = require("fundebug-wxjs");
fundebug.init({
	apikey: "3eb6581534b30e277269ec75ee05341813556182c1695ade915db957c7bc82c7"
});
Vue.use(router);
// 让页面的 onLoad 在 onLaunch 之后执行
Vue.prototype.$onLaunched = new Promise(resolve => {
	Vue.prototype.$isResolve = resolve
})

Object.keys(filter).forEach(item => {
	Vue.filter(item, filter[item]);
});
Vue.use(uView);
Vue.config.productionTip = false;

Vue.prototype.$day = dayjs;
Vue.prototype.$_ = _;
Vue.prototype.$apis = $apis;
Vue.prototype.$store = store;
// Vue.prototype.$mUtils = $mUtils;
Vue.prototype.$bus = new Vue() // event Bus 用于无关系组件间的通信。

App.mpType = 'app'


const app = new Vue({
	store,
	...App
})

// #ifdef H5
RouterMount(app, router, '#app')
// #endif

// #ifndef H5
// 为了兼容小程序及app端必须这样写才有效果
app.$mount();
// #endif
