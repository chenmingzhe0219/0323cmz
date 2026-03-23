<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch">
      <el-form-item label="胶囊标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button type="success" icon="el-icon-plus" size="mini" @click="handleAdd">投递胶囊</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="20">
      <el-col :span="6" v-for="item in capsuleList" :key="item.capsuleId" style="margin-bottom: 20px;">
        <el-card :body-style="{ padding: '20px' }" class="capsule-card">
          <div slot="header" class="clearfix">
            <span style="font-weight: bold">{{ item.title }}</span>
            <el-tag
              style="float: right"
              :type="isLocked(item.openTime) ? 'info' : 'success'"
              size="mini"
            >
              {{ isLocked(item.openTime) ? '锁定中' : '已解封' }}
            </el-tag>
          </div>
          <div class="card-body">
            <div class="info-item"><i class="el-icon-user"></i> 来自: {{ item.sender || '匿名人' }}</div>
            <div class="info-item"><i class="el-icon-time"></i> 解封: {{ item.openTime }}</div>
            <div class="btn-group">
              <el-button
                type="text"
                icon="el-icon-delete"
                style="color: #f56c6c"
                @click="handleDelete(item)"
              >删除</el-button>
              <el-button
                type="text"
                :icon="isLocked(item.openTime) ? 'el-icon-lock' : 'el-icon-view'"
                @click="handleView(item)"
              >
                {{ isLocked(item.openTime) ? '查看详情' : '阅读信件' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" :disabled="form.capsuleId != null" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            placeholder="写给未来的话..."
            :disabled="form.capsuleId != null && isLocked(form.openTime)"
          />
        </el-form-item>
        <el-form-item label="解封时间" prop="openTime" v-if="!form.capsuleId">
          <el-date-picker
            v-model="form.openTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择日期时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="阅后即焚" v-if="!form.capsuleId">
          <el-radio-group v-model="form.isBurn">
            <el-radio label="1">是</el-radio>
            <el-radio label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-if="!form.capsuleId">投 递</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCapsule, getCapsule, addCapsule, delCapsule } from "@/api/test/capsule.js";

export default {
  name: "Capsule",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 时光胶囊表格数据
      capsuleList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        title: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        title: [{ required: true, message: "标题不能为空", trigger: "blur" }],
        content: [{ required: true, message: "内容不能为空", trigger: "blur" }],
        openTime: [{ required: true, message: "解封时间不能为空", trigger: "change" }]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询时光胶囊列表 */
    getList() {
      this.loading = true;
      listCapsule(this.queryParams).then(response => {
        // 若依微服务版返回格式通常是 { code: 200, rows: [], total: 0 }
        this.capsuleList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        capsuleId: null,
        title: null,
        content: null,
        openTime: null,
        isBurn: "0"
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "投递新的时光胶囊";
    },
    /** 查看详情操作 */
    handleView(row) {
      getCapsule(row.capsuleId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "查看时光胶囊";

        // 如果这个胶囊是阅后即焚的，用户关掉弹窗后，列表上的状态应该立即更新
        if (this.form.isBurn === '1') {
          this.getList(); // 重新加载列表，你会发现这个卡片变色了或者状态变了
        }
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          addCapsule(this.form).then(response => {
            this.$modal.msgSuccess("投递成功");
            this.open = false;
            this.getList();
          });
        }
      });
    },
    /** 判断是否锁定逻辑 */
    isLocked(timeStr) {
      if (!timeStr) return false;
      return new Date(timeStr) > new Date();
    },
    handleDelete(row) {
      const capsuleId = row.capsuleId;
      const title = row.title;

      this.$confirm('是否确认删除标题为 "' + title + '" 的时光胶囊？', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        // 调用 API
        return delCapsule(capsuleId);
      }).then(() => {
        this.getList(); // 刷新列表
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {}); // 取消删除时不报错
    }
  }
};
</script>

<style scoped>
.capsule-card {
  height: 180px;
  border-radius: 10px;
  border: 1px solid #e6ebf5;
}
.info-item {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}
.btn-group {
  margin-top: 15px;
  text-align: right;
}
.card-body {
  padding-top: 10px;
}
</style>
