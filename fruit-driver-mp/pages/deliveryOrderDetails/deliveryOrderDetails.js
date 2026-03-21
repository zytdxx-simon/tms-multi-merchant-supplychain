// pages/deliveryOrderDetails/deliveryOrderDetails.js
import {
  getDeliveryDetail,
  getBatchDelivery,
  getSingleGoodsDetail,
  getGoodsCheck
} from '../../request/delivery'
var toArrayBuffer = require('to-array-buffer');
var Buffer = require('buffer/').Buffer;
import util from '../../utils/util.js';
import drawQrcode from '../../utils/weapp.qrcode.esm.js';
import {parseTime} from '../../utils/index.js'
const myApp = getApp();
Page({

  data: {
    showFreightDes: false, // 查看运费说明
    showCheckSubmit: false, // 校核提交
    tallySheet: {}, // 送货单详情
    tallySheetGoodsList: [], // 送货单详情订单列表
    tallySheetCode: '', // 
    isRevise: false, // 修改送货单
    changeValue: [], // 修改的暂存值
    // 设备信息
    bindDevice: null,
    platform: 'android',
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
		this.getSystemInfo();
    if (options?.tallySheetCode) {
      this.setData({
        tallySheetCode: options.tallySheetCode
      })
      this.getDeliveryDetail(this.data.tallySheetCode)
    }
    // 设备信息
    let bindDevice = wx.getStorageSync('bindDevice');
    this.setData({
      bindDevice: bindDevice
    })
  },
  onReady: function() {
    // 连接蓝牙
    this.setBindDevice(this.data.bindDevice)
  },
  // 送货单详情
  async getDeliveryDetail(tallySheetCode) {
    let data = {
      tallySheetCode
    }
    let res = await getDeliveryDetail(data)
    this.setData({
      tallySheet: res.payload.tallySheet,
      tallySheetGoodsList: res.payload.tallySheetGoodsList
    })
  },
  // 收取货款
  handleToMakeCollectionsCheck() {
    wx.navigateTo({
      url: '/pages/makeCollectionsCheck/makeCollectionsCheck',
      success: (res) => {
        // 通过eventChannel向被打开页面传送数据
        res.eventChannel.emit('sendData', { data: this.data.tallySheet })
      }
    });
  },
  // 开始配送
  startDelivery() {
    const _this = this
    wx.showModal({
      title: '开始配送',
      content: '确认商品已录入完成，开始送货？',
      cancelText: '点错了',
      confirmColor: '#FF822E',
      confirmText: '确认',
      success (res) {
        if (res.confirm) {
          let data = {
            tallySheetCodeList: []
          }
          data.tallySheetCodeList.push(_this.data.tallySheetCode)
          getBatchDelivery(data).then(res => {
            res.code === 0 && myApp.showToast('配送成功')
            _this.getDeliveryDetail(_this.data.tallySheetCode)
          })
        } else if (res.cancel) {
          console.log('用户点击取消')
        } 
      }
    })
       
  },
  // 扫码校核
  handleScanCheck() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode', 'datamatrix', 'pdf417'],
      success: (res) => {
        console.log(res);
        this.getSingleGoodsDetail(res.result)
      },
    })
  },
  // 校核详情跳转
  async getSingleGoodsDetail(result) {
    let data = {}
    console.log(result,'扫码结果');
    if (/^[a-zA-Z]/.test(result)) {
      //按件
      data.tallySheetCode = this.data.tallySheetCode
      data.goodsCode = result.split('@')[1]
      data.goodsType = result.split('@')[0]
      let resData = await getSingleGoodsDetail(data)
      console.log(resData,'按件商品数据');
      wx.navigateTo({
        url: '/pages/index/subPage/collectGoods/collectGoods?type=' + 1,
        success: (res) => {
          res.eventChannel.emit('sendData', {
            data: resData.payload
          })
        }
      });
    } else {
      // 按斤
      data.tallySheetCode = this.data.tallySheetCode
      data.goodsCode = result.split('@')[0]
      let resData = await getSingleGoodsDetail(data)
      console.log(resData,'按斤商品数据');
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
  // 校核提交
  checkSubmit() {
    this.setData({
      showCheckSubmit: true
    })
  },
  // 查看运费说明
  handleWatchFreightDes() {
    this.setData({
      showFreightDes: true
    })
  },
  // 关闭运费说明
  closeFreightDes() {
    this.setData({
      showFreightDes: false
    })
  },
  // 复制
  handleCopy() {
    wx.setClipboardData({
      data: this.data.tallySheetCode,
    })
  },
  // 修改送货单
  reviseGoods() {
    if (this.data.isRevise) {
      let goodsList = this.data.tallySheetGoodsList // 送货单商品数量
      let changeValue = this.data.changeValue // 商品修改值
      // 提交修改
      goodsList.map(async (item, index) => {
        let data = {
          action: 'check',
          goodsCode: item.goodsInfoCode,
          goodsType: item.goodsType,
          tallySheetCode: item.tallSheetCode,
          actualTotalWeight: changeValue[index].actualTotalWeight,
          goodsNum: changeValue[index].goodsNum,
        }
        let res = await getGoodsCheck(data)
        if (res.code === 0) {
          myApp.showToast('修改成功')
          this.setData({
            isRevise: false
          })
          this.getDeliveryDetail(item.tallSheetCode)
        }
      })
    } else {
      // 修改暂存
      let goodsList = this.data.tallySheetGoodsList// 送货单商品数量
      let changeValue = this.data.changeValue // 商品修改值
      goodsList.map((item,index)=> {
        console.log(item);
        let obj = {}
        obj.actualTotalWeight = item.actualTotalWeight
        obj.goodsNum = item.checkNumber
        changeValue.push(obj)
      })
      this.setData({
        isRevise: true,
        changeValue
      })
    }
  },
  // 重量修改
  bindWeightChange(e) {
    let changeIndex = e.currentTarget.dataset.index
    let changeValue = this.data.changeValue
    changeValue[changeIndex].actualTotalWeight = e.detail.value
    this.setData({
      changeValue
    })
    console.log(this.data.changeValue);
  },
  // 数量修改
  bindNumberChange(e) {
    let changeIndex = e.currentTarget.dataset.index
    let changeValue = this.data.changeValue
    changeValue[changeIndex].goodsNum = e.detail.value
    this.setData({
      changeValue
    })
  },

  // 地图
  // getLocation() {
  //   wx.navigateTo({
  //     url: '/pages/deliveryOrderDetails/subPage/map?tallySheetCode='+this.data.tallySheetCode,
  //     success: (result)=>{
        
  //     },
  //     fail: ()=>{},
  //     complete: ()=>{}
  //   });
  // },
  // 导航
  selectMarker() {
    // let id = e.markerId
    wx.openLocation({
      latitude: this.data.tallySheet.deliveryAddressLat,
      longitude: this.data.tallySheet.deliveryAddressLon,
      name: this.data.tallySheet.deliveryAddress
    })
  },
  // 打电话
  getCallPhone() {
    wx.makePhoneCall({
      phoneNumber: this.data.tallySheet.storeContactPhone
    })
  },

  //得到系统信息
	getSystemInfo() {
		let tthis = this;
		wx.getSystemInfo({
			success(res) {
				tthis.setData({
					platform: res.platform
				})
			}
		})
	},
  //重复搜索时，判断设备是否已经存在过滤掉
	findArrItem(arr, id) {
		let index = -1;
		for (let i in arr) {
			if (arr[i].deviceId == id) {
				index = i;
			}
		}
		return index;
	},

	//断开与低功耗蓝牙设备的连接
	closeBLEConnection(event) {
		let tthis = this,
			bindDevice = event.currentTarget.dataset.item;
		wx.closeBLEConnection({
			deviceId: bindDevice.deviceId
		})
		//重置属性
		tthis.setData({
			bindDevice: ''
		});
	},

	//停止蓝牙搜索
	stopBluetoothDevicesDiscovery() {
		let tthis = this;
		wx.stopBluetoothDevicesDiscovery({
			success() {
				console.log('stopBluetoothDevicesDiscovery success')
			},
			fail() {
				console.log('stopBluetoothDevicesDiscovery fail')
			}
		})
	},

	//开始搜寻附近的蓝牙设备
	startBluetoothDevicesDiscovery() {
		let tthis = this;
		//停止蓝牙搜索
		tthis.stopBluetoothDevicesDiscovery();
		//开启蓝牙搜索
		wx.startBluetoothDevicesDiscovery({
			allowDuplicatesKey: false,
			success: (res) => {
				console.log('startBluetoothDevicesDiscovery success', res)
				//搜索，监听返回结果
				tthis.onBluetoothDeviceFound()
			},
			fail: (res) => {
				console.log(res, "搜索蓝牙失败");
			}
		});
	},

	//寻找到新设备的事件的回调函数
	onBluetoothDeviceFound() {
		let tthis = this;
		wx.onBluetoothDeviceFound((res) => {
			console.log('onBluetoothDeviceFound', res);
			res.devices.forEach(device => {
				if (!device.name && !device.localName) {
					return
				}
				console.log('filter onBluetoothDeviceFound start', device, tthis.data.devices);
				const foundDevices = tthis.data.devices;
				const idx = tthis.findArrItem(foundDevices, device.deviceId);
				const data = {};
				if (idx === -1) {
					foundDevices.push(device);
				} else {
					foundDevices[idx] = device;
				}
				console.log('filter onBluetoothDeviceFound end', tthis.data.devices);
				tthis.setData({
					devices: foundDevices
				})
			})
		})
	},

	//查询蓝牙设备
	searchPrint() {
    console.log('开始查询蓝牙设备');
    // app.showToast('已开始查询蓝牙设备')
		let tthis = this;
		//避免连接过多,先断开所有连接,每次初始化才能确保稳定
		wx.closeBluetoothAdapter({
			complete: () => {
				//初始化蓝牙
				wx.openBluetoothAdapter({
					success: (res) => {
						tthis.startBluetoothDevicesDiscovery();
					},
					fail: (res) => {
						if (res.errCode === 10001) {
							console.log('蓝牙未开启');
						} else {
							console.log('蓝牙初始化失败');
						}
					}
				})
			}
		});
	},

	//绑定设备
	setBindDevice(bindDevice) {
		let tthis = this;
    //避免连接过多,先断开所有连接,每次初始化才能确保稳定
    wx.closeBluetoothAdapter({
			complete: () => {
				//初始化蓝牙
				wx.openBluetoothAdapter({
					success: (res) => {
						//创建连接，测试设备是否可以读，可写
		        tthis.createBLEConnection(bindDevice);
					},
					fail: (res) => {
						if (res.errCode === 10001) {
							console.log('蓝牙未开启');
							// wx.showToast({
							// 	title: '蓝牙未开启',
							// 	icon: 'none',
							// });
						} else {
							console.log('蓝牙初始化失败');
						}
					}
				})
			}
		});
	},

	//低功耗蓝牙设备连接
	createBLEConnection(item, callback) {
		console.log('createBLEConnection');
		let tthis = this;
    console.log(item.deviceId, 'deviceId');
		wx.createBLEConnection({
			deviceId: item.deviceId,
			timeout: 15000,
			success: (res) => {
				console.log('蓝牙连接成功');
				tthis.setData({
					bindDevice: item
				});
				//如果蓝牙设备write没定义，说明是新设备需要执行
				if (tthis.data.platform == 'android') {
					if (item.write == undefined) {
						//检查该蓝牙设备是否有写入权限，并保存参数，以便发送数据
						tthis.getBLEDeviceServices(item.deviceId, callback);
					} else {
						callback ? callback() : ''
					}
				} else {
					tthis.getBLEDeviceServices(item.deviceId, callback);
				}
			},
			fail: (res) => {
				console.log("蓝牙连接失败:", res);
				// wx.showToast({
				// 	title: '设备连接失败，请先绑定设备',
				// 	icon: 'none',
				// });
			}
		})
	},

	//获取蓝牙设备所有服务(service)
	getBLEDeviceServices(deviceId, callback) {
		let tthis = this;
		wx.getBLEDeviceServices({
			deviceId,
			success: (res) => {
				console.log('getBLEDeviceServices', res.services)
				for (let i = 0; i < res.services.length; i++) {
					if (res.services[i].isPrimary) {
						tthis.getBLEDeviceCharacteristics(deviceId, res.services[i].uuid, callback)
						return
					}
				}
			},
			fail: (res) => {
				console.log("获取蓝牙服务失败：" + JSON.stringify(res))
			}
		})
	},

	//获取蓝牙设备某个服务中所有特征值(characteristic)
	getBLEDeviceCharacteristics(deviceId, serviceId, callback) {
		let tthis = this;
		wx.getBLEDeviceCharacteristics({
			deviceId,
			serviceId,
			success: (res) => {
				console.log('getBLEDeviceCharacteristics success', res.characteristics)
				for (let i = 0; i < res.characteristics.length; i++) {
					let item = res.characteristics[i];
					let _uuid = item.uuid;
					let bindDevice = tthis.data.bindDevice;
					// 读取低功耗蓝牙设备的特征值的二进制数据值 注意：必须设备的特征值支持 read 才可以成功调用。
					if (item.properties.read) {
						bindDevice.read = true;
					}
					//向低功耗蓝牙设备特征值中写入二进制数据。注意：必须设备的特征值支持 write 才可以成功调用。
					if (item.properties.write) {
						bindDevice.serviceId = serviceId;
						bindDevice.characteristicId = _uuid;
						bindDevice.write = true;
						callback ? callback() : ''
					}
					//启用低功耗蓝牙设备特征值变化时的 notify 功能，使用characteristicValueChange事件
					if (item.properties.notify || item.properties.indicate) {
						wx.notifyBLECharacteristicValueChange({
							deviceId,
							serviceId,
							characteristicId: _uuid,
							state: true,
						})
					}
					//设置当前选中的蓝牙设备，包括是否可读写属性采集
					tthis.setData({
						bindDevice: bindDevice
					});
					console.log(tthis.data);
				}
			},
			fail(res) {
				console.error('获取特征值失败：', res)
			}
		})
	},

	//点击打印
	clickPrint() {
		console.log('clickPrint');
		let tthis = this,
    order = '', //传递进去的打印内容
    device = tthis.data.bindDevice; //可存到后台或者本地缓存来读取传递进来
    console.log(device, '设备信息');
		//避免连接过多，先断开所有连接
		wx.closeBluetoothAdapter({
			success: () => {
				console.log(274, 'clickPrint');
				//初始化蓝牙
				wx.openBluetoothAdapter({
					success: (res) => {
						wx.startBluetoothDevicesDiscovery({
							allowDuplicatesKey: false,
							complete: (res) => {
								callbackOpenBluetooth();
								tthis.stopBluetoothDevicesDiscovery();
							}
						});
					},
					fail: (res) => {
						if (res.errCode === 10001) {
							console.log('蓝牙未开启!');
							wx.showToast({
								title: '蓝牙未开启',
								icon: 'none',
							});
						} else {
							console.log('蓝牙初始化失败!');
						}
					}
				})
			}
		});

		//直接打印
		let callbackConnected = function() {
			console.log('数据生成中...');
			tthis.writeBLECharacteristicValue(device, order);
		};

		//检查设备是否连接
		let callbackOpenBluetooth = function() {
			console.log('检查设备是否连接...');
			if (!device) {
				wx.showToast({
					title: '设备未绑定，请先绑定设备',
					icon: 'none',
				});
			}
			tthis.getConnectedBluetoothDevices(device, callbackConnected);
		};
	},

	//获取已经连接的蓝牙设备,并开始打印
	getConnectedBluetoothDevices(device, callback) {
		console.log('getConnectedBluetoothDevices', device, callback);
		let tthis = this;
		wx.getConnectedBluetoothDevices({
			services: [device.serviceId],
			success(res) {
				console.log('getConnectedBluetoothDevices success', res, device);
				let devices = res.devices;
				let index = tthis.findArrItem(devices, device.deviceId);
				if (index === -1) {
					//如果该设备不是连接的，断开所有蓝牙连接
					for (let i in devices) {
						tthis.closeBLEConnection(devices[i]);
					}
					//重新连接该设备，重新点击打印，再次发送数据给打印机
					tthis.createBLEConnection(device, callback);
				} else {
					callback ? callback() : ''
				}
			}
		})
	},

	//小票打印机打印
	writeBLECharacteristicValue(device, order) {
		let tthis = this;
		let tallySheet = this.data.tallySheet
		let tallySheetGoodsList = this.data.tallySheetGoodsList
		let arrPrint = [];
		//初始化打印机
		arrPrint.push(util.sendDirective([0x1B, 0x40])); //16进制 初始化打印机
		//居中对齐
		arrPrint.push(util.sendDirective([0x1B, 0x61, 0x01])); //居中
		//正文
		arrPrint.push(util.sendDirective([0x1B, 0x0E]));
		arrPrint.push(util.hexStringToBuff("\n好果帮\n\n"));
		arrPrint.push(util.sendDirective([0x1B, 0x14]));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("销售单", ' \n')));
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("自助收银:", '共'+tallySheet.goodsTotalCount+'件')));
		arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("打印时间:", parseTime(new Date()))));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("创建时间:", tallySheet.createTime)));
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("收件信息:", tallySheet.storeName+'('+tallySheet.storeContactPhone+')')));
		tallySheet.remark && arrPrint.push(util.hexStringToBuff(util.printTwoData("收货单备注:", tallySheet.remark)));
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("编号/商品/数量", '金额/折扣')));
		for (let i = 0; i < tallySheetGoodsList.length; i++) {
		  arrPrint.push(util.hexStringToBuff(util.printTwoData(tallySheetGoodsList[i].goodsInfoCode, tallySheetGoodsList[i].actualRealPayAmount+'\n')));
			if (tallySheetGoodsList[i].goodsType === 'activity') {
				arrPrint.push(util.hexStringToBuff(util.printTwoData(tallySheetGoodsList[i].goodsName, '-'+tallySheetGoodsList[i].actualDiscountAmount+'\n')));
			} else {
				arrPrint.push(util.hexStringToBuff(util.printTwoData(tallySheetGoodsList[i].goodsName, '  \n')));
			}
		  
		  arrPrint.push(util.hexStringToBuff(util.printTwoData(`x${tallySheetGoodsList[i].goodsNum}(${tallySheetGoodsList[i].forecastWeight * tallySheetGoodsList[i].salePrice}元/${ tallySheetGoodsList[i].sellUnit})`, '\n')));
			arrPrint.push(util.hexStringToBuff('\n'));
		}
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("商品总计", tallySheet.actualTotalAmount+'\n')));
		arrPrint.push(util.hexStringToBuff('\n'));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("商品优惠", '-'+tallySheet.actualDiscountAmount+'\n')));
		arrPrint.push(util.hexStringToBuff('\n'));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("应付货款", tallySheet.actualRealPayAmount+'\n')));
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		arrPrint.push(util.hexStringToBuff(util.printTwoData("运费", tallySheet.actualFreightAmount+'\n')));
    arrPrint.push(util.hexStringToBuff("————————————————\n"));
		

		// arrPrint.push(util.sendDirective([0x1B, 0x61, 0x00])); // 左对齐
		arrPrint.push(util.hexStringToBuff("\n\n\n"));
		
		let printImgT = function() {
			tthis.printImgT(device, '测试');
		};
		
    //只测试文字
    // tthis.printInfo(device, arrPrint);
		//只测试二维码
		//tthis.printImgT(device, 'W20154221212222');
		//测试文字和二维码
		tthis.printInfo(device, arrPrint, printImgT);

	},
	
	//打印二维码
	printImgT(device, text) {//小票打印
	  console.log('printImgT',Buffer);
		let tthis = this;
		const ctx = wx.createCanvasContext('canvas');
		ctx.clearRect(0, 0, 160, 160);
		drawQrcode({
			canvasId: 'canvas',
			text: String(text),
			width: 160,
			height: 160,
			callback(e) {
				setTimeout(() => {
					// 获取图片数据
					wx.canvasGetImageData({
						canvasId: 'canvas',
						x: 0,
						y: 0,
						width: 160,
						height: 160,
						success(res) {
							let arr = tthis.convert4to1(res.data);
							let data = tthis.convert8to1(arr);
							const cmds = [].concat([27, 97, 1], [29, 118, 48, 0, 20, 0, 160, 0], data, [27, 74, 3], [27, 64]);
							const buffer = toArrayBuffer(Buffer.from(cmds, 'gb2312'));
							let arrPrint = [];
							arrPrint.push(util.sendDirective([0x1B, 0x40]));
							// arrPrint.push(util.sendDirective([0x1B, 0x61, 0x01])); //居中
							for (let i = 0; i < buffer.byteLength; i = i + 20) {
								arrPrint.push(buffer.slice(i, i + 20));
							}
							arrPrint.push(util.hexStringToBuff("\n"));
							arrPrint.push(util.sendDirective([0x1B, 0x61, 0x01])); //居中
							arrPrint.push(util.hexStringToBuff("关注微信号\n"));
							arrPrint.push(util.hexStringToBuff("\n"));
							arrPrint.push(util.hexStringToBuff("\n"));
							tthis.printInfo(device, arrPrint);
						}
					})
				}, 3000);
			}
		});
	},

	printInfo: function(device, arr, callback) {
		let tthis = this;
		if (arr.length > 0) {
			tthis.sendStr(device, arr[0], function(success) {
				arr.shift();
				tthis.printInfo(device, arr, callback);
			}, function(error) {
				console.log(error);
			});
		} else {
			callback ? callback() : '';
		}
	},

	//发送数据
	sendStr: function(device, bufferstr, success, fail) {
		let tthis = this;
    let pos = 0;
    let bytes = bufferstr.byteLength;
    while(bytes > 0) {
      let tmpBuffer;
      if(bytes > 20) {
        tmpBuffer = bufferstr.slice(pos, pos + 20);
        pos += 20;
        bytes -= 20;
      } else {
        tmpBuffer = bufferstr.slice(pos, pos + bytes);
        pos += bytes;
        bytes -= bytes;
      }
      wx.writeBLECharacteristicValue({
        deviceId: device.deviceId,
        serviceId: device.serviceId,
        characteristicId: device.characteristicId,
        value: tmpBuffer,
        success: function(res) {
          success(res);
          console.log('sendStr', bufferstr)
        },
        failed: function(res) {
          fail(res)
          console.log("数据发送失败:" + JSON.stringify(res))
        },
        // complete: function(res) {
        // 	console.log("发送完成:" + JSON.stringify(res))
        // }
      })
    }
		console.log('sendStr', device);
		
	},

	//4合1
	convert4to1(res) {
		let arr = [];
		for (let i = 0; i < res.length; i++) {
			if (i % 4 == 0) {
				let rule = 0.29900 * res[i] + 0.58700 * res[i + 1] + 0.11400 * res[i + 2];
				if (rule > 200) {
					res[i] = 0;
				} else {
					res[i] = 1;
				}
				arr.push(res[i]);
			}
		}
		return arr;
	},

	//8合1
	convert8to1(arr) {
		let data = [];
		for (let k = 0; k < arr.length; k += 8) {
			let temp = arr[k] * 128 + arr[k + 1] * 64 + arr[k + 2] * 32 + arr[k + 3] * 16 + arr[k + 4] * 8 + arr[k + 5] * 4 +
				arr[k + 6] * 2 + arr[k + 7] * 1
			data.push(temp);
		}
		return data;
	},
})