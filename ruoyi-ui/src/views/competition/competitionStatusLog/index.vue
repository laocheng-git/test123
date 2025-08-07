<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="赛事ID" prop="competitionId">
        <el-input
          v-model="queryParams.competitionId"
          placeholder="请输入赛事ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态ID" prop="statusId">
        <el-input
          v-model="queryParams.statusId"
          placeholder="请输入状态ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态名称" prop="statusName">
        <el-input
          v-model="queryParams.statusName"
          placeholder="请输入状态名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作人ID" prop="operateUserId">
        <el-input
          v-model="queryParams.operateUserId"
          placeholder="请输入操作人ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作人名称" prop="operateUserName">
        <el-input
          v-model="queryParams.operateUserName"
          placeholder="请输入操作人名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作时间" prop="operateTime">
        <el-date-picker clearable
          v-model="queryParams.operateTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择操作时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="审核结果" prop="auditResult">
        <el-input
          v-model="queryParams.auditResult"
          placeholder="请输入审核结果"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核意见" prop="auditOpinion">
        <el-input
          v-model="queryParams.auditOpinion"
          placeholder="请输入审核意见"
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
          v-hasPermi="['competition:competitionStatusLog:add']"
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
          v-hasPermi="['competition:competitionStatusLog:edit']"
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
          v-hasPermi="['competition:competitionStatusLog:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['competition:competitionStatusLog:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="competitionStatusLogList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="true"/>
      <el-table-column label="赛事ID" align="center" prop="competitionId" />
      <el-table-column label="状态ID" align="center" prop="statusId" />
      <el-table-column label="状态名称" align="center" prop="statusName" />
      <el-table-column label="操作人ID" align="center" prop="operateUserId" />
      <el-table-column label="操作人名称" align="center" prop="operateUserName" />
      <el-table-column label="操作时间" align="center" prop="operateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.operateTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核结果" align="center" prop="auditResult" />
      <el-table-column label="审核意见" align="center" prop="auditOpinion" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['competition:competitionStatusLog:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['competition:competitionStatusLog:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改赛事状态追踪对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="赛事ID" prop="competitionId">
          <el-input v-model="form.competitionId" placeholder="请输入赛事ID" />
        </el-form-item>
        <el-form-item label="状态ID" prop="statusId">
          <el-input v-model="form.statusId" placeholder="请输入状态ID" />
        </el-form-item>
        <el-form-item label="状态名称" prop="statusName">
          <el-input v-model="form.statusName" placeholder="请输入状态名称" />
        </el-form-item>
        <el-form-item label="操作人ID" prop="operateUserId">
          <el-input v-model="form.operateUserId" placeholder="请输入操作人ID" />
        </el-form-item>
        <el-form-item label="操作人名称" prop="operateUserName">
          <el-input v-model="form.operateUserName" placeholder="请输入操作人名称" />
        </el-form-item>
        <el-form-item label="操作时间" prop="operateTime">
          <el-date-picker clearable
            v-model="form.operateTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择操作时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审核结果" prop="auditResult">
          <el-input v-model="form.auditResult" placeholder="请输入审核结果" />
        </el-form-item>
        <el-form-item label="审核意见" prop="auditOpinion">
          <el-input v-model="form.auditOpinion" type="textarea" placeholder="请输入内容" />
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
  addCompetitionStatusLog,
  delCompetitionStatusLog,
  getCompetitionStatusLog,
  listCompetitionStatusLog,
  updateCompetitionStatusLog
} from "@/api/competition/competitionStatusLog";

export default {
  name: "CompetitionStatusLog",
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
      // 赛事状态追踪表格数据
      competitionStatusLogList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        competitionId: undefined,
        statusId: undefined,
        statusName: undefined,
        operateUserId: undefined,
        operateUserName: undefined,
        operateTime: undefined,
        auditResult: undefined,
        auditOpinion: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        id: [
          { required: true, message: "ID不能为空", trigger: "blur" }
        ],
        competitionId: [
          { required: true, message: "赛事ID不能为空", trigger: "blur" }
        ],
        statusId: [
          { required: true, message: "状态ID不能为空", trigger: "blur" }
        ],
        statusName: [
          { required: true, message: "状态名称不能为空", trigger: "blur" }
        ],
        operateUserId: [
          { required: true, message: "操作人ID不能为空", trigger: "blur" }
        ],
        operateUserName: [
          { required: true, message: "操作人名称不能为空", trigger: "blur" }
        ],
        operateTime: [
          { required: true, message: "操作时间不能为空", trigger: "blur" }
        ],
        auditResult: [
          { required: true, message: "审核结果不能为空", trigger: "blur" }
        ],
        auditOpinion: [
          { required: true, message: "审核意见不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询赛事状态追踪列表 */
    getList() {
      this.loading = true;
      listCompetitionStatusLog(this.queryParams).then(response => {
        this.competitionStatusLogList = response.rows;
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
        competitionId: undefined,
        statusId: undefined,
        statusName: undefined,
        operateUserId: undefined,
        operateUserName: undefined,
        operateTime: undefined,
        auditResult: undefined,
        auditOpinion: undefined,
        createBy: undefined,
        updateBy: undefined,
        createTime: undefined,
        updateTime: undefined,
        delFlag: undefined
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
      this.title = "添加赛事状态追踪";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getCompetitionStatusLog(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改赛事状态追踪";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateCompetitionStatusLog(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addCompetitionStatusLog(this.form).then(response => {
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
      this.$modal.confirm('是否确认删除赛事状态追踪编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delCompetitionStatusLog(ids);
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
      this.download('competition/competitionStatusLog/export', {
        ...this.queryParams
      }, `competitionStatusLog_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
