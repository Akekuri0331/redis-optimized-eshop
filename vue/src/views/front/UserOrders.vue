<template>
  <!-- 调整容器为响应式宽度，最大 1200px 并居中 -->
  <div class="front-container" style="width: 100%; max-width: 1200px; margin: 0 auto">
    <div style="margin-bottom: 20px; display: flex; gap: 10px">
      <el-input clearable @clear="load" v-model="data.orderNo" style="width: 300px; height: 40px" placeholder="请输入订单编号查询"></el-input>
      <el-input clearable @clear="load" v-model="data.goodsName" style="width: 300px; height: 40px" placeholder="请输入商品名称查询"></el-input>
      <el-button style="height: 40px" type="primary" @click="load">查 询</el-button>
    </div>

    <div class="card">
      <!-- 移除 table 的默认扩张，确保宽度自适应 -->
      <el-table :data="data.tableData" stripe :cell-style="{'backgroundColor': '#f8faff'}" default-expand-all style="width: 100%">
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 15px">
              <el-table :data="props.row.orderDetailList" border size="small">
                <el-table-column label="商品图片" prop="goodsImg" width="90">
                  <template #default="scope">
                    <img :src="scope.row.goodsImg" alt="" style="width: 50px; height: 50px; object-fit: cover; border-radius: 4px">
                  </template>
                </el-table-column>
                <el-table-column label="商品名称" prop="goodsName" show-overflow-tooltip></el-table-column>
                <el-table-column label="商品单价" prop="goodsPrice" width="100">
                  <template #default="scope">{{ scope.row.goodsPrice }} 元</template>
                </el-table-column>
                <el-table-column label="数量" prop="num" width="80">
                  <template #default="scope">x {{ scope.row.num }}</template>
                </el-table-column>
                <el-table-column label="小计" width="120">
                  <template #default="scope">
                    <b style="color: red">{{ (scope.row.goodsPrice * scope.row.num).toFixed(2) }} 元</b>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="scope">
                    <el-button size="small" @click="handleAddComment(scope.row)" type="success" v-if="props.row.status === '已完成'">评价</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="orderNo" label="订单编号" width="200">
          <template #default="scope">
            <span style="font-size: 13px; font-weight: bold; color: #333">{{ scope.row.orderNo }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="total" label="总价格" width="110">
          <template #default="scope">
            <b style="color: red">{{ scope.row.total }} 元</b>
          </template>
        </el-table-column>

        <el-table-column prop="deliverType" label="类型" width="90"></el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag type="danger" size="small" v-if="scope.row.status === '已取消'">已取消</el-tag>
            <el-tag type="danger" size="small" v-if="scope.row.status === '待配送'">待配送</el-tag>
            <el-tag type="primary" size="small" v-if="scope.row.status === '已配送'">已配送</el-tag>
            <el-tag type="primary" size="small" v-if="scope.row.status === '已出货'">已出货</el-tag>
            <el-tag type="success" size="small" v-if="scope.row.status === '已完成'">已完成</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="time" label="下单时间" width="160"></el-table-column>

        <!-- 使用 show-overflow-tooltip 解决长文本挤占空间的问题 -->
        <el-table-column prop="address" label="收货地址" min-width="150" show-overflow-tooltip></el-table-column>

        <el-table-column prop="deliver" label="配送信息" min-width="150" show-overflow-tooltip></el-table-column>

        <el-table-column label="操作" align="center" width="110" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="cancel(scope.row)" type="danger" v-if="scope.row.status === '待配送'">取消</el-button>
            <el-button size="small" @click="done(scope.row)" type="primary" v-else-if="scope.row.status === '已配送'">收货</el-button>
            <el-button size="small" @click="done(scope.row)" type="primary" v-else-if="scope.row.status === '已出货'">收货</el-button>
            <div v-else>订单已完成</div>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; padding: 10px">
        <el-pagination @current-change="load" layout="total, prev, pager, next" v-model:page-size="data.pageSize"
                       v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>

    <!-- 评价弹窗部分保持不变 -->
    <el-dialog title="评价信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px"
               style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="评分" prop="score">
          <el-rate show-score allow-half v-model="data.form.score"></el-rate>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="3" v-model="data.form.content" autocomplete="off"
                    placeholder="请输入评价内容"/>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 5, // 稍微增加每页条数
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  orderNo: null,
  goodsName: null,
  rules: {
    score: [{required: true, message: '请输入评分', trigger: 'change'}],
    content: [{required: true, message: '请输入内容', trigger: 'blur'}],
  }
})

const load = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo,
      goodsName: data.goodsName,
      userId: data.user.id
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const cancel = (row) => {
  ElMessageBox.confirm('您确认取消订单吗?', '二次确认', {type: 'warning'}).then(res => {
    data.form = JSON.parse(JSON.stringify(row)) // 深拷贝防止直接修改表格显示
    data.form.status = '已取消'
    updateOrder()
  }).catch(() => {
  })
}

const done = (row) => {
  ElMessageBox.confirm('您确认订单货物已经收到了吗?', '二次确认', {type: 'warning'}).then(res => {
    data.form = JSON.parse(JSON.stringify(row))
    data.form.status = '已完成'
    updateOrder()
  }).catch(() => {
  })
}

const updateOrder = () => {
  request.put('/orders/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleAddComment = (row) => {
  request.get('/comment/selectAll', {
    params: {orderId: row.orderId, goodsId: row.goodsId}
  }).then(res => {
    data.form = res.data?.length > 0 ? res.data[0] : {orderId: row.orderId, goodsId: row.goodsId, userId: data.user.id}
    data.formVisible = true
  })
}

const addComment = () => {
  request.post('/comment/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const updateComment = () => {
  request.put('/comment/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? updateComment() : addComment()
    }
  })
}
</script>

<style scoped>
.el-tag {
  font-weight: bold;
}

.card {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}
</style>