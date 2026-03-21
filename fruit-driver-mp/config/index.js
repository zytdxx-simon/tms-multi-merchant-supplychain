//  环境相关配置 0 开发 | 1 线上 
export const ENVIRONMENT = 0;
//小程序自定义版本号  切记！！！！上传前 +1
export const MINI_VERSIONS = "1.0.1";

const TEST_URL = "http://localhost:18000"; //测试环境
const RUN_URL = "https://fruit.qinrongyi.com"; //生产环境

let BASE_URL = ENVIRONMENT ? RUN_URL : TEST_URL;

export default BASE_URL

// 高德地图 key 大白U选-收货地址
export const GD_MAP_KEY ='749130c05c22542b632bd90a2d05b261';