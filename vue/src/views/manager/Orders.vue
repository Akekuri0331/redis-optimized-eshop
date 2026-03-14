<template>
  <div>
    <!-- 顶部搜索区 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-input
          v-model="data.orderNo"
          style="width: 300px; margin-right: 10px"
          placeholder="请输入订单编号查询"
          clearable
          @keyup.enter="load"
      ></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <!-- 表格数据区 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe :cell-style="{'backgroundColor': '#e8efff'}" default-expand-all style="width: 100%">

        <!-- 展开行：订单详情商品列表 -->
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 10px 30px">
              <el-table :data="props.row.orderDetailList" border>
                <el-table-column label="商品图片" prop="goodsImg" width="100" align="center">
                  <template #default="scope">
                    <img :src="scope.row.goodsImg" alt="" style="width: 50px; height: 50px; border-radius: 5px; object-fit: cover;">
                  </template>
                </el-table-column>
                <el-table-column label="商品名称" prop="goodsName" show-overflow-tooltip></el-table-column>
                <el-table-column label="商品单价" prop="goodsPrice" width="120" align="center"></el-table-column>
                <el-table-column label="数量" prop="num" width="100" align="center">
                  <template #default="scope">
                    X {{ scope.row.num }}
                  </template>
                </el-table-column>
                <el-table-column label="小计" width="150" align="center">
                  <template #default="scope">
                    <b style="color: red">{{ (scope.row.goodsPrice * scope.row.num).toFixed(2) }} 元</b>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <!-- 主表列 -->
        <el-table-column prop="orderNo" label="订单编号" width="200">
          <template #default="scope">
            <b style="color: #333">{{ scope.row.orderNo }}</b>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="总价格" width="100">
          <template #default="scope">
            <b style="color: red">{{ scope.row.total }}元</b>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="下单人" width="100"></el-table-column>
        <el-table-column prop="deliverType" label="配送类型" width="100"></el-table-column>

        <!-- 状态列 -->
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag type="danger" v-if="scope.row.status === '已取消'">已取消</el-tag>
            <el-tag type="danger" v-if="scope.row.status === '待配送'">待配送</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已配送'">已配送</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已出货'">已出货</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">已完成</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="time" label="下单时间" width="160"></el-table-column>

        <el-table-column prop="address" label="地址" show-overflow-tooltip></el-table-column>
        <el-table-column prop="deliver" label="配送信息" show-overflow-tooltip></el-table-column>

        <!-- 操作列 -->
        <el-table-column label="操作" align="center" width="180" fixed="right">
          <template #default="scope">
            <!-- 外送订单：直接点击配送 -->
            <el-button v-if="scope.row.deliverType === '配送' && scope.row.status === '待配送'" type="primary" size="small" @click="handleDeliver(scope.row)">已配送</el-button>
            <!-- 自提订单：直接点击出货 -->
            <el-button v-if="scope.row.deliverType === '自提' && scope.row.status === '待配送'" type="success" size="small" @click="out(scope.row)">出货</el-button>

            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页器 -->
    <div class="card">
      <el-pagination
          @current-change="load"
          @size-change="load"
          background
          layout="total, sizes, prev, pager, next"
          :page-sizes="[5, 10, 20, 50]"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
      />
    </div>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  orderNo: '',
  tableData: []
})

// 分页查询
const load = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}
load()

// 外送订单配送操作（去掉弹窗，改为直接确认）
const handleDeliver = (row) => {
  ElMessageBox.confirm('您确认已经配送了该订单吗?', '配送确认', { type: 'info' }).then(() => {
    const payload = JSON.parse(JSON.stringify(row))
    payload.status = '已配送'
    request.put('/orders/update', payload).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('已配送')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 自提订单出货操作
const out = (row) => {
  ElMessageBox.confirm('您确认该订单已出货吗?', '出货确认', { type: 'warning' }).then(() => {
    const payload = JSON.parse(JSON.stringify(row))
    payload.status = '已出货'
    request.put('/orders/update', payload).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 删除订单
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 搜索栏重置
const reset = () => {
  data.orderNo = ''
  data.pageNum = 1
  load()
}
</script>

<style scoped>
.el-tag {
  font-weight: bold;
}
.card {
  background: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
</style>