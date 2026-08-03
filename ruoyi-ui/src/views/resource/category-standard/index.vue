<template>
  <div class="category-standard-page">
    <section class="page-head">
      <div>
        <h2>资源分类标准管理</h2>
        <p>统一维护平台资源的专业、场景和类别，下游数据集、模型和试验场页面按同一标准引用。</p>
      </div>
    </section>

    <section class="table-card">
      <el-tabs v-model="activeType" @tab-click="loadList">
        <el-tab-pane
          v-for="item in typeOptions"
          :key="item.value"
          :label="item.label"
          :name="item.value"
        />
      </el-tabs>

      <div class="table-toolbar">
        <el-button type="primary" icon="el-icon-plus" size="small" @click="openAddDialog">
          新增{{ activeTypeName }}
        </el-button>
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="small"
          plain
          :disabled="!selectedRows.length"
          :loading="deleting"
          @click="removeSelected"
        >
          批量删除
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="standardList"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="名称" prop="categoryName" min-width="180" />
        <el-table-column label="编码" prop="categoryCode" min-width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-edit" @click="openEditDialog(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="420px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="名称" prop="categoryName">
          <el-input v-model.trim="form.categoryName" maxlength="64" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="编码" prop="categoryCode">
          <el-input v-model.trim="form.categoryCode" maxlength="64" placeholder="请输入编码" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="saving" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  addCategoryStandard,
  delCategoryStandard,
  listCategoryStandard,
  updateCategoryStandard
} from '@/api/resource/categoryStandard'

export default {
  name: 'ResourceCategoryStandard',
  data() {
    return {
      loading: false,
      saving: false,
      deleting: false,
      activeType: 'SPECIALTY',
      typeOptions: [
        { label: '专业', value: 'SPECIALTY' },
        { label: '场景', value: 'SCENE' },
        { label: '类别', value: 'CATEGORY' }
      ],
      standardList: [],
      selectedRows: [],
      dialogVisible: false,
      form: {
        id: null,
        categoryType: 'SPECIALTY',
        categoryName: '',
        categoryCode: ''
      },
      rules: {
        categoryName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        categoryCode: [{ required: true, message: '请输入编码', trigger: 'blur' }]
      }
    }
  },
  computed: {
    activeTypeName() {
      const option = this.typeOptions.find(item => item.value === this.activeType)
      return option ? option.label : ''
    },
    dialogTitle() {
      return (this.form.id ? '编辑' : '新增') + this.activeTypeName
    }
  },
  created() {
    this.loadList()
  },
  methods: {
    loadList() {
      this.loading = true
      this.selectedRows = []
      listCategoryStandard({ categoryType: this.activeType }).then(res => {
        this.standardList = res.data || []
      }).finally(() => {
        this.loading = false
      })
    },
    openAddDialog() {
      this.form = { id: null, categoryType: this.activeType, categoryName: '', categoryCode: '' }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.form && this.$refs.form.clearValidate())
    },
    openEditDialog(row) {
      this.form = {
        id: row.id,
        categoryType: this.activeType,
        categoryName: row.categoryName,
        categoryCode: row.categoryCode
      }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.form && this.$refs.form.clearValidate())
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.saving = true
        const request = this.form.id ? updateCategoryStandard : addCategoryStandard
        request({ ...this.form, categoryType: this.activeType }).then(() => {
          this.$message.success(this.form.id ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadList()
        }).finally(() => {
          this.saving = false
        })
      })
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection
    },
    removeSelected() {
      if (!this.selectedRows.length) {
        return
      }
      const count = this.selectedRows.length
      this.$confirm('确认删除当前' + this.activeTypeName + '下选中的 ' + count + ' 条分类标准吗？', '批量删除分类标准', {
        type: 'warning'
      }).then(() => {
        this.deleting = true
        return Promise.all(this.selectedRows.map(row => delCategoryStandard(row.id, this.activeType)))
      })
        .then(() => {
          this.$message.success('批量删除成功')
          this.loadList()
        }).catch(() => {}).finally(() => {
          this.deleting = false
        })
    }
  }
}
</script>

<style scoped>
.category-standard-page {
  min-height: calc(100vh - 84px);
  padding: 24px;
  box-sizing: border-box;
  background: #f4f7fb;
}
.page-head,
.table-card {
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 22px;
}
.page-head h2 {
  margin: 0 0 6px;
  color: #1f2a44;
  font-size: 22px;
}
.page-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
}
.table-card {
  margin-top: 16px;
  padding: 18px;
}
.table-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 14px;
}
</style>
