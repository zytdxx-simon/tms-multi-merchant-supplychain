<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.goodsInfoChoose"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.goodsInfoChooseType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in goodsInfoChooseTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">商品状态</div>
            <el-select
              v-model="query.status"
              size="medium"
              clearable
              filterable
              placeholder="请选择"
            >
              <el-option
                v-for="item in dict.goods_info_status"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">商品分类</div>
            <el-select
              v-model="query.type"
              size="medium"
              witch
              clearable
              filterable
              placeholder="请选择"
              @change="queryTypeChange"
            >
              <el-option
                v-for="item in dict.category_type"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
            <treeselect
              v-show="query.type!=='' && query.type!==undefined"
              v-model="query.categoryTemp"
              :options="categorys"
              :load-options="loadCategorys"
              :normalizer="normalizer"
              placeholder="选择分类类目"
            />
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">创建日期</div>
            <el-date-picker
              v-model="query.createTime"
              size="medium"
              class="date-picker"
              value-format="yyyy-MM-dd HH:mm:ss"
              type="datetimerange"
              :picker-options="pickerOptions"
              :default-time="['00:00:00', '23:59:59']"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              align="right"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">预估售价</div>
            <el-input-number
              v-model="query.forecastPriceStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.forecastPriceEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">销售单价</div>
            <el-input-number
              v-model="query.salePriceStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.salePriceEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">实际销量</div>
            <el-input-number
              v-model="query.actualSalesStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.actualSalesEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
        </div>
        <div style="clear: both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <div>
        <el-button
          type="warning"
          :disabled="crud.selections.length===0"
          size="mini"
          icon="el-icon-upload2"
          @click="handlePush(1)"
        >
          上架
        </el-button>
        <el-button
          type="warning"
          :disabled="crud.selections.length===0"
          size="mini"
          icon="el-icon-download"
          @click="handlePull"
        >
          下架
        </el-button>
      </div>
      <!--表单组件-->
      <el-drawer
        :wrapper-closable="false"
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        :title="crud.status.title"
        size="50%"
        @close="drawerClose"
      >
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        >
          <!-- 简单元素 -->
          <el-collapse-transition>
            <div v-show="showContent">
              <el-form-item
                label="供应商"
                required
              >
              <el-select
                v-model="form.goodsInfo.supplierCode"
                style="width: 370px;"
                clearable
                filterable
                placeholder="请选择"
                @change="$forceUpdate()"
              >
                <el-option
                  v-for="item in this.supplierCode"
                  :key="item.supplierCode"
                  :label="item.supplierName"
                  :value="item.supplierCode"
                />
              </el-select>
              </el-form-item>

              <el-form-item
                label="商品名称"
                required
              >
                <el-input
                  v-model="form.goodsInfo.goodsName"
                  style="width: 370px;"
                  placeholder="填写商品名称，最多不超过40个字"
                />
              </el-form-item>

              <el-form-item label="商品描述">
                <el-input
                  v-model="form.goodsInfo.goodsDescription"
                  style="width: 370px;"
                  placeholder="选填，可填写商品卖点"
                />
              </el-form-item>
              <el-form-item label="商品权重">
                <el-input-number
                  v-model="form.goodsInfo.weight"
                  style="width: 370px;"
                  :controls="false"
                  placeholder="选填，数值越小越靠前展示"
                />
              </el-form-item>
              <el-form-item
                v-show="form.goodsInfo.goodsImg"
                label="商品主图"
                required
              >
                <el-image
                  v-model="form.goodsInfo.goodsImg"
                  style="width: 146px;height: 146px"
                  class="el-upload-list__item-thumbnail"
                  :src="form.goodsInfo.goodsImg"
                  alt=""
                />
              </el-form-item>
              <el-form-item
                label="商品图片(最多9张)"
                required
              >
                <el-upload
                  ref="upload"
                  action
                  :limit="9"
                  :file-list="formFileList"
                  accept="image/jpeg,image/png"
                  :on-success="handleMainPicUploadSuccess"
                  list-type="picture-card"
                  :http-request="handleMainPicUpload"
                  :before-upload="beforeMainPicUpload"
                >
                  <i
                    slot="default"
                    class="el-icon-plus"
                  />
                  <div
                    slot="file"
                    slot-scope="{file}"
                  >
                    <el-image
                      style="width: 146px;height: 146px"
                      class="el-upload-list__item-thumbnail"
                      :src="file.url"
                      alt=""
                    />
                    <el-progress
                      style="width: 146px;margin-top: 60px"
                      :text-inside="true"
                      :stroke-width="20"
                      :percentage="file.percentage"
                    />
                    <span class="el-upload-list__item-actions">
                      <span
                        v-if="!disabled"
                        class="el-upload-list__item-delete"
                        @click="handlePicRemove(file)"
                      >
                        <i class="el-icon-delete" />
                      </span>
                      <el-button
                        type="success"
                        icon="el-icon-check"
                        @click="handleMainPic(file)"
                      >主图
                      </el-button>
                    </span>
                  </div>
                </el-upload>
              </el-form-item>
              <el-form-item
                label="商品视频(最多1个)"
                style="width: 370px;"
              >
                <el-upload
                  ref="uploadVideo"
                  action
                  :file-list="formFileVideoList"
                  :limit="1"
                  accept="video/mp4,video/mov"
                  drag
                  class="upload-demo"
                  :http-request="handleMainVideoUpload"
                  :before-upload="beforeMainVideoUpload"
                >
                  <i class="el-icon-upload" />
                  <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                  <div
                    slot="tip"
                    class="el-upload__tip"
                  >只能上传mp4/mov文件
                  </div>
                  <!--                  </div>-->
                </el-upload>
              </el-form-item>
              <el-form-item
                label="商品属性"
                required
              >
                <el-form-item
                  v-for="(attr ,idx) in this.attributes"
                  :key="idx"
                  label=""
                  required
                >
                  <el-select
                    v-model="attr.key"
                    filterable
                    style="width: 100px"
                  >
                    <el-option
                      v-for="item in goodsAttrs"
                      :key="item.label"
                      :label="item.label"
                      :value="item.value"
                    />

                  </el-select>
                  <el-input
                    v-show="attr.key==='自定义'"
                    v-model="attr.keyCustom"
                    style="width: 100px;"
                    placeholder="属性名"
                  />
                  <el-input
                    v-model="attr.value"
                    style="width: 165px;"
                    placeholder="属性描述，6个字以内"
                  />
                  <el-button
                    v-show="idx!==0"
                    type="danger"
                    icon="el-icon-delete"
                    circle
                    @click="delAttribute(idx)"
                  />
                </el-form-item>
                <el-button
                  type="primary"
                  @click="addAttribute"
                >
                  添加属性
                </el-button>
              </el-form-item>
              <el-form-item label="商品角标">
                <el-input
                  v-model="form.goodsInfo.cornerMark"
                  placeholder="选填，最多4个字"
                  style="width: 370px;"
                />
              </el-form-item>
              <el-form-item label="商品标签">
                <el-input
                  v-model="form.goodsInfo.tag"
                  style="width: 370px;"
                  placeholder="选填，若填写多个请以英文逗号区分"
                />
              </el-form-item>
              <el-form-item
                label="商品库存"
                required
              >
                <el-input-number
                  v-model="form.goodsInfo.stock"
                  placeholder="填写商品总库存"
                  style="width: 370px;"
                />
              </el-form-item>
              <el-form-item
                label="商品规格"
                required
              >
                <el-input
                  v-model="form.goodsInfo.specification"
                  placeholder="填写商品规格，例3斤/筐、15-20个/盒"
                  style="width: 370px;"
                />
              </el-form-item>
              <el-form-item
                label="商品分类"
                required
              >
                <el-cascader
                  v-model="form.goodsInfo.categoryId"
                  :options="indexList"
                  :props="{label:'name',value:'categoryId',children:'children'}"
                  clearable
                  @change="cascaderGoodsCategoryChange"
                />
              </el-form-item>
              <el-form-item label="推荐位">
                <el-row>
                  <el-checkbox
                    v-model="isRecommendIndex"
                    @change="isRecommendIndexOnChange"
                  >
                    首页
                  </el-checkbox>
                  <el-select
                    ref="isRecommendIndex"
                    v-model="form.goodsInfo.indexCategoryId"
                    :disabled="!isRecommendIndex"
                    clearable
                    filterable
                    placeholder="请选择"
                  >
                    <el-option
                      v-for="item in normalList"
                      :key="parseInt(item.categoryId)"
                      :label="item.name"
                      :value="parseInt(item.categoryId)"
                    />
                  </el-select>
                </el-row>
                <el-checkbox
                  v-model="isRecommendShoppingCart"
                  @change="isRecommendShoppingCartOnChange"
                >
                  购物车
                </el-checkbox>
              </el-form-item>
              <el-form-item
                label="成本单价"
                required
              >
                <el-input-number
                  v-model="form.goodsInfo.costPrice"
                  :controls="false"
                  :precision="2"
                  style="width: 370px;"
                />
                <span>元</span>
              </el-form-item>
              <el-form-item
                label="单价单位"
                required
              >
                <el-select
                  v-model="form.goodsInfo.priceUnit"
                  style="width: 100px;"
                  clearable
                  filterable
                  placeholder="请选择"
                  @change="priceUnitChange"
                >
                  <el-option
                    v-for="item in this.priceUnit"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
                <el-input
                  v-if="form.goodsInfo.priceUnit==='自定义'"
                  v-model="form.goodsInfo.priceUnitCustom"
                  style="width: 100px;"
                />
              </el-form-item>
              <el-form-item
                label="销售单价"
                required
              >
                <el-input-number
                  v-model="form.goodsInfo.salePrice"
                  :controls="false"
                  :precision="2"
                  style="width: 370px;"
                  @change="salePriceChange"
                />
                <span>元</span>
              </el-form-item>
              <el-form-item
                label="服务费"
                required
              >
                <el-input-number
                  v-model="form.goodsInfo.serviceFee"
                  :controls="false"
                  :precision="2"
                  style="width: 370px;"
                  @change="salePriceChange"
                />
                <span>元</span>
              </el-form-item>
              <el-form-item
                label="预估重量"
                required
              >
                <el-input-number
                  v-model="form.goodsInfo.forecastWeight"
                  :controls="false"
                  :precision="2"
                  style="width: 370px;"
                  placeholder="填写预估数量/重量"
                  @change="forecastWeightChange"
                />
              </el-form-item>
              <el-form-item label="预估售价">
                <el-input-number
                  v-model="form.goodsInfo.forecastPrice"
                  :controls="false"
                  disabled
                  placeholder="填写单价与重量后自动计算"
                  :precision="2"
                  style="width: 370px;"
                />
              </el-form-item>
              <el-form-item
                label="售价单位"
                required
              >
                <el-select
                  v-model="form.goodsInfo.sellUnit"
                  clearable
                  style="width: 100px;"
                  filterable
                  placeholder="请选择"
                  @change="sellUnitChange"
                >
                  <el-option
                    v-for="item in this.sellUnit"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
                <el-input
                  v-if="form.goodsInfo.sellUnit==='自定义'"
                  v-model="form.goodsInfo.sellUnitCustom"
                  style="width: 100px;"
                  @input="sellUnitCustomInput"
                />
              </el-form-item>
              <el-form-item label="售价标签">
                <el-input
                  v-model="form.goodsInfo.priceLabel"
                  :controls="false"
                  placeholder="选填，若不填写默认已预估售价生成"
                  style="width: 370px;"
                />
              </el-form-item>
              <el-form-item label="商品详情">
                <RichText
                  v-model="form.goodsInfo.goodsDetail"
                  style="width: 570px"
                  @change="detailChangeHtml"
                />
              </el-form-item>
              <el-form-item label="购买须知">
                <RichText
                  v-model="form.goodsInfo.purchaseSpecification"
                  style="width: 570px"
                  @change="instructionsChangeHtml"
                />
              </el-form-item>
            </div>
          </el-collapse-transition>

          <el-collapse-transition name="slide-fade">
            <div v-show="!showContent">
              <el-card
                v-for="(itm,idx) in form.saleSiteDtoList"
                :key="idx"
                class="el-card__body"
              >
                <el-form-item
                  label="销售站点"
                  required
                >
                  <el-cascader
                    :key="idx"
                    v-model="itm.areaGoodsInfoCodeArr"
                    :options="saleSiteRegion"
                    clearable
                    @change="cascaderSaleSiteChange"
                  />
                </el-form-item>
                <el-form-item
                  label="商品库存"
                  style="margin-top: 20px"
                  required
                >
                  <el-input-number
                    v-model="itm.areaGoodsInfoStock"
                    style="width: 300px;"
                    :controls="false"
                  />
                </el-form-item>
                <el-form-item
                  label="成本单价"
                  required
                >
                  <el-input-number
                    v-model="itm.areaGoodsInfoCostPrice"
                    style="width: 300px;"
                    :precision="2"
                    :controls="false"
                  />
                </el-form-item>
                <el-form-item
                  label="销售单价"
                  required
                >
                  <el-input-number
                    v-model="itm.areaGoodsInfoSalePrice"
                    style="width: 300px;"
                    :precision="2"
                    :controls="false"
                  />
                </el-form-item>
                <el-form-item
                  label="预估售价"
                  required
                >
                  <el-input-number
                    :precision="2"
                    disabled
                    :value="itm.areaGoodsInfoSalePrice*form.goodsInfo.forecastWeight"
                    style="width: 300px;"
                    :controls="false"
                  />
                </el-form-item>
                <el-form-item
                  label="售价标签"
                >
                  <el-input
                    v-model="itm.areaGoodsInfoPriceLabel"
                    style="width: 300px;"
                    :controls="false"
                  />
                </el-form-item>
                <el-button
                  style="margin-left: 80px;"
                  type="primary"
                  @click="addSaleSite"
                >添加销售站点
                </el-button>
                <el-button
                  v-if="idx!==0"
                  style="margin-left: 20px;"
                  type="danger"
                  @click="delSaleSite(idx)"
                >删除销售站点
                </el-button>
              </el-card>
            </div>
          </el-collapse-transition>
          <el-form-item
            label=""
            style="margin-top: 20px"
          >
            <el-button
              v-show="this.showContent"
              type="text"
              @click="crud.cancelCU"
            >
              取消
            </el-button>
            <el-button
              v-if="drawStatus==='add'"
              :loading="crud.status.cu === 2"
              type="success"
              @click="handleNext"
            >
              {{
                this.showContent ? '下一步' : '上一步'
              }}
            </el-button>
            <el-button
              v-show="!this.showContent || drawStatus=== 'edit'"
              :loading="crud.status.cu === 2"
              type="primary"
              @click="crud.submitCU"
            >
              确认
            </el-button>
          </el-form-item>
        </el-form>
      </el-drawer>
      <!--表格渲染-->
      <el-table
        ref="table"
        key="table"
        v-loading="crud.loading"
        :data="crud.data"
        size="small"
        style="width: 100%;"
        @selection-change="crud.selectionChangeHandler"
      >
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column prop="goodsName" label="商品名称" width="300">
          <template slot-scope="{row}">
            <div class="goods_des">
              <img :src="row.goodsImg" class="goods_image">
              <div>
                <div class="goods_name">{{ row.goodsName }}</div>
                <div class="goods_code">商品编号：{{ row.goodsInfoCode }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="stock"
          label="商品库存"
        />
        <el-table-column
          prop="actualSales"
          label="实际销量"
        />

        <el-table-column
          prop="forecastPrice"
          label="预估售价"
        >
          <template slot-scope="scope">
            ¥{{ scope.row.forecastPrice }}
          </template>
        </el-table-column>
        <el-table-column
          prop="salePrice"
          label="销售单价"
        >
          <template slot-scope="scope">
            ¥{{ scope.row.salePrice }}
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          prop="forecastWeight"-->
        <!--          label="预估重量/数量"-->
        <!--        />-->
        <el-table-column
          prop="status"
          label="商品状态"
        >
          <template slot-scope="scope">
            <span :style="goodsStatus(scope.row)">●</span>
            {{ dict.label.goods_info_status[scope.row.status] }}
          </template>
        </el-table-column>

        <el-table-column
          prop="createTime"
          label="创建时间"
        />
        <el-table-column
          v-if="checkPer(['admin','goodsInfo:edit','goodsInfo:del'])"
          fixed="right"
          label="操作"
          width="150px"
          align="center"
        >
          <template slot-scope="scope">
            <el-button
              type="warning"
              size="mini"
              style="margin-bottom: 5px"
              @click="handleSaleSite(scope.row)"
            >
              站点
            </el-button>
            <udOperation
              :data="scope.row"
              :permission="permission"
            />
          </template>
        </el-table-column>
      </el-table>
      <!--分页组件-->
      <pagination />
    </div>

    <el-dialog
      key="saleTable"
      :data="saleSite"
      width="84%"
      :visible.sync="dialogTableVisible"
    >
      <el-button
        type="warning"
        size="mini"
        @click="handleAddSaleSite"
      >
        新增
      </el-button>
      <el-table
        ref="saleTable"
        key="saleTable"
        v-loading="saleSite.loading"
        width="100%"
        :data="saleSite.data"
      >

        <el-table-column
          property="date"
          label="站点"
        >
          <template slot-scope="scope">
            <el-cascader
              v-model="scope.row.cityCodeArr"
              :placeholder="getCityName(scope.row.cityCode)"
              :disabled="!scope.row.edit_status"
              :show-all-levels="false"
              :options="saleSiteRegion"
              clearable
              @change="cascaderSaleSiteChange"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="库存"
        >
          <template slot-scope="scope">
            <el-input-number
              v-model="scope.row.stock"
              :disabled="!scope.row.edit_status"
              style="width: 80px"
              :controls="false"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="实际销量"
        >
          <template slot-scope="scope">
            <el-input-number
              v-model="scope.row.actualSales"
              :disabled="true"
              style="width: 80px"
              :controls="false"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="成本单价"
        >
          <template slot-scope="scope">
            ¥
            <el-input-number
              v-model="scope.row.costPrice"
              style="width: 80px"
              :disabled="!scope.row.edit_status"
              :controls="false"
              :precision="2"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="销售单价"
        >
          <template slot-scope="scope">
            ¥
            <el-input-number
              v-model="scope.row.salePrice"
              style="width: 80px"
              :disabled="!scope.row.edit_status"
              :controls="false"
              :precision="2"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="预估售价"
        >
          <template slot-scope="scope">
            ¥
            <el-input-number
              :value="scope.row.salePrice * saleSite.goodsInfo.forecastWeight"
              style="width: 80px"
              :controls="false"
              :disabled="true"
              :precision="2"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="售价标签"
        >
          <template slot-scope="scope">
            <el-input
              v-model="scope.row.priceLabel"
              :disabled="!scope.row.edit_status"
              style="width: 80px"
            />
          </template>
        </el-table-column>

        <el-table-column
          property="name"
          label="投放状态"
        >
          <template slot-scope="scope">
            <el-select
              v-model="scope.row.status"
              style="width: 100px;"
              filterable
              placeholder="请选择"
              :disabled="!scope.row.edit_status"
              @change="areaGoodsStatusChange"
            >
              <el-option
                v-for="item in dict.area_goods_status"
                :key="item.value"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column
          property="createTime"
          label="创建时间"
        />
        <el-table-column
          label="操作"
        >
          <template slot-scope="scope">
            <el-button
              v-show="!scope.row.edit_status"
              type="warning"
              size="mini"
              style="margin: 4px"
              @click="handleStopSaleSite(scope.row)"
            >
              {{ scope.row.status == 1 ? "中止" : "投放" }}
            </el-button>
            <el-button
              v-show="!scope.row.edit_status"
              type="success"
              size="mini"
              style="margin: 4px"
              @click="handleEditSaleSite(scope)"
            >
              编辑
            </el-button>
            <el-button
              v-show="scope.row.edit_status"
              type="warning"
              size="mini"
              style="margin: 4px"
              @click="handleCancelSaleSite(scope)"
            >
              取消
            </el-button>
            <el-button
              v-show="scope.row.edit_status"
              type="primary"
              size="mini"
              style="margin: 4px"
              @click="handleSaveSaleSite(scope.row)"
            >
              保存
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        :page-size.sync="saleSite.page.size"
        :total="saleSite.page.total"
        :current-page.sync="saleSite.page.page"
        style="margin-top: 8px;"
        layout="prev, pager, next"
        @size-change="saleSiteSizeChangeHandler($event)"
        @current-change="saleSitePageChangeHandler"
      />

    </el-dialog>
  </div>
</template>

<script>
import crudGoodsInfo from '@/api/goods/goodsInfo'
import crudAreaGoodsInfo from '@/api/goods/areaGoodsInfo'
import CRUD, { crud, form, header, presenter } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import shortcutsDateTime from '@/utils/shortcutsDateTime'
import 'element-ui/lib/theme-chalk/base.css'
import { upload,deleteObject } from '@/api/oss/ossApi'
import RichText from '@/components/RichText'
import saleSiteRegion from '@/utils/regions'
import crudCategory from '@/api/goods/category'
import crudSupplier from '@/api/supplierInfo'
import _ from 'lodash'
import dayjs from 'dayjs'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'


const defaultSaleSit = {
  /**
   *是否为编辑状态
   */
  edit_status: false,
  /**
   * 是否是新增的对象
   */
  add_object: true,
  /**
   * 销量
   */
  actualSales: null,
  /**
   * 域商品编码 [编辑]
   * @type {null}
   */
  areaGoodsInfoCode: null,
  /**
   * 区域商品序号 [编辑]
   */
  areaGoodsInfoId: null,
  /**
   * 城市编码
   */
  cityCode: null,
  /**
   * 城市编码
   */
  cityCodeArr: null,
  /**
   * 成本单价
   */
  costPrice: null,
  /**
   * 创建时间
   */
  createTime: null,
  /**
   * 商品编码
   */
  goodsInfoCode: null,
  /**
   * 售价标签
   */
  priceLabel: null,
  /**
   * 销售单价
   */
  salePrice: null,
  /**
   * 商品状态
   */
  status: null,
  /**
   * 商品库存 1投放中 2已中止
   */
  stock: null
}

const defaultForm = {
  actualSales: null,
  attribute: null,
  categoryId: null,
  cornerMark: null,
  costPrice: null,
  createTime: null,
  forecastPrice: null,
  forecastWeight: null,
  goodsDescription: null,
  goodsDetail: null,
  goodsDetailImgs: null,
  goodsImg: null,
  goodsInfoCode: null,
  goodsInfoId: null,
  goodsName: null,
  indexCategoryId: null,
  isDelete: null,
  isRecommendShoppingCart: null,
  priceLabel: null,
  priceUnit: null,
  salePrice: null,
  sales: null,
  sellUnit: null,
  specification: null,
  purchaseSpecification: null,
  status: null,
  stock: null,
  tag: null,
  updateTime: null,
  weight: null,
  goodsInfo: {
    actualSales: null,
    attribute: null,
    categoryId: null,
    cornerMark: null,
    costPrice: null,
    createTime: null,
    forecastPrice: null,
    forecastWeight: null,
    goodsDescription: null,
    goodsDetail: null,
    goodsDetailImgs: null,
    goodsImg: null,
    goodsInfoCode: null,
    goodsInfoId: null,
    goodsName: null,
    indexCategoryId: null,
    isDelete: null,
    isRecommendShoppingCart: null,
    priceLabel: null,
    priceUnit: null,
    priceUnitCustom: null,
    salePrice: null,
    sales: null,
    sellUnit: null,
    sellUnitCustom: null,
    specification: null,
    purchaseSpecification: null,
    status: null,
    stock: null,
    tag: null,
    updateTime: null,
    weight: null
  },
  saleSiteDtoList: [
    {
      areaGoodsInfoCityCode: null,
      areaGoodsInfoCodeArr: [],
      areaGoodsInfoCostPrice: null,
      areaGoodsInfoPriceLabel: null,
      areaGoodsInfoSalePrice: null,
      areaGoodsInfoStock: null
    }
  ]
}

const initAtt = { key: '毛重', keyCustom: '', value: '' }
const EDIT = 'edit'
const ADD = 'add'

export default {
  name: 'GoodsInfo',
  components: { Treeselect, pagination, crudOperation, rrOperation, udOperation, RichText },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['goods_info_status', 'area_goods_status', 'category_type'],
  cruds() {
    return CRUD({
      title: '商品',
      url: 'api/goodsInfo',
      idField: 'goodsInfoId',
      sort: 'goodsInfoId,desc',
      crudMethod: { ...crudGoodsInfo },
      form: {
        goodsInfo: {
          actualSales: this.actualSales,
          attribute: this.attribute,
          categoryId: this.categoryId,
          cornerMark: this.cornerMark,
          costPrice: this.costPrice,
          createTime: this.createTime,
          forecastPrice: this.forecastPrice,
          forecastWeight: this.forecastWeight,
          goodsDescription: this.goodsDescription,
          goodsDetail: this.goodsDetail,
          goodsDetailImgs: this.goodsDetailImgs,
          goodsImg: this.goodsImg,
          goodsInfoCode: this.goodsInfoCode,
          goodsInfoId: this.goodsInfoId,
          goodsName: this.goodsName,
          indexCategoryId: this.indexCategoryId,
          isDelete: this.isDelete,
          isRecommendShoppingCart: this.isRecommendShoppingCart,
          priceLabel: this.priceLabel,
          priceUnit: this.priceUnit,
          priceUnitCustom: this.priceUnitCustom,
          salePrice: this.salePrice,
          sales: this.sales,
          sellUnit: this.sellUnit,
          sellUnitCustom: null,
          specification: this.specification,
          status: this.status,
          stock: this.stock,
          tag: this.tag,
          updateTime: this.updateTime,
          weight: this.weight,
          serviceFee:this.serviceFee,
          supplierCode:this.supplierCode
        }
      },
      query: {
        forecastPrice: [],
        salePrice: [],
        actualSales: [],
        categoryTemp: null,
        type: ''
      },
      optShow: {
        add: true,
        edit: true,
        del: true,
        download: false,
        reset: true
      }
    })
  },
  data() {
    return {
      searchData: {
        goodsInfoChooseType: '1'
      },
      goodsInfoChooseTypeOptions: [
        { label: '商品名称', value: '1' },
        { label: '商品编号', value: '2' }
      ],
      ...CRUD,
      categorys: [],
      saleSite: {
        page: {
          goodsInfoCode: '20220209303787097276418',
          // 页码
          page: 0,
          // 每页数据条数
          size: 10,
          // 总数据条数
          total: 0
        },
        goodsInfo: {},
        // 整体loading
        loading: false,
        data: []
      },
      dialogTableVisible: false,
      drawStatus: '',
      attributes: [],
      goodsAttrs: [
        { value: '毛重', label: '毛重' },
        { value: '净重', label: '净重' },
        { value: '等级', label: '等级' },
        { value: '产地', label: '产地' },
        { value: '包装形式', label: '包装形式' },
        { value: '存储', label: '存储' },
        { value: '不良率', label: '不良率' },
        { value: '产地直销', label: '产地直销' },
        { value: '是否进口', label: '是否进口' },
        { value: '自定义', label: '自定义' }
      ],
      priceUnit: [
        { value: '斤', label: '斤' },
        { value: '克', label: '克' },
        { value: '扎', label: '扎' },
        { value: '根', label: '根' },
        { value: '包', label: '包' },
        { value: '自定义', label: '自定义' }
      ],
      sellUnit: [
        { value: '件', label: '件' },
        { value: '筐', label: '筐' },
        { value: '箱', label: '箱' },
        { value: '捆', label: '捆' },
        { value: '扎', label: '扎' },
        { value: '盒', label: '盒' },
        { value: '袋', label: '袋' },
        { value: '自定义', label: '自定义' }
      ],
      supplierCode: [

      ],
      ...saleSiteRegion,
      isRecommendIndex: false,
      isRecommendShoppingCart: false,
      formFileList: [],
      formFileVideoList: [],
      indexList: [],
      normalList: [],
      editor1: null,
      editorData1: null,
      editor2: null,
      editorData2: null,
      uploadPath: 'fruit-admin/goods/goodsInfo/',
      showContent: true,
      dialogImageUrl: '',
      dialogVisible: false,
      disabled: false,
      pickerOptions: {
        shortcuts: shortcutsDateTime
      },
      permission: {
        add: ['admin', 'goodsInfo:add'],
        edit: ['admin', 'goodsInfo:edit'],
        del: ['admin', 'goodsInfo:del']
      },
      rules: {},
      queryTypeOptions: [
        { key: 'goodsInfoCode', display_name: '商品编码' },
        { key: 'categoryId', display_name: '分类序号' },
        { key: 'indexCategoryId', display_name: '首页分类序号' },
        { key: 'goodsName', display_name: '商品名称' },
        { key: 'status', display_name: '商品状态' }
      ]
    }
  },
  watch: {
    formFileList: {
      handler: function(nv, ov) {
        // const _self = this
        // 变动图片url
        // _self.form.goodsInfo.goodsDetailImgs = null
      },
      deep: true
    },
    'form.goodsInfo.goodsDetailImgs': {
      handler: function(nv, ov) {
      },
      deep: true
    }
  },
  mounted() {
  },
  created() {
    const _self = this
    _self.loadIndexList()
    _self.loadNormalList()
    _self.loadSupplierList()
  },
  methods: {
    // 商品状态
    goodsStatus(row) {
      switch (row.status) {
        case 1:
          return 'color: #3e91f7;'
        case 2:
          return 'color: #de503f;'
        default:
          return 'color: #000000'
      }
    },
    buildInnerGoodsInfo(obj, goodsInfo) {
      //console.log('here......',obj,goodsInfo);
      // 把form对象赋值给form.goodsInfo
      obj.goodsInfo.actualSales = goodsInfo.actualSales
      obj.goodsInfo.attribute = goodsInfo.attribute
      obj.goodsInfo.categoryId = goodsInfo.categoryId
      obj.goodsInfo.cornerMark = goodsInfo.cornerMark
      obj.goodsInfo.costPrice = goodsInfo.costPrice
      obj.goodsInfo.createTime = goodsInfo.createTime
      obj.goodsInfo.forecastPrice = goodsInfo.salePrice * goodsInfo.forecastWeight
      obj.goodsInfo.forecastWeight = goodsInfo.forecastWeight
      obj.goodsInfo.goodsDescription = goodsInfo.goodsDescription
      obj.goodsInfo.goodsDetail = goodsInfo.goodsDetail
      obj.goodsInfo.goodsDetailImgs = goodsInfo.goodsDetailImgs
      obj.goodsInfo.goodsImg = goodsInfo.goodsImg
      obj.goodsInfo.goodsInfoCode = goodsInfo.goodsInfoCode
      obj.goodsInfo.goodsInfoId = goodsInfo.goodsInfoId
      obj.goodsInfo.goodsName = goodsInfo.goodsName
      obj.goodsInfo.indexCategoryId = goodsInfo.indexCategoryId
      obj.goodsInfo.isDelete = goodsInfo.isDelete

      obj.goodsInfo.serviceFee = goodsInfo.serviceFee
      obj.goodsInfo.supplierCode = goodsInfo.supplierCode

      // 是否推荐到购物车转成bool
      obj.goodsInfo.isRecommendShoppingCart = goodsInfo.isRecommendShoppingCart

      obj.goodsInfo.priceLabel = goodsInfo.priceLabel
      obj.goodsInfo.priceUnit = goodsInfo.priceUnit
      obj.goodsInfo.salePrice = goodsInfo.salePrice
      obj.goodsInfo.sales = goodsInfo.sales
      obj.goodsInfo.sellUnit = goodsInfo.sellUnit
      obj.goodsInfo.specification = goodsInfo.specification
      obj.goodsInfo.purchaseSpecification = goodsInfo.purchaseSpecification
      obj.goodsInfo.status = goodsInfo.status
      obj.goodsInfo.stock = goodsInfo.stock
      obj.goodsInfo.tag = goodsInfo.tag
      obj.goodsInfo.updateTime = goodsInfo.updateTime
      obj.goodsInfo.weight = goodsInfo.weight
    },
    /**
     * 如果最好一位是逗号,去掉最后一位的逗号
     * @param str
     * @returns {*}
     */
    trimComma(str) {
      let tmp = str
      if (str.endsWith(',')) {
        tmp = str.slice(0, str.length - 1)
      }
      console.log(tmp)
      return tmp
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      const _self = this
      _self.query.categoryId = null
      _self.query.indexCategoryId = null
      if (_self.query.type === 1) {
        _self.query.categoryId = _self.query.categoryTemp
      } else if (_self.query.type === 2) {
        _self.query.indexCategoryId = _self.query.categoryTemp
      }
      // 搜索参数格式化
      this.query.goodsName = this.searchData.goodsInfoChooseType === '1' ? this.query.goodsInfoChoose : '' // 商品名称
      this.query.goodsInfoCode = this.searchData.goodsInfoChooseType === '2' ? this.query.goodsInfoChoose : '' // 商品编号
      return true
    },
    // 新建 - 之前
    [CRUD.HOOK.beforeToAdd](form) {
      const _self = this
      _self.drawStatus = ADD
      _self.attributes = [initAtt]
      return true
    },
    // 提交 - 之前
    [CRUD.HOOK.beforeSubmit](form) {
      const _self = this
      form.form.goodsInfo.goodsDetailImgs = ''
      //  formFileList formFileVideoList url 追回到 form.goodsInfo.goodsDetailImgs里
      if (_self.formFileVideoList.length > 0) {
        _self.formFileVideoList.map(it => {
          form.form.goodsInfo.goodsDetailImgs += it.url
          form.form.goodsInfo.goodsDetailImgs += ','
        })
      }
      form.form.goodsInfo.goodsDetailImgs = _self.trimComma(form.form.goodsInfo.goodsDetailImgs)
      if (_self.formFileList.length > 0) {
        _self.formFileList.map(it => {
          form.form.goodsInfo.goodsDetailImgs += it.url
          form.form.goodsInfo.goodsDetailImgs += ','
        })
      }
      form.form.goodsInfo.goodsDetailImgs = _self.trimComma(form.form.goodsInfo.goodsDetailImgs)

      if (_self.attributes.length > 0) {
        const tmpAttr = []
        _self.attributes.map(it => {
          let key = it.key
          // 处理自定义属性
          if (key === '自定义') {
            key = it.keyCustom
          }
          tmpAttr.push({ [key]: it.value })
        })
        form.form.goodsInfo.attribute = JSON.stringify(tmpAttr)
      }

      // areaGoodsInfoCodeArr中CityCode 赋值给 areaGoodsInfoCityCode
      const saleSiteDtoList = form.form.saleSiteDtoList
      if (saleSiteDtoList.length > 0) {
        saleSiteDtoList.map(it => {
          it.areaGoodsInfoCityCode = it.areaGoodsInfoCodeArr[1]
        })
      }

      // 提交自定义单价单位赋值
      if (form.form.goodsInfo.priceUnit === '自定义') {
        form.form.goodsInfo.priceUnit = form.form.goodsInfo.priceUnitCustom
      }
      // 提交自定义售价单位赋值
      if (form.form.goodsInfo.sellUnit === '自定义') {
        form.form.goodsInfo.sellUnit = form.form.goodsInfo.sellUnitCustom
      }

      if (_self.drawStatus === ADD) {
        form.form.goodsInfo.status = 1
        if (!_self.formValidateAdd(form)) {
          return false
        }
      }
      if (_self.drawStatus === EDIT) {
        if (!_self.formValidate()) {
          return false
        }
      }

      return true
    },
    // 编辑 - 之前
    [CRUD.HOOK.beforeToEdit](form) {
      const _self = this
      _self.drawStatus = EDIT

      _self.buildInnerGoodsInfo(form.form, form.form)
      form.form.goodsInfo.indexCategoryId === 0 && (form.form.goodsInfo.indexCategoryId = null)
      if (form.form.attribute != null && form.form.attribute !== '') {
        try {
          _self.attributes = []
          const tmpArr = JSON.parse(form.form.attribute)
          tmpArr.map(it => {
            let key = Object.keys(it)[0]
            const value = it[Object.keys(it)]
            let keyCustom = ''
            if (!_.find(_self.goodsAttrs, o => o.value === key)) {
              keyCustom = key
              key = '自定义'
            }
            console.log({ key, keyCustom, value })
            _self.attributes.push({ key, keyCustom, value })
          })
        } catch (e) {
          console.warn(e)
        }
      } else {
        console.warn('此商品没有商品属性')
      }

      // 推荐到首页不为空
      _self.isRecommendIndex = !!form.form.goodsInfo.indexCategoryId
      // 是否推荐到购物车
      _self.isRecommendShoppingCart = !!form.form.goodsInfo.isRecommendShoppingCart

      // goodsInfo.goodsDetailImgs 恢复到 formFileList formFileVideoList

      if (form.form.goodsInfo.goodsDetailImgs != null && form.form.goodsInfo.goodsDetailImgs !== '') {
        const split = form.form.goodsInfo.goodsDetailImgs.split(',')
        for (let i = 0; i < split.length; i++) {
          const httpUrl = split[i]
          const splitElement = httpUrl.split([','])[0]
          if (i === 0 && (splitElement === 'mp4' || splitElement === 'mov')) {
            _self.formFileVideoList.push({ percentage: 100, url: httpUrl })
          } else {
            _self.formFileList.push({ percentage: 100, url: httpUrl })
          }
        }
      }
      let findPriceUnit = false
      _self.priceUnit.map(it => {
        if (it.value === form.form.goodsInfo.priceUnit) {
          findPriceUnit = true
        }
      })
      // 在已有xx单位里没有找到,交换自定义,为了适合组件
      if (!findPriceUnit) {
        form.form.goodsInfo.priceUnitCustom = form.form.goodsInfo.priceUnit
        form.form.goodsInfo.priceUnit = '自定义'
      }

      let findSellUnit = false
      _self.sellUnit.map(it => {
        if (it.value === form.form.goodsInfo.sellUnit) {
          findSellUnit = true
        }
      })
      // 在已有xx单位里没有找到,交换自定义,为了适合组件
      if (!findSellUnit) {
        form.form.goodsInfo.sellUnitCustom = form.form.goodsInfo.sellUnit
        form.form.goodsInfo.sellUnit = '自定义'
      }

      return true
    },
    formValidateAdd(form) {
      const _self = this
      const saleSiteDtoList = form.form.saleSiteDtoList
      if (saleSiteDtoList.length <= 0) {
        _self.$message({
          message: '投放站点不能空',
          type: 'warning'
        })
        return false
      }
      for (let i = 0; i < saleSiteDtoList.length; i++) {
        const saleSiteDtoListElement = saleSiteDtoList[i]
        if (saleSiteDtoListElement.areaGoodsInfoCityCode === undefined ||
          saleSiteDtoListElement.areaGoodsInfoCityCode === null ||
          saleSiteDtoListElement.areaGoodsInfoCityCode === ''
        ) {
          _self.$message({
            message: `第${i + 1}投放站点城市不能为空`,
            type: 'warning'
          })
          return false
        }
        if (saleSiteDtoListElement.areaGoodsInfoCostPrice === undefined ||
          saleSiteDtoListElement.areaGoodsInfoCostPrice === null ||
          saleSiteDtoListElement.areaGoodsInfoCostPrice === 0
        ) {
          _self.$message({
            message: `第${i + 1}投放站点成本售价不能为空`,
            type: 'warning'
          })
          return false
        }
        if (saleSiteDtoListElement.areaGoodsInfoSalePrice === undefined ||
          saleSiteDtoListElement.areaGoodsInfoSalePrice === null ||
          saleSiteDtoListElement.areaGoodsInfoSalePrice === 0
        ) {
          _self.$message({
            message: `第${i + 1}投放站点销售单价不能为空`,
            type: 'warning'
          })
          return false
        }
        // if (saleSiteDtoListElement.areaGoodsInfoPriceLabel === undefined ||
        //   saleSiteDtoListElement.areaGoodsInfoPriceLabel === null ||
        //   saleSiteDtoListElement.areaGoodsInfoPriceLabel === ''
        // ) {
        //   _self.$message({
        //     message: `第${i + 1}投放站点售价标签不能为空`,
        //     type: 'warning'
        //   })
        //   return false
        // }
      }
      return true
    },
    formValidate() {
      const _self = this
      const form = _self.form
      if (form.goodsInfo.goodsName === undefined ||
        form.goodsInfo.goodsName === null ||
        form.goodsInfo.goodsName === ''
      ) {
        _self.$message({
          message: '商品名称不能空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.goodsImg === undefined ||
        form.goodsInfo.goodsImg === null ||
        form.goodsInfo.goodsImg === ''
      ) {
        _self.$message({
          message: '商品主图不能为空',
          type: 'warning'
        })
        return false
      }
      if (_self.formFileList === undefined ||
        _self.formFileList === null ||
        _self.formFileList.length === 0
      ) {
        _self.$message({
          message: '商品图表不能为空',
          type: 'warning'
        })
        return false
      }
      if (_self.attributes.length > 0) {
        const length = _self.attributes.length
        for (let i = 0; i < length; i++) {
          const it = _self.attributes[i]

          if (it.key === '自定义') {
            if (it.value === undefined ||
              it.value === null ||
              it.value === ''
            ) {
              _self.$message({
                message: `商品${it.key}属性,属性描述不能为空`,
                type: 'warning'
              })
              return false
            }
            if (it.keyCustom === undefined ||
              it.keyCustom === null ||
              it.keyCustom === ''
            ) {
              _self.$message({
                message: `商品${it.key}属性,属性名不能为空`,
                type: 'warning'
              })
              return false
            }
          }

          if (it.value === undefined ||
            it.value === null ||
            it.value === ''
          ) {
            _self.$message({
              message: `商品${it.key}属性,属性描述不能为空`,
              type: 'warning'
            })
            return false
          }
        }
      }
      if (form.goodsInfo.stock === undefined ||
        form.goodsInfo.stock === null ||
        form.goodsInfo.stock === 0
      ) {
        _self.$message({
          message: '商品库存不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.specification === undefined ||
        form.goodsInfo.specification === null ||
        form.goodsInfo.specification === 0
      ) {
        _self.$message({
          message: '商品规格不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.categoryId === undefined ||
        form.goodsInfo.categoryId === null ||
        form.goodsInfo.categoryId === 0
      ) {
        _self.$message({
          message: '商品分类不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.costPrice === undefined ||
        form.goodsInfo.costPrice === null ||
        form.goodsInfo.costPrice === 0
      ) {
        _self.$message({
          message: '成本单价不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.priceUnit === undefined ||
        form.goodsInfo.priceUnit === null ||
        form.goodsInfo.priceUnit === ''
      ) {
        _self.$message({
          message: '单价单位不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.priceUnit === '自定义') {
        if (form.goodsInfo.priceUnitCustom === undefined ||
          form.goodsInfo.priceUnitCustom === null ||
          form.goodsInfo.priceUnitCustom === ''
        ) {
          _self.$message({
            message: '自定义单价单位不能为空',
            type: 'warning'
          })
          return false
        }
      }

      if (form.goodsInfo.salePrice === undefined ||
        form.goodsInfo.salePrice === null ||
        form.goodsInfo.salePrice === 0
      ) {
        _self.$message({
          message: '销售单价不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.forecastWeight === undefined ||
        form.goodsInfo.forecastWeight === null ||
        form.goodsInfo.forecastWeight === 0
      ) {
        _self.$message({
          message: '预估重量不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.sellUnit === undefined ||
        form.goodsInfo.sellUnit === null ||
        form.goodsInfo.sellUnit === ''
      ) {
        _self.$message({
          message: '售价单位不能为空',
          type: 'warning'
        })
        return false
      }
      if (form.goodsInfo.sellUnit === '自定义') {
        if (form.goodsInfo.sellUnitCustom === undefined ||
          form.goodsInfo.sellUnitCustom === null ||
          form.goodsInfo.sellUnitCustom === ''
        ) {
          _self.$message({
            message: '自定义售价单位不能为空',
            type: 'warning'
          })
          return false
        }
      }
      return true
    },
    /**
     * 添加商品时的下一步/上一步按钮点击
     */
    handleNext() {
      const _self = this
      if (!_self.formValidate()) {
        return false
      }
      if (_self.drawStatus === EDIT) {
        _self.$message.error('程序bug,找开发')
        return
      }
      _self.showContent = !_self.showContent
      // showContent:true -> 上一步
      // false 下一步 //站点
      if (!_self.showContent) {
        console.log(_self.form)
        const saleSiteDtoList = _self.form.saleSiteDtoList
        for (let i = 0; i < saleSiteDtoList.length; i++) {
          saleSiteDtoList[i].areaGoodsInfoCostPrice = Number(_self.form.goodsInfo.costPrice)
          saleSiteDtoList[i].areaGoodsInfoPriceLabel = _self.form.goodsInfo.priceLabel
          saleSiteDtoList[i].areaGoodsInfoSalePrice = Number(_self.form.goodsInfo.salePrice)
          saleSiteDtoList[i].areaGoodsInfoStock = Number(_self.form.goodsInfo.stock)
        }
      }
    },
    /**
     * 抽屉关闭回调
     */
    drawerClose() {
      const _self = this
      // 清空商品图片
      _self.formFileList = []
      // 清空商品视频
      _self.formFileVideoList = []
      _self.showContent = true
      _self.isRecommendIndex = false
      _self.isRecommendShoppingCart = false
      _self.attributes = [initAtt]
    },
    /**
     * 设为主图
     * @param file
     */
    handleMainPic(file) {
      const _self = this
      _self.form.goodsInfo.goodsImg = file.url
    },
    /**
     * 删除图
     * @param file
     */
    handlePicRemove(file) {
        debugger;
      const _self = this
      const fileList = _self.formFileList
      console.log(fileList, file)
      if (fileList !== null) {
        fileList.map((v, i) => {
          console.log(v.uid)
          if (v.uid === file.uid) {
            fileList.splice(i, 1)
          }
        })
      }
      //将file.url=https://xianqinrong.oss-cn-beijing.aliyuncs.com/fruit-admin/20221217/b5d3df917cf7cd4bc9b147ebf2a3a235.jpeg
      //这个里面的fruit-admin/20221217/b5d3df917cf7cd4bc9b147ebf2a3a235.jpeg作为fullname传到后台删除
       let res = deleteObject(file.url);
      console.log("deleteObject res=",res);
    },
    handlePictureCardPreview(file) {
      const _self = this
      _self.dialogImageUrl = file.url
      _self.dialogVisible = true
    },
    handleDownload(file) {
    },
    beforeMainPicUpload(file) {
      return true
    },
    handleMainPicUploadSuccess(response, file, fileList) {
      console.log('handleMainPicUploadSuccess')
      const _self = this
      _self.formFileList = fileList
    },
    /**
     *
     * @param file
     */
    handleMainPicUpload(file) {
      const _self = this
      const progress = event => {
        // 触发el-upload组件的onProgress方法
        console.log('progress event', event)
        const percent = event.loaded / event.total * 100
        file.onProgress({ percent }, file.file)
        if (percent >= 100) {
          file.onSuccess()
        }
      }
      const f = { res: file, file: file.file }
      upload(
        this, f, progress, _self.uploadPath
      ).then(res => {
        console.log('handleMainPicUpload')
        if (_self.formFileList !== null) {
          _self.formFileList.map((v, i) => {
            // 替换formFileList里的blob类型的url 为https类型url
            if (v.uid === file.file.uid) {
              v.url = res
            }
            if (i === 0 &&
              (
                _self.form.goodsInfo.goodsImg === '' ||
                _self.form.goodsInfo.goodsImg === null ||
                _self.form.goodsInfo.goodsImg === undefined
              )
            ) {
              _self.form.goodsInfo.goodsImg = v.url
            }
          })
        }
      }).catch(e => {
        console.error(e)
      })
    },
    /**
     * 视频上传
     * @param file
     */
    handleMainVideoUpload(file) {
      const _self = this
      const progress = event => {
        // 触发el-upload组件的onProgress方法
        const percent = event.loaded / event.total * 100
        file.onProgress({ percent }, file.file)
        if (percent >= 100) {
          file.onSuccess()
        }
      }
      const f = { res: file, file: file.file }
      upload(
        _self, f, progress, _self.uploadPath
      ).then(res => {
        if (_self.formFileVideoList !== null) {
          // 替换formFileVideoList里的blob类型的url 为https类型url
          _self.formFileVideoList.map((v, i) => {
            if (v.uid === file.uid) {
              v.url = res
            }
          })
        }
      }).catch(e => {
        console.error(e)
      })
    },
    beforeMainVideoUpload(file) {

    },
    /**
     * 商品详情
     * @param html
     */
    detailChangeHtml(html) {
     const _self = this
        //放到后端，更新商品详情的时候，判断之前和之后的图片对比。
     // let yhtm= _self.form.goodsInfo.goodsDetail;
     // console.log('yhtml=', yhtm);
     // //对比分析原html和现在html的img，如果现在里面没有img，则删除原来所有img的src属性对应的图片。
     //    //这样要求删除图片，必须全部删除。
     console.log('detailChangeHtml', html)
    },
    /**
     * 购买须知输入内容改变
     * @param html
     */
    instructionsChangeHtml(html) {
      console.log('instructionsChangeHtml', html)
    },
    /**
     * 添加销售站点
     */
    addSaleSite() {
      const _self = this
      _self.form.saleSiteDtoList.push(defaultForm.saleSiteDtoList[0])
    },
    /**
     *移出销售站点
     */
    delSaleSite(idx) {
      const _self = this
      _self.form.saleSiteDtoList.splice(idx, 1)
    },
    /**
     * 销售站点改变
     * @param val
     */
    cascaderSaleSiteChange(val) {
    },
    /**
     * 分类列表数值改变
     * @param val
     */
    cascaderGoodsCategoryChange(val) {
      const _self = this
      const length = val.length
      if (length > 0) {
        _self.form.goodsInfo.categoryId = val[length - 1]
      } else {
        _self.form.goodsInfo.categoryId = null
      }
    },
    /**
     * 请求接口首页分类
     */
    loadIndexList() {
      const _self = this
      crudCategory.indexList().then(res => {
        _self.indexList = res
      })
    },
    /**
     * 请求接口分类列表
     */
    loadNormalList() {
      const _self = this
      crudCategory.normalList().then(res => {
        _self.normalList = res
      })
    },
    /**
     * 请求接口供应商列表
     */
    loadSupplierList() {
      const _self = this

      crudSupplier.allList().then(res => {
        _self.supplierCode = res.content;
        console.log("here supplierCode= ",_self.supplierCode);
      })
    },
    /**
     * 是否推荐到首页checkbox选中状态改变事件
     * @param value 选中(true)/取消(false)
     */
    isRecommendIndexOnChange(value) {
      const _self = this
      if (!value) {
        _self.form.goodsInfo.indexCategoryId = ''
        _self.form.indexCategoryId = ''
      }
    },
    /**
     * 是否推荐到购物车checkbox选中状态改变事件
     * @param value 选中(true)/取消(false)
     */
    isRecommendShoppingCartOnChange(value) {
      const _self = this
      _self.form.goodsInfo.isRecommendShoppingCart = Number(value)
    },
    /**
     * 添加属性组件
     */
    addAttribute() {
      const _self = this
      let attrsLen = _self.attributes.length
      if (attrsLen >= _self.goodsAttrs.length) {
        attrsLen = _self.goodsAttrs.length - 1
      }
      const goodsAttr = _self.goodsAttrs[attrsLen]
      _self.attributes.push(
        { key: goodsAttr.value, value: '' }
      )
    },
    /**
     * 删除属性组件
     * @param idx
     */
    delAttribute(idx) {
      const _self = this
      _self.attributes.splice(idx, 1)
    },
    /**
     * 上架
     */
    handlePush(status) {
      const _self = this
      const msg = status === 1 ? '上架后，该商品会在全部投放的站点售卖上架，是否确定上架？' : '下架后，该商品会在全部投放的站点售卖下架，是否确定下架？'
      const title = status === 1 ? '上架' : '下架'
      _self.$confirm(msg, `确认${title} ?`)
        .then(r => {
          const promises = []
          const length = _self.crud.selections.length
          for (let i = 0; i < length; i++) {
            promises[i] = new Promise((resolve, reject) => {
              const it = _self.crud.selections[i]
              const tmp = _.cloneDeep(it)
              tmp.status = status
              crudGoodsInfo.edit({ goodsInfo: tmp })
                .then(r => {
                  it.status = status
                  resolve()
                })
                .catch(e => {
                  reject(e)
                })
            })
          }

          Promise.all(promises)
            .then(values => {
              _self.$message.success(`${title}${values.length}成功`)
            })
            .catch(e => {
              _self.$message.error(`上架失败${e}`)
            })
        })
        .catch(e => {
          console.log(e)
        })
    },
    /**
     * 下架
     */
    handlePull() {
      const _self = this
      _self.handlePush(2)
    },
    formatPriceLabel(salePrice, forecastWeight, value) {
      return `约${salePrice * forecastWeight}元/${value}`
    },
    sellUnitCustomInput(value) {
      const _self = this
      const form = _self.form
      form.goodsInfo.priceLabel = _self.formatPriceLabel(form.goodsInfo.salePrice, form.goodsInfo.forecastWeight, value)
    },
    /**
     * 售价单位改变
     */
    sellUnitChange(val) {
      console.log('sellUnitChange', val)
      const _self = this
      const form = _self.form
      if (val !== '自定义') {
        form.goodsInfo.priceLabel = _self.formatPriceLabel(form.goodsInfo.salePrice, form.goodsInfo.forecastWeight, val)
      }
    },

    /**
     * 单价单位改变
     */
    priceUnitChange(val) {
    },
    /**
     * 站点按钮点击
     * @param row
     */
    handleSaleSite(row) {
      console.log("****row=*********",row);
      const _self = this
      _self.dialogTableVisible = !_self.dialogTableVisible
      if (_self.dialogTableVisible) {
        _self.saleSite.page.goodsInfoCode = row.goodsInfoCode
        _self.saleSite.goodsInfo = row
        _self.saleSitePageChangeHandler(1)
      }
    },
    /**
     * 新增站点按钮点击
     */
    handleAddSaleSite() {
      const _self = this
      const cloneDeep = _.cloneDeep(defaultSaleSit)
      cloneDeep.edit_status = true
      _self.saleSite.data.push(cloneDeep)
    },
    /**
     * 中止站点按钮点击
     */
    handleStopSaleSite(row) {
      // stock 1投放中 2已中止
      const title = row.status === 1 ? '中止站点投放' : '投放站点'
      const msg = row.status === 1 ? '中止后，该站点将暂停售卖当前商品，是否确定中止投放？' : '投放后，会将该商品投放到对应站点售卖，是否确定投放？'
      const _self = this

      _self.$confirm(msg, `确认${title} ?`)
        .then(() => {
          const cloneDeep = _.cloneDeep(row)
          cloneDeep.cityCode = row.cityCodeArr[1]
          cloneDeep.status = cloneDeep.status === 1 ? 2 : 1
          _self.handleSaveSaleSite(cloneDeep).then(() => {
            _self.$message.success(`${title}成功`)
            row.edit_status = false
            row.status = cloneDeep.status
          })
        })
        .catch(e => {

        })
    },
    /**
     * 编辑站点按钮点击
     */
    handleEditSaleSite(scope) {
      console.log(scope)
      scope.row.edit_status = true
    },
    /**
     * 取消站点按钮点击
     */
    handleCancelSaleSite(scope) {
      const _self = this
      console.log(scope)
      const row = scope.row
      if (row.add_object) {
        _self.saleSite.data.splice(scope.$index, 1)
      } else {
        this.saleSitePageChangeHandler() // 取消编辑数据变为原来的
        row.edit_status = false
      }
    },
    /**
     * 保存站点按钮点击
     */
    handleSaveSaleSite(row) {
      return new Promise((resolve, reject) => {
        const _self = this
        const cloneDeep = _.cloneDeep(row)
        cloneDeep.cityCode = row.cityCodeArr[1]
        // cloneDeep.areaGoodsInfoCode = row.cityCode[1]
        // cloneDeep.areaGoodsInfoId = _self.saleSite.goodsInfo.goodsInfoId

        cloneDeep.goodsInfoCode = _self.saleSite.goodsInfo.goodsInfoCode

        delete cloneDeep.add_object
        delete cloneDeep.edit_status

        if (row.add_object) {
          cloneDeep.status = _self.saleSite.goodsInfo.status
          delete cloneDeep.areaGoodsInfoCode
          delete cloneDeep.areaGoodsInfoId
          cloneDeep.createTime = dayjs().format('YYYY-MM-DD HH:mm:ss').toString()
          crudAreaGoodsInfo
            .add(cloneDeep)
            .then(() => {
              _self.$message.success('添加成功')
              row.edit_status = false
              row.add_object = false
              resolve()
            })
            .catch((e) => {
              reject(e)
            })
        } else {
          crudAreaGoodsInfo
            .edit(cloneDeep)
            .then(() => {
              _self.$message.success('操作成功')
              row.edit_status = false
              resolve()
            })
            .catch((e) => {
              reject(e)
            })
        }
      })
    },
    /**
     * 投放站点点击
     */
    areaGoodsStatusChange() {
    },
    /**
     * 当前页改变
     * @param e
     */
    saleSitePageChangeHandler(e) {
      console.log(e)
      const _self = this
      _self.saleSite.page.page = (e - 1)
      _self.saleSiteRefresh()
    },
    saleSiteSizeChangeHandler(e) {
      const _self = this
      _self.saleSite.page.size = e
      _self.saleSite.page.page = 1
      _self.saleSiteRefresh()
    },
    /** 刷新
     * @returns {Promise<unknown>}
     */
    saleSiteRefresh() {
      const _self = this
      _self.saleSite.loading = true
      crudAreaGoodsInfo
        .get(_self.saleSite.page)
        .then(data => {
          _self.saleSite.page.total = data.totalElements
          _self.saleSite.data = []
          data.content.map(it => {
            Object.assign(it, { edit_status: false, add_object: false })
            // 这里就这样死了,你能怎么样.
            it.cityCode = parseInt(it.cityCode)
            it.cityCodeArr = [710000, parseInt(it.cityCode)]
            _self.saleSite.data.push(it)
          })
          setTimeout(() => {
            _self.saleSite.loading = false
          }, 100)
        })
        .catch(err => {
          console.log(err)
          _self.saleSite.loading = false
        })
    },
    forecastWeightChange(currentValue, oldValue) {
      const _self = this
      console.log('forecastWeightChange', _self.crud, currentValue, oldValue)
      const form = _self.form
      form.goodsInfo.forecastPrice = form.goodsInfo.salePrice * currentValue
      form.goodsInfo.priceLabel = _self.formatPriceLabel(form.goodsInfo.salePrice, currentValue, form.goodsInfo.sellUnit)
    },
    salePriceChange(currentValue, oldValue) {
      const _self = this
      console.log('salePriceChange', _self.crud, currentValue, oldValue)
      const form = _self.form
      form.goodsInfo.forecastPrice = currentValue * form.goodsInfo.forecastWeight
      form.goodsInfo.priceLabel = _self.formatPriceLabel(currentValue, form.goodsInfo.forecastWeight, form.goodsInfo.sellUnit)
    },
    queryTypeChange(value) {
      const _self = this
      _self.categoryTypeChange(value)
    },
    normalizer(node) {
      return {
        id: node.categoryId,
        label: node.name,
        children: node.children
      }
    },
    loadCategorys(form) {
      // if (action === LOAD_CHILDREN_OPTIONS) {
      //   // crudMenu.getMenusTree(1).then(res => {
      //   //   parentNode.children = res.map(function(obj) {
      //   //     if (!obj.leaf) {
      //   //       obj.children = null
      //   //     }
      //   //     return obj
      //   //   })
      //   //   setTimeout(() => {
      //   //     callback()
      //   //   }, 100)
      //   // })
      // }
      console.log('loadCategorys', form)
      this.categoryTypeChange(form.type)
    },
    categoryTypeChange(item) {
      console.log('item', item)
      const _self = this
      _self.query.categoryTemp = null

      function buildTree(res) {
        _self.categorys = []
        _self.categorys.push({
          categoryId: 0,
          name: '顶级分类',
          children: []

        })
        for (const index in res) {
          const node = res[index]
          _self.categorys[0].children.push(node)
        }
      }

      if (parseInt(_self.dict.category_type[0].value) === item) {
        crudCategory.normalList().then(res => {
          buildTree.call(_self, res)
        })
      } else if (parseInt(_self.dict.category_type[1].value) === item) {
        crudCategory.indexList().then(res => {
          buildTree.call(_self, res)
        })
      }
    }
  }

}
</script>

<style scoped lang="scss">
.el-input-number .el-input__inner {
  -webkit-appearance: none;
  padding-left: 50px;
  padding-right: 50px;
  text-align: left;
}

.el-card__body {
  padding: 20px;
  margin-left: 20px;
  margin-right: 20px;
  margin-bottom: 20px;
}

.el-dialog__body {
  width: 1200px;
}

::v-deep .vue-treeselect__control, ::v-deep .vue-treeselect__placeholder, ::v-deep .vue-treeselect__single-value {
  height: 30px;
  line-height: 30px;
  width: 150px;
  color: #606266;
  font-size: 14px;
}

.vue-treeselect {
  display: inline-block;
  position: relative;
  height: 20px;
  line-height: 1.15;
}

.vue-treeselect__menu-container {
  position: absolute;
  left: 0;
  width: 100%;
  overflow: visible;
  -webkit-transition: 0s;
  transition: 0s;
  -webkit-box-sizing: border-box;
  box-sizing: border-box;
  color: #606266 !important;
  font-size: 14px !important;
}

// 商品描述样式
.goods_des {
  display: flex;
  text-align: left;
  .goods_image {
    width: 100px;
    height: 100px;
    margin-right: 10px;
  }
  .goods_name {
    word-break:break-all
  }
}

/* 搜索部分样式 */
.search-data {
  .search-data-item {
      margin-right: 20px;
      float: left;
      margin-bottom: 20px;
      &.cp-item {
          display: flex;
          align-items: center;
          & > div:nth-of-type(1) ::v-deep input {
              border-top-right-radius: 0;
              border-bottom-right-radius: 0;
          }
          & > div:nth-of-type(2) ::v-deep input {
              // border-left: none;
              border-top-left-radius: 0;
              border-bottom-left-radius: 0;
          }
          .search-data-item-label {
              flex: 0 0 100px;
              width: 100px;
              height: 36px;
              line-height: 36px;
              text-align: center;
              font-size: 14px;
              color: #888;
              border: 1px solid #dcdfe6;
              border-right: none;
              border-top-left-radius: 4px;
              border-bottom-left-radius: 4px;
              box-sizing: border-box;
              cursor: default;
          }
      }
      .date-picker {
         border-top-left-radius: 0;
         border-bottom-left-radius: 0;
      }
      .select>>>.el-input__inner{
        border-top-right-radius: 0 ;
        border-bottom-right-radius: 0 ;
        border-right: 0;
      }
      .autoinput>>>.el-input__inner {
         border-top-left-radius: 0;
         border-bottom-left-radius: 0;
      }
  }
  & ::v-deep .el-input-group__append,
  & ::v-deep .el-input-group__prepend {
      background: transparent !important;
  }
}

// 范围选择样式调整
.double-input {
  & ::v-deep .el-input__inner {
    border-radius: 0;
  }
  & ::v-deep > div:nth-child(2) input {
    border-right: 0;
  }
  & ::v-deep > div:nth-child(4) input {
    border-left: 0;
    border-top-right-radius: 4px;
    border-bottom-right-radius: 4px;
  }
  .search-data-item-label:nth-child(3)  {
    border-radius: 0 !important;
    border-left: 0 !important;
  }
}
</style>
