import Cookies from "js-cookie";

const openRegions = [{
  label: '陕西省',
  value: 700000,
  children: [
    {
      label: '西安市',
      value: 710000,
      children: [
        { label: '碑林区', value: 710001 },
        { label: '灞桥区', value: 710002 },
        { label: '雁塔区', value: 710003 },
        { label: '新城区', value: 710004 },
        { label: '莲湖区', value: 710005 },
        { label: '未央区', value: 710006 },
        { label: '阎良区', value: 710007 },
        { label: '临潼区', value: 710600 },
        { label: '蓝田县', value: 710500 },
        { label: '户县', value: 710300 },
        { label: '长安区', value: 710100 },
        { label: '周至县', value: 710400 },
        { label: '高陵县', value: 710200 }
      ]
    },
    {
      label: '咸阳市',
      value: 712000,
      children: [
        { label: '秦都区', value: 712001 },
        { label: '渭城区', value: 712002 },
        { label: '杨凌区', value: 712100 },
        { label: '三原县', value: 713800 },
        { label: '乾县', value: 713300 },
        { label: '永寿县', value: 713400 },
        { label: '长武县', value: 713600 },
        { label: '淳化县', value: 711200 },
        { label: '兴平市', value: 713100 },
        { label: '泾阳县', value: 713700 },
        { label: '礼泉县', value: 713200 },
        { label: '彬县', value: 713500 },
        { label: '旬邑县', value: 711300 },
        { label: '武功县', value: 712200 }
      ]
    }
  ]
}]
const saleSiteRegion = [
  {
    label: '陕西省',
    value: 700000,
    children: [
      {
        label: '西安市',
        value: 710000
      },
      {
        label: '咸阳市',
        value: 712000
      }
    ]
  }
]

function getCityName(citycode) {
  switch (citycode) {
    case 710000:
      return '西安市'
    case 712000:
      return '咸阳市'
    default:
      return '西安市'
  }
}
export default {
  openRegions: openRegions,
  saleSiteRegion: saleSiteRegion,
  getCityName: getCityName
}

