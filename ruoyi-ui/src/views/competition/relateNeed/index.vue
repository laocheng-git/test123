<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="需求名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入需求名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="所属领域" prop="belongField">
        <el-input
          v-model="queryParams.belongField"
          placeholder="请输入所属领域"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="技术分类" prop="technicalClass">
        <el-input
          v-model="queryParams.technicalClass"
          placeholder="请输入技术分类"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="关键词" prop="keyWords">
        <el-input
          v-model="queryParams.keyWords"
          placeholder="请输入关键词"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="思维导图" prop="mindFileUrl">
        <el-input
          v-model="queryParams.mindFileUrl"
          placeholder="请输入思维导图"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="需求文件" prop="files">
        <el-input
          v-model="queryParams.files"
          placeholder="请输入需求文件"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="需求描述" prop="needDesc">
        <el-input
          v-model="queryParams.needDesc"
          placeholder="请输入需求描述"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['competition:relateNeed:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['competition:relateNeed:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['competition:relateNeed:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['competition:relateNeed:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="relateNeedList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="true"/>
      <el-table-column label="需求名称" align="center" prop="name" />
      <el-table-column label="所属领域" align="center" prop="belongField" />
      <el-table-column label="技术分类" align="center" prop="technicalClass" />
      <el-table-column label="关键词" align="center" prop="keyWords" />
      <el-table-column label="思维导图" align="center" prop="mindFileUrl" />
      <el-table-column label="需求文件" align="center" prop="files" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="需求描述" align="center" prop="needDesc" />
<!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['competition:relateNeed:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['competition:relateNeed:remove']"
          >删除</el-button>
        </template>
      </el-table-column>-->
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改赛事关联需求对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="需求名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入需求名称" />
        </el-form-item>
        <el-form-item label="所属领域" prop="belongField">
          <el-input v-model="form.belongField" placeholder="请输入所属领域" />
        </el-form-item>
        <el-form-item label="技术分类" prop="technicalClass">
          <el-input v-model="form.technicalClass" placeholder="请输入技术分类" />
        </el-form-item>
        <el-form-item label="关键词" prop="keyWords">
          <el-input v-model="form.keyWords" placeholder="请输入关键词" />
        </el-form-item>
        <el-form-item label="思维导图" prop="mindFileUrl">
          <el-input v-model="form.mindFileUrl" placeholder="请输入思维导图" />
        </el-form-item>
        <el-form-item label="需求文件" prop="files">
          <el-input v-model="form.files" placeholder="请输入需求文件" />
        </el-form-item>
        <el-form-item label="需求描述" prop="needDesc">
          <el-input v-model="form.needDesc" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  addRelateNeed,
  delRelateNeed,
  getRelateNeed,
  listRelateNeed,
  updateRelateNeed
} from "@/api/competition/relateNeed";

export default {
  name: "RelateNeed",
  data() {
    return {
      // 按钮loading
      buttonLoading: false,
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 赛事关联需求表格数据
      relateNeedList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        belongField: undefined,
        technicalClass: undefined,
        keyWords: undefined,
        mindFileUrl: undefined,
        files: undefined,
        needDesc: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        id: [
          { required: true, message: "ID不能为空", trigger: "blur" }
        ],
        name: [
          { required: true, message: "需求名称不能为空", trigger: "blur" }
        ],
        belongField: [
          { required: true, message: "所属领域不能为空", trigger: "blur" }
        ],
        technicalClass: [
          { required: true, message: "技术分类不能为空", trigger: "blur" }
        ],
        keyWords: [
          { required: true, message: "关键词不能为空", trigger: "blur" }
        ],
        mindFileUrl: [
          { required: true, message: "思维导图不能为空", trigger: "blur" }
        ],
        files: [
          { required: true, message: "需求文件不能为空", trigger: "blur" }
        ],
        needDesc: [
          { required: true, message: "需求描述不能为空", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询赛事关联需求列表 */
    getList() {
      this.loading = true;
      listRelateNeed(this.queryParams).then(response => {
        this.relateNeedList = response.rows;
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
        id: undefined,
        name: undefined,
        belongField: undefined,
        technicalClass: undefined,
        keyWords: undefined,
        mindFileUrl: undefined,
        files: undefined,
        delFlag: undefined,
        createBy: undefined,
        updateBy: undefined,
        createTime: undefined,
        updateTime: undefined,
        needDesc: undefined
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加赛事关联需求";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getRelateNeed(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改赛事关联需求";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateRelateNeed(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addRelateNeed(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除赛事关联需求编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delRelateNeed(ids);
      }).then(() => {
        this.loading = false;
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      }).finally(() => {
        this.loading = false;
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('competition/relateNeed/export', {
        ...this.queryParams
      }, `relateNeed_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
