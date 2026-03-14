<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 20px">
      <div style="flex: 1; display: flex; grid-gap: 20px; align-items: center">
        <div @click="loadByCategory(null)" :class="{'active': null === data.categoryId}" style="font-size: 16px;
        cursor: pointer; padding-bottom: 5px">全部</div>
        <div :class="{'active': item.id === data.categoryId}" @click="loadByCategory(item.id)" style="font-size: 16px;
        cursor: pointer; padding-bottom: 5px" v-for="item in data.categoryList" :key="item.id">{{ item.name }}
        </div>
      </div>
      <div>
        <el-input @keyup.enter="load" clearable @clear="load" style="height: 40px; width: 300px" v-model="data.name" placeholder="请输入商品名称搜索"></el-input>
        <el-button @click="load" type="primary" style="height: 40px; margin-left: 5px">搜 索</el-button>
      </div>
    </div>

    <div v-if="data.total > 0">
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id">
          <!-- 调整容器为 height: auto，防止高度过大 -->
          <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="card goods-item" style="width: 100%; border-radius: 5px; padding: 0; margin-bottom: 20px; height: auto; overflow: hidden">
            <!-- 统一图片比例为 1:1，添加 object-fit 防止变形 -->
            <img :src="item.img" alt="" style="width: 100%; aspect-ratio: 1 / 1; border-radius: 5px 5px 0 0; object-fit: cover;">
            <div style="padding: 10px 5px">
              <div class="line1" style="font-size: 18px; margin-bottom: 8px">{{ item.name }}</div>
              <div>
                <span style="color: red">￥</span><b style="color: red; font-size: 20px">{{ item.price }}</b>
                <span style="margin-left: 10px; color: #666; font-size: 14px">销量：{{item.saleCount}}件</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div v-if="data.total > 0">
        <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="load" />
      </div>
    </div>
    <div v-else style="padding: 50px; text-align: center; color: #666">暂无数据</div>
  </div>
</template>

<script setup>
import  {reactive} from "vue";
import router from "@/router";
import request from "@/utils/request";

const data = reactive({
  name: router.currentRoute.value.query.name,
  pageNum: 1,
  pageSize: 8,
  total: 0,
  tableData: [],
  categoryId: null,
  categoryList: []
})

const loadByCategory = (categoryId) => {
  data.categoryId = categoryId
  load()
}

const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      status: '上架',
      categoryId: data.categoryId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
    data.categoryList = res.data
  })
}
loadCategory()

const clearPathParam = () => {
  let url = location.href
  url = url.replace(/(\?|#)[^'"]*/, '');           //去除参数
  window.history.pushState({},0, url);
}
clearPathParam()
</script>

<style scoped>
.active {
  font-weight: bold;
  color: #58c199;
  border-bottom: 2px solid #58c199;
}
.goods-item {
  cursor: pointer;
  transition: all 0.3s ease; /* 稍微缩短时间，让反馈更干脆 */
  border: 1px solid transparent;
}
.goods-item:hover {
  transform: translateY(-5px); /* 改为上浮效果，通常比单纯放大更适合列表页 */
  border: 1px solid #58c199;
}
/* 辅助类：超出一行显示省略号 */
.line1 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>