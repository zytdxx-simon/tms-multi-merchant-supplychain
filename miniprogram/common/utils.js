export default {
	// export function countDownFun(time) {
	// 	undefined
	// 	time–; //时间一秒秒的减
	// 	let nowTime = new Date().getTime(); //现在时间
	// 	if (nowTime <= time) {
	// 		undefined
	// 		//获取时间差
	// 		let timediff = Math.round((time - nowTime) / 1000);
	// 		//获取还剩多少天
	// 		let day = parseInt(timediff / 3600 / 24);
	// 		//获取还剩多少小时
	// 		let hour = parseInt(timediff / 3600 % 24);
	// 		//获取还剩多少分钟
	// 		let minute = parseInt(timediff / 60 % 60);
	// 		//获取还剩多少秒
	// 		let second = timediff % 60;
	// 		return day + ‘天’ + hour + ‘小时’ + minute + ‘分’ + second + ‘秒’
	// 	} else {
	// 		undefined
	// 		return '00 天00小时00分00秒';
	// 	}
	// },
	/*
	 * 判断空对象
	 */
	isEmpty(val) {
		// null or undefined
		if (val == null) return true;

		if (typeof val === 'boolean') return false;

		if (typeof val === 'number') return !val;

		if (val instanceof Error) return val.message === '';

		switch (Object.prototype.toString.call(val)) {
			// String or Array
			case '[object String]':
			case '[object Array]':
				return !val.length;

				// Map or Set or File
			case '[object File]':
			case '[object Map]':
			case '[object Set]': {
				return !val.size;
			}
			// Plain Object
			case '[object Object]': {
				return !Object.keys(val).length;
			}
		}

		return false;
	},
	/* 
	 * obj 转 params字符串参数  
	 * 例子：{a:1,b:2} => a=1&b=2
	 */
	objParseParam(obj) {
		let paramsStr = "";
		if (obj instanceof Array) return paramsStr;
		if (!(obj instanceof Object)) return paramsStr;
		for (let key in obj) {
			paramsStr += `${key}=${obj[key]}&`;
		}
		return paramsStr.substring(0, paramsStr.length - 1);
	},

	/* 
	 * obj 转 路由地址带参数
	 * 例子：{a:1,b:2} => /pages/index/index?a=1&b=2
	 */
	objParseUrlAndParam(path, obj) {
		let url = path || "/";
		let paramsStr = "";
		if (obj instanceof Array) return url;
		if (!(obj instanceof Object)) return url;
		paramsStr = this.objParseParam(obj);
		paramsStr && (url += "?");
		url += paramsStr;
		return url;
	},

	/* 
	 * 获取url字符串参数
	 */
	getRequestParameters(locationhref) {
		let href = locationhref || "";
		let theRequest = new Object();
		let str = href.split("?")[1];
		if (str != undefined) {
			let strs = str.split("&");
			for (let i = 0; i < strs.length; i++) {
				theRequest[strs[i].split("=")[0]] = (strs[i].split("=")[1]);
			}
		}
		return theRequest;
	},

	/* 
	 * 银行卡每四位空格
	 */
	formatCardNo(cardNo) {
		cardNo += "";
		return cardNo.replace(/\s/g, '').replace(/[^\d]/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
	},

	/**
	 * 乘法，解决js精度损失问题
	 * @param {*} arg1 
	 * @param {*} arg2 
	 */
	accMul(arg1, arg2) {
		arg1 = arg1 || 0;
		var m = 0,
			s1 = arg1.toString(),
			s2 = arg2.toString();
		try {
			m += s1.split(".")[1].length
		} catch (e) {}
		try {
			m += s2.split(".")[1].length
		} catch (e) {}
		return Number(s1.replace(".", "")) * Number(s2.replace(".", "")) / Math.pow(10, m)
	},
	debounce(fn, wait = 500, isImmediate = false) {
		let timerId = null;
		let flag = true;
		if (isImmediate) {
			return function() {
				clearTimeout(timerId);
				if (flag) {
					fn.apply(this, arguments);
					flag = false
				}
				timerId = setTimeout(() => {
					flag = true
				}, wait)
			}
		}
		return function() {
			clearTimeout(timerId);
			timerId = setTimeout(() => {
				fn.apply(this, arguments)
			}, wait)
		}
	}
}
/**  
 * 节流  
 */
// function throttle(fn, wait = 500, isImmediate = false) {  
//   let flag = true;  
//   if (isImmediate) {  
//     return function() {  
//       if (flag) {  
//         fn.apply(this, arguments);  
//         flag = false;  
//         setTimeout(() => {  
//           flag = true  
//         }, wait)  
//       }  
//     }  
//   }  
//   return function() {  
//     if (flag == true) {  
//       flag = false  
//       setTimeout(() => {  
//         fn.apply(this, arguments)  
//         flag = true  
//       }, wait)  
//     }  
//   }  
// }  

// //防抖  
// function debounce(fn, wait = 500, isImmediate = false) {  
//   let timerId = null;  
//   let flag = true;  
//   if (isImmediate) {  
//     return function() {  
//       clearTimeout(timerId);  
//       if (flag) {  
//         fn.apply(this, arguments);  
//         flag = false  
//       }  
//       timerId = setTimeout(() => {  
//         flag = true  
//       }, wait)  
//     }  
//   }  
//   return function() {  
//     clearTimeout(timerId);  
//     timerId = setTimeout(() => {  
//       fn.apply(this, arguments)  
//     }, wait)  
//   }  
// }
