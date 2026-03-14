<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 40px">
      <div style="flex: 1">
        <el-carousel height="450px">
          <el-carousel-item v-for="item in data.carouselList" :key="item.id">
            <!-- 轮播图保持 cover，确保大图比例不失真 -->
            <img @click="router.push('/front/goodsDetail?id=' + item.goodsId)" :src="item.img" alt="" style="width: 100%; height: 100%; cursor: pointer; object-fit: cover;">
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 设置 height: 450px 使其与轮播图对齐 -->
      <div class="card" style="width: 260px; height: 450px; display: flex; flex-direction: column;">
        <div style="display: flex; align-items: center; padding-bottom: 10px; border-bottom: 1px solid red; margin: 0 15px; padding-top: 15px;">
          <img src="@/assets/imgs/8a7b5c82dd34fd2d.png" alt="" style="width: 25px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 2px">为您推荐</div>
        </div>
        <!-- 修改点：将 overflow: hidden 改为 auto，并添加自定义类名以便隐藏滚动条 -->
        <div class="recommend-list-container" style="padding: 15px; flex: 1; overflow-y: auto;">
          <div class="top-item" @click="router.push('/front/goodsDetail?id=' + item.id)" style="cursor: pointer; display: flex; grid-gap: 10px; margin-bottom: 15px" v-for="item in data.recommendGoods" :key="item.id">
            <!-- 保持 80x80 比例 -->
            <img style="width: 80px; height: 80px; object-fit: cover; border-radius: 4px;" :src="item.img" alt="">
            <div style="flex: 1">
              <div class="line2" style="margin-bottom: 5px; font-size: 14px;">{{ item.name }}</div>
              <div style="color: red"><span>￥</span><b>{{ item.price }}</b></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="card" style="padding: 20px">
      <div style="display: flex; align-items: flex-end; padding-bottom: 10px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/hot.png" alt="" style="width: 25px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 2px">热销商品</div>
        </div>
        <div @click="router.push('/front/goods')" style="cursor: pointer; font-size: 13px">查看更多</div>
      </div>
      <div style="margin-bottom: 40px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.hotGoods" :key="item.id">
            <!-- 修改点：将固定高度 350px 改为 auto 并添加 pb-10 确保底部间距 -->
            <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: auto; padding-bottom: 10px">
              <img :src="item.img" alt="" style="width: 100%; aspect-ratio: 1 / 1; border-radius: 5px 5px 0 0; object-fit: cover;">
              <div style="padding: 10px 5px">
                <div class="line1" style="font-size: 16px; margin-bottom: 8px">{{ item.name }}</div>
                <div>
                  <span style="color: red">￥</span><b style="color: red; font-size: 20px">{{ item.price }}</b>
                  <span style="margin-left: 10px; color: #666; font-size: 13px">销量：{{item.saleCount}}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>


      <div style="display: flex; align-items: flex-end; padding-bottom: 10px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/new.png" alt="" style="width: 25px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 2px">最新上架</div>
        </div>
        <div @click="router.push('/front/goods')" style="cursor: pointer; font-size: 13px">查看更多</div>
      </div>
      <div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.newGoods" :key="item.id">
            <!-- 修改点：同步将固定高度 350px 改为 auto -->
            <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: auto; padding-bottom: 10px">
              <img :src="item.img" alt="" style="width: 100%; aspect-ratio: 1 / 1; border-radius: 5px 5px 0 0; object-fit: cover;">
              <div style="padding: 10px 5px">
                <div class="line1" style="font-size: 16px; margin-bottom: 8px">{{ item.name }}</div>
                <div>
                  <span style="color: red">￥</span><b style="color: red; font-size: 20px">{{ item.price }}</b>
                  <span style="margin-left: 10px; color: #666; font-size: 13px">销量：{{item.saleCount}}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request"
import router from "@/router";

const data = reactive({
  carouselList: [],
  hotGoods: [],
  newGoods: [],
  recommendGoods: [],
})

request.get('/carousel/selectAll').then(res => {
  data.carouselList = res.data
})

request.get('/goods/selectAll', {
  params: {
    status: '上架'
  }
}).then(res => {
  data.hotGoods = res.data.sort((v1, v2) => v2.saleCount - v1.saleCount).splice(0, 4)
})

request.get('/goods/selectAll', {
  params: {
    status: '上架'
  }
}).then(res => {
  data.newGoods = res.data.splice(0, 4)
})

request.get('/goods/selectAll', {
  params: {
    status: '上架'
  }
}).then(res => {
  data.recommendGoods = res.data.filter(v => v.recommend === '是').splice(0, 4)
})
</script>

<style>
.item {
  cursor: pointer;
  border: 1px solid transparent; /* 预留边框位置，防止 hover 时抖动 */
  transition: all 0.3s;
}
.item:hover {
  border: 1px solid red;
}
.top-item:hover {
  color: red;
}
/* 隐藏推荐列表的滚动条，但保留滚动功能 */
.recommend-list-container::-webkit-scrollbar {
  display: none;
}
.recommend-list-container {
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */
}
/* 辅助类：超出两行显示省略号 */
.line2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
/* 辅助类：超出一行显示省略号 */
.line1 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>