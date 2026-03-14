<template>
  <div class="front-container">
    <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px">我的充值记录（{{ data.total }}）</div>
    <div class="card" style="padding: 20px">
      <div style="margin-bottom: 20px; display: flex; align-items: center">
        <div style="flex: 1">
          <el-date-picker style="width: 300px; margin-right: 10px" v-model="data.time" type="date" placeholder="请输入日期查询" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
          <el-button type="primary" @click="load">查询</el-button>
          <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
        </div>

        <b style="margin-left: 20px; color: red">当前账户余额：{{ data.user.account }}元</b>
        <el-button @click="handleAdd" type="primary" style="margin-left: 20px">发起充值</el-button>
      </div>
      <div>
        <el-table :data="data.tableData" stripe>
          <el-table-column prop="money" label="充值金额">
            <template #default="scope">
              <b style="color: red">{{ scope.row.money }}元</b>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="支付方式"></el-table-column>
          <el-table-column prop="time" label="充值时间"></el-table-column>
        </el-table>
      </div>

      <div style="margin-top: 20px">
        <el-pagination @current-change="load" layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>

    <!-- 充值对话框优化 -->
    <el-dialog title="用户充值" width="400px" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="充值金额" prop="money">
          <el-input-number style="width: 100%" :min="1" v-model="data.form.money" />
        </el-form-item>
        <el-form-item label="支付方式" prop="type" style="margin-top: 25px">
          <!-- 采用垂直布局或增加水平间距 -->
          <el-radio-group v-model="data.form.type" class="payment-group">
            <el-radio value="微信支付" class="payment-item">
              <img class="payment-img" src="@/assets/imgs/WX.png" alt="微信支付">
            </el-radio>
            <el-radio value="支付宝" class="payment-item">
              <img class="payment-img" src="@/assets/imgs/ZFB.png" alt="支付宝">
            </el-radio>
          </el-radio-group>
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
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  time: null,
  rules: {
    money: [
      {required: true, message: '请输入金额', trigger: 'blur'}
    ],
    type: [
      {required: true, message: '请选择支付方式', trigger: 'change'}
    ]
  }
})

const loadAccount = () => {
  request.get('/user/selectById/' + data.user.id).then(res => {
    data.user.account = res.data.account
  })
}
loadAccount()

const load = () => {
  request.get('/recharge/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: data.user.id,
      time: data.time
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const handleAdd = () => {
  data.form = {money: 1, type: '微信支付'}
  data.formVisible = true
}

const add = () => {
  data.form.userId = data.user.id
  request.post('/recharge/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      loadAccount()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/recharge/update', data.form).then(res => {
    if (res.code === '200') {
      load()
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
      data.form.id ? update() : add()
    }
  })
}

const reset = () => {
  data.time = null
  load()
}
</script>

<style scoped>
/* 支付方式布局优化 */
.payment-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 15px; /* 纵向间距 */
}

.payment-item {
  height: auto !important;
  margin-right: 0 !important;
  display: flex;
  align-items: center;
}

.payment-img {
  width: 110px;
  height: 40px;
  margin-left: 10px;
  object-fit: contain;
  vertical-align: middle;
}

/* 覆盖 Element Plus 默认样式，确保对齐 */
:deep(.el-radio__label) {
  display: flex;
  align-items: center;
}
</style>