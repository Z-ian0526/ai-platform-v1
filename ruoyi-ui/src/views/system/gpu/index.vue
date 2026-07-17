<template>
  <div class="gpu-page">
    <section v-if="fromModelDeploy" class="return-strip">
      <div>
        <strong>模型部署 GPU 配置</strong>
        <span>检测或调整完成后，可返回上传窗口继续选择 GPU。</span>
      </div>
      <el-button type="primary" icon="el-icon-back" size="small" @click="returnToModelDeploy">
        返回模型部署
      </el-button>
    </section>

    <section class="page-head">
      <div class="page-head-main">
        <div>
          <div class="eyebrow">系统资源</div>
          <h2>GPU 资源管理</h2>
          <p>系统自动识别本机 GPU，用户只需要配置显示编号、启用状态和备注。</p>
        </div>
        <div class="head-actions">
          <el-button
            type="primary"
            icon="el-icon-cpu"
            :loading="detectLoading"
            @click="handleDetect"
            v-hasPermi="['system:gpu:add']"
          >
            检测并导入本机 GPU
          </el-button>
          <el-button
            icon="el-icon-plus"
            @click="handleAdd"
            v-hasPermi="['system:gpu:add']"
          >
            手动登记
          </el-button>
        </div>
      </div>

      <div class="summary-grid">
        <div class="summary-item">
          <span>GPU 总数</span>
          <strong>{{ totalGpuCount }}</strong>
        </div>
        <div class="summary-item">
          <span>已启用</span>
          <strong>{{ enabledGpuCount }}</strong>
        </div>
        <div class="summary-item">
          <span>已停用</span>
          <strong>{{ disabledGpuCount }}</strong>
        </div>
      </div>

      <div class="page-tools">
        <el-form :model="queryParams" ref="queryForm" size="small" inline class="query-form" @submit.native.prevent>
          <el-form-item label="显示编号" prop="gpuNo">
            <el-input
              v-model="queryParams.gpuNo"
              clearable
              prefix-icon="el-icon-search"
              placeholder="例如 1、2、9"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="GPU型号" prop="gpuModel">
            <el-input
              v-model="queryParams.gpuModel"
              clearable
              placeholder="例如 RTX 4090"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" clearable placeholder="全部状态">
              <el-option
                v-for="dict in dict.type.sys_normal_disable"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="handleQuery">查询</el-button>
            <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </section>

    <section class="table-card">
      <div class="table-head">
        <div>
          <h3>可部署 GPU</h3>
          <p>模型部署页只展示已启用 GPU；Docker 设备编号由系统内部用于容器绑定。</p>
        </div>
        <div class="table-actions">
          <el-button
            icon="el-icon-edit"
            size="small"
            :disabled="single"
            @click="handleUpdate"
            v-hasPermi="['system:gpu:edit']"
          >
            修改
          </el-button>
          <el-button
            icon="el-icon-delete"
            size="small"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['system:gpu:remove']"
          >
            删除
          </el-button>
        </div>
      </div>

      <el-alert
        v-if="loadError"
        :title="loadError"
        type="error"
        show-icon
        :closable="false"
        class="resource-alert"
      />

      <el-table
        v-loading="loading"
        :data="gpuList"
        border
        class="resource-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="48" align="center" />
        <el-table-column label="显示编号" width="130">
          <template slot-scope="scope">
            <el-tag effect="plain">{{ scope.row.gpuNo }}号 GPU</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="实际 GPU" min-width="260" show-overflow-tooltip>
          <template slot-scope="scope">
            <div class="gpu-title">{{ scope.row.gpuModel }}</div>
            <div class="gpu-sub">{{ scope.row.gpuMemory || '未识别显存' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="系统设备" width="120">
          <template slot-scope="scope">
            <code>GPU {{ scope.row.dockerDeviceId }}</code>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110" align="center">
          <template slot-scope="scope">
            <dict-tag :options="dict.type.sys_normal_disable" :value="scope.row.status"/>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="180" show-overflow-tooltip />
        <el-table-column label="创建时间" width="170" align="center">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleUpdate(scope.row)"
              v-hasPermi="['system:gpu:edit']"
            >
              修改
            </el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              @click="handleDelete(scope.row)"
              v-hasPermi="['system:gpu:remove']"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template slot="empty">
          <div class="empty-state">
            <i class="el-icon-cpu"></i>
            <p>暂无 GPU 资源</p>
            <span>点击“检测并导入本机 GPU”，系统会自动生成显示编号。</span>
          </div>
        </template>
      </el-table>

      <pagination
        v-show="total>0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </section>

    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="显示编号" prop="gpuNo">
          <el-input v-model.trim="form.gpuNo" placeholder="用户看到的编号，例如 1、2、9" />
        </el-form-item>
        <el-form-item label="GPU型号" prop="gpuModel">
          <el-input v-model.trim="form.gpuModel" :disabled="!manualMode" placeholder="由系统检测，例如 NVIDIA GeForce RTX 4090" />
        </el-form-item>
        <el-form-item label="显存" prop="gpuMemory">
          <el-input v-model.trim="form.gpuMemory" :disabled="!manualMode" placeholder="由系统检测，例如 24G、80G" />
        </el-form-item>
        <el-form-item label="系统设备" prop="dockerDeviceId">
          <el-input v-model.trim="form.dockerDeviceId" :disabled="!manualMode" placeholder="自动检测生成，例如 0" />
          <div class="form-tip">
            这是容器绑定 GPU 的内部编号。正常情况下由系统检测生成，用户不需要手动维护。
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in dict.type.sys_normal_disable"
              :key="dict.value"
              :label="dict.value"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="可填写设备位置、用途或维护说明" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="cancel">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listGpu, getGpu, delGpu, addGpu, updateGpu, detectGpu } from '@/api/system/gpu'

export default {
  name: 'GpuResource',
  dicts: ['sys_normal_disable'],
  data() {
    return {
      loading: true,
      detectLoading: false,
      ids: [],
      single: true,
      multiple: true,
      total: 0,
      gpuList: [],
      title: '',
      open: false,
      manualMode: false,
      loadError: '',
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        gpuNo: undefined,
        gpuModel: undefined,
        status: undefined
      },
      form: {},
      rules: {
        gpuNo: [
          { required: true, message: '显示编号不能为空', trigger: 'blur' },
          { pattern: /^[0-9]+$/, message: '显示编号只能填写数字', trigger: 'blur' }
        ],
        gpuModel: [
          { required: true, message: 'GPU型号不能为空', trigger: 'blur' }
        ],
        dockerDeviceId: [
          { required: true, message: '系统设备编号不能为空', trigger: 'blur' },
          { pattern: /^[0-9]+$/, message: '系统设备编号只能填写数字', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    fromModelDeploy() {
      return this.$route.query.from === 'modelDeploy'
    },
    totalGpuCount() {
      return this.gpuList.length
    },
    enabledGpuCount() {
      return this.gpuList.filter(item => item.status === '0').length
    },
    disabledGpuCount() {
      return this.gpuList.filter(item => item.status === '1').length
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      this.loadError = ''
      listGpu(this.queryParams).then(response => {
        this.gpuList = response.rows || []
        this.total = response.total || 0
      }).catch(error => {
        this.gpuList = []
        this.total = 0
        this.loadError = (error && error.message) || 'GPU资源加载失败，请检查数据库权限或稍后重试'
      }).finally(() => {
        this.loading = false
      })
    },
    handleDetect() {
      this.detectLoading = true
      detectGpu().then(response => {
        this.gpuList = response.data || []
        this.total = this.gpuList.length
        this.$modal.msgSuccess('已检测并导入本机 GPU')
        this.getList()
      }).catch(error => {
        this.$modal.msgError((error && error.message) || 'GPU 自动检测失败')
      }).finally(() => {
        this.detectLoading = false
      })
    },
    returnToModelDeploy() {
      this.$router.push({ path: '/mining/model', query: { openUpload: '1' } })
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.manualMode = false
      this.form = {
        id: undefined,
        gpuNo: undefined,
        gpuModel: undefined,
        gpuMemory: undefined,
        dockerDeviceId: undefined,
        status: '0',
        remark: undefined
      }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.manualMode = true
      this.open = true
      this.title = '手动登记 GPU'
    },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getGpu(id).then(response => {
        this.form = response.data
        this.manualMode = false
        this.open = true
        this.title = '修改 GPU 显示信息'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        if (this.form.id !== undefined) {
          updateGpu(this.form).then(() => {
            this.$modal.msgSuccess('修改成功')
            this.open = false
            this.getList()
          })
        } else {
          addGpu(this.form).then(() => {
            this.$modal.msgSuccess('新增成功')
            this.open = false
            this.getList()
          })
        }
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除选中的 GPU 资源？').then(function() {
        return delGpu(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.gpu-page {
  min-height: calc(100vh - 84px);
  padding: 24px;
  box-sizing: border-box;
  background: #f4f7fb;
}
.return-strip,
.page-head,
.table-card {
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}
.return-strip {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 14px;
  padding: 12px 16px;
}
.return-strip strong {
  margin-right: 12px;
  color: #1f2a44;
}
.return-strip span {
  color: #667085;
  font-size: 13px;
}
.page-head {
  padding: 18px 22px 16px;
  background: linear-gradient(135deg, #fff 0%, #f7fbff 100%);
}
.page-head-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 18px;
}
.head-actions,
.table-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}
.eyebrow {
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 8px;
  background: rgba(15, 118, 110, .1);
  color: #0f766e;
  font-size: 12px;
  font-weight: 600;
}
.page-head h2,
.table-head h3 {
  margin: 12px 0 6px;
  color: #1f2a44;
  font-size: 22px;
  line-height: 1.35;
}
.table-head h3 {
  margin: 0 0 6px;
  font-size: 16px;
}
.page-head p,
.table-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 16px;
}
.summary-item {
  padding: 12px 14px;
  border: 1px solid #e7eaf3;
  border-radius: 6px;
  background: #fff;
}
.summary-item span {
  display: block;
  color: #8a93a5;
  font-size: 12px;
}
.summary-item strong {
  display: block;
  margin-top: 6px;
  color: #1f2a44;
  font-size: 22px;
}
.page-tools {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #e7eaf3;
}
.query-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px 8px;
  margin-bottom: 0;
}
.query-form ::v-deep .el-form-item {
  margin-right: 0;
  margin-bottom: 0;
}
.query-form ::v-deep .el-input,
.query-form ::v-deep .el-select {
  width: 220px;
}
.table-card {
  margin-top: 16px;
  padding: 18px;
}
.table-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 14px;
}
.resource-alert {
  margin-bottom: 12px;
}
.resource-table {
  width: 100%;
}
.gpu-title {
  color: #1f2a44;
  font-weight: 600;
}
.gpu-sub {
  margin-top: 3px;
  color: #8a93a5;
  font-size: 12px;
}
code {
  padding: 2px 6px;
  border-radius: 4px;
  color: #0f766e;
  background: rgba(15, 118, 110, .08);
}
.empty-state {
  padding: 36px 0;
  color: #8a93a5;
  text-align: center;
}
.empty-state i {
  font-size: 28px;
}
.empty-state p {
  margin: 8px 0 4px;
  color: #1f2a44;
  font-weight: 600;
}
.form-tip {
  color: #8a93a5;
  font-size: 12px;
  line-height: 1.6;
}
@media (max-width: 760px) {
  .gpu-page {
    padding: 16px;
  }
  .return-strip,
  .page-head-main,
  .table-head {
    align-items: flex-start;
    flex-direction: column;
  }
  .head-actions {
    justify-content: flex-start;
  }
  .summary-grid {
    grid-template-columns: 1fr;
  }
  .query-form,
  .query-form ::v-deep .el-form-item,
  .query-form ::v-deep .el-input,
  .query-form ::v-deep .el-select {
    width: 100%;
  }
}
</style>
