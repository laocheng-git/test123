<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="赛事名称" prop="competitionName">
        <el-input
          v-model="queryParams.competitionName"
          placeholder="请输入赛事名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事类型ID" prop="typeId">
        <el-input
          v-model="queryParams.typeId"
          placeholder="请输入赛事类型ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事类型名称" prop="typeName">
        <el-input
          v-model="queryParams.typeName"
          placeholder="请输入赛事类型名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="队伍人数单位" prop="teamUnit">
        <el-input
          v-model="queryParams.teamUnit"
          placeholder="请输入队伍人数单位"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="队伍人数" prop="teamNum">
        <el-input
          v-model="queryParams.teamNum"
          placeholder="请输入队伍人数"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="发布范围ID" prop="publishScopeId">
        <el-input
          v-model="queryParams.publishScopeId"
          placeholder="请输入发布范围ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="发布范围" prop="publishScopeName">
        <el-input
          v-model="queryParams.publishScopeName"
          placeholder="请输入发布范围"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事概要" prop="competitionSummary">
        <el-input
          v-model="queryParams.competitionSummary"
          placeholder="请输入赛事概要"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事规则" prop="rules">
        <el-input
          v-model="queryParams.rules"
          placeholder="请输入赛事规则"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事介绍" prop="eventIntroduction">
        <el-input
          v-model="queryParams.eventIntroduction"
          placeholder="请输入赛事介绍"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="评分标准" prop="scoringCriteria">
        <el-input
          v-model="queryParams.scoringCriteria"
          placeholder="请输入评分标准"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="报名开始时间" prop="registrationStartTime">
        <el-date-picker clearable
          v-model="queryParams.registrationStartTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择报名开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="报名结束时间" prop="registrationEndTime">
        <el-date-picker clearable
          v-model="queryParams.registrationEndTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择报名结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="作品提交开始时间" prop="submitStartTime">
        <el-date-picker clearable
          v-model="queryParams.submitStartTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择作品提交开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="作品提交结束时间" prop="submitEndTime">
        <el-date-picker clearable
          v-model="queryParams.submitEndTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择作品提交结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="结果公示开始时间" prop="publishResultStartTime">
        <el-date-picker clearable
          v-model="queryParams.publishResultStartTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择结果公示开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="结果公示结束时间" prop="publishResultEndTime">
        <el-date-picker clearable
          v-model="queryParams.publishResultEndTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择结果公示结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="赛事封面" prop="coverOssUrl">
        <el-input
          v-model="queryParams.coverOssUrl"
          placeholder="请输入赛事封面"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赛事资料" prop="dataOssUrl">
        <el-input
          v-model="queryParams.dataOssUrl"
          placeholder="请输入赛事资料"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="数据集" prop="datasetOssUrl">
        <el-input
          v-model="queryParams.datasetOssUrl"
          placeholder="请输入数据集"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="是否提交源码 0不提交 1需要提交" prop="submitSourceCode">
        <el-input
          v-model="queryParams.submitSourceCode"
          placeholder="请输入是否提交源码 0不提交 1需要提交"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="源码提交说明" prop="sourceCodeSubmissionInstructions">
        <el-input
          v-model="queryParams.sourceCodeSubmissionInstructions"
          placeholder="请输入源码提交说明"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="是否提交参赛信息 0不提交 1需要提交" prop="submitCompetitionInformation">
        <el-input
          v-model="queryParams.submitCompetitionInformation"
          placeholder="请输入是否提交参赛信息 0不提交 1需要提交"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="参赛信息提交说明" prop="submitCompetitionInformationInstructions">
        <el-input
          v-model="queryParams.submitCompetitionInformationInstructions"
          placeholder="请输入参赛信息提交说明"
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
          v-hasPermi="['competition:competitionInfo:add']"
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
          v-hasPermi="['competition:competitionInfo:edit']"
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
          v-hasPermi="['competition:competitionInfo:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['competition:competitionInfo:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="competitionInfoList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键" align="center" prop="id" v-if="true"/>
      <el-table-column label="赛事名称" align="center" prop="competitionName" />
      <el-table-column label="赛事类型ID" align="center" prop="typeId" />
      <el-table-column label="赛事类型名称" align="center" prop="typeName" />
      <el-table-column label="队伍人数单位" align="center" prop="teamUnit" />
      <el-table-column label="队伍人数" align="center" prop="teamNum" />
      <el-table-column label="发布范围ID" align="center" prop="publishScopeId" />
      <el-table-column label="发布范围" align="center" prop="publishScopeName" />
      <el-table-column label="赛事概要" align="center" prop="competitionSummary" />
      <el-table-column label="赛事规则" align="center" prop="rules" />
      <el-table-column label="赛事介绍" align="center" prop="eventIntroduction" />
      <el-table-column label="评分标准" align="center" prop="scoringCriteria" />
      <el-table-column label="报名开始时间" align="center" prop="registrationStartTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.registrationStartTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="报名结束时间" align="center" prop="registrationEndTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.registrationEndTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="作品提交开始时间" align="center" prop="submitStartTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.submitStartTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="作品提交结束时间" align="center" prop="submitEndTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.submitEndTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结果公示开始时间" align="center" prop="publishResultStartTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.publishResultStartTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结果公示结束时间" align="center" prop="publishResultEndTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.publishResultEndTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="赛事封面" align="center" prop="coverOssUrl" />
      <el-table-column label="赛事资料" align="center" prop="dataOssUrl" />
      <el-table-column label="数据集" align="center" prop="datasetOssUrl" />
      <el-table-column label="是否提交源码 0不提交 1需要提交" align="center" prop="submitSourceCode" />
      <el-table-column label="源码提交说明" align="center" prop="sourceCodeSubmissionInstructions" />
      <el-table-column label="是否提交参赛信息 0不提交 1需要提交" align="center" prop="submitCompetitionInformation" />
      <el-table-column label="参赛信息提交说明" align="center" prop="submitCompetitionInformationInstructions" />
      <el-table-column label="状态" align="center" prop="status" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['competition:competitionInfo:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['competition:competitionInfo:remove']"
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

    <!-- 添加或修改赛事信息对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="赛事名称" prop="competitionName">
          <el-input v-model="form.competitionName" placeholder="请输入赛事名称" />
        </el-form-item>
        <el-form-item label="赛事类型ID" prop="typeId">
          <el-input v-model="form.typeId" placeholder="请输入赛事类型ID" />
        </el-form-item>
        <el-form-item label="赛事类型名称" prop="typeName">
          <el-input v-model="form.typeName" placeholder="请输入赛事类型名称" />
        </el-form-item>
        <el-form-item label="队伍人数单位" prop="teamUnit">
          <el-input v-model="form.teamUnit" placeholder="请输入队伍人数单位" />
        </el-form-item>
        <el-form-item label="队伍人数" prop="teamNum">
          <el-input v-model="form.teamNum" placeholder="请输入队伍人数" />
        </el-form-item>
        <el-form-item label="发布范围ID" prop="publishScopeId">
          <el-input v-model="form.publishScopeId" placeholder="请输入发布范围ID" />
        </el-form-item>
        <el-form-item label="发布范围" prop="publishScopeName">
          <el-input v-model="form.publishScopeName" placeholder="请输入发布范围" />
        </el-form-item>
        <el-form-item label="赛事概要" prop="competitionSummary">
          <el-input v-model="form.competitionSummary" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="赛事规则" prop="rules">
          <el-input v-model="form.rules" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="赛事介绍" prop="eventIntroduction">
          <el-input v-model="form.eventIntroduction" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="评分标准" prop="scoringCriteria">
          <el-input v-model="form.scoringCriteria" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="报名开始时间" prop="registrationStartTime">
          <el-date-picker clearable
            v-model="form.registrationStartTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择报名开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="报名结束时间" prop="registrationEndTime">
          <el-date-picker clearable
            v-model="form.registrationEndTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择报名结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="作品提交开始时间" prop="submitStartTime">
          <el-date-picker clearable
            v-model="form.submitStartTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择作品提交开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="作品提交结束时间" prop="submitEndTime">
          <el-date-picker clearable
            v-model="form.submitEndTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择作品提交结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结果公示开始时间" prop="publishResultStartTime">
          <el-date-picker clearable
            v-model="form.publishResultStartTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择结果公示开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结果公示结束时间" prop="publishResultEndTime">
          <el-date-picker clearable
            v-model="form.publishResultEndTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择结果公示结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="赛事封面" prop="coverOssUrl">
<!--          <el-input v-model="form.coverOssUrl" placeholder="请输入赛事封面" />-->
          <image-upload v-model="form.coverOssUrl" :limit="1"/>
        </el-form-item>
        <el-form-item label="赛事资料" prop="dataOssUrl">
          <el-input v-model="form.dataOssUrl" placeholder="请输入赛事资料" />
        </el-form-item>
        <el-form-item label="数据集" prop="datasetOssUrl">
          <el-input v-model="form.datasetOssUrl" placeholder="请输入数据集" />
        </el-form-item>
        <el-form-item label="是否提交源码 0不提交 1需要提交" prop="submitSourceCode">
          <el-input v-model="form.submitSourceCode" placeholder="请输入是否提交源码 0不提交 1需要提交" />
        </el-form-item>
        <el-form-item label="源码提交说明" prop="sourceCodeSubmissionInstructions">
          <el-input v-model="form.sourceCodeSubmissionInstructions" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="是否提交参赛信息 0不提交 1需要提交" prop="submitCompetitionInformation">
          <el-input v-model="form.submitCompetitionInformation" placeholder="请输入是否提交参赛信息 0不提交 1需要提交" />
        </el-form-item>
        <el-form-item label="参赛信息提交说明" prop="submitCompetitionInformationInstructions">
          <el-input v-model="form.submitCompetitionInformationInstructions" type="textarea" placeholder="请输入内容" />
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
import { listCompetitionInfo, getCompetitionInfo, delCompetitionInfo, addCompetitionInfo, updateCompetitionInfo } from "@/api/competition/competitionInfo";

export default {
  name: "CompetitionInfo",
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
      // 赛事信息表格数据
      competitionInfoList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        competitionName: undefined,
        typeId: undefined,
        typeName: undefined,
        teamUnit: undefined,
        teamNum: undefined,
        publishScopeId: undefined,
        publishScopeName: undefined,
        competitionSummary: undefined,
        rules: undefined,
        eventIntroduction: undefined,
        scoringCriteria: undefined,
        registrationStartTime: undefined,
        registrationEndTime: undefined,
        submitStartTime: undefined,
        submitEndTime: undefined,
        publishResultStartTime: undefined,
        publishResultEndTime: undefined,
        coverOssUrl: undefined,
        dataOssUrl: undefined,
        datasetOssUrl: undefined,
        submitSourceCode: undefined,
        sourceCodeSubmissionInstructions: undefined,
        submitCompetitionInformation: undefined,
        submitCompetitionInformationInstructions: undefined,
        status: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        id: [
          { required: true, message: "主键不能为空", trigger: "blur" }
        ],
        competitionName: [
          { required: true, message: "赛事名称不能为空", trigger: "blur" }
        ],
        typeId: [
          { required: true, message: "赛事类型ID不能为空", trigger: "blur" }
        ],
        typeName: [
          { required: true, message: "赛事类型名称不能为空", trigger: "blur" }
        ],
        teamUnit: [
          { required: true, message: "队伍人数单位不能为空", trigger: "blur" }
        ],
        teamNum: [
          { required: true, message: "队伍人数不能为空", trigger: "blur" }
        ],
        publishScopeId: [
          { required: true, message: "发布范围ID不能为空", trigger: "blur" }
        ],
        publishScopeName: [
          { required: true, message: "发布范围不能为空", trigger: "blur" }
        ],
        competitionSummary: [
          { required: true, message: "赛事概要不能为空", trigger: "blur" }
        ],
        rules: [
          { required: true, message: "赛事规则不能为空", trigger: "blur" }
        ],
        eventIntroduction: [
          { required: true, message: "赛事介绍不能为空", trigger: "blur" }
        ],
        scoringCriteria: [
          { required: true, message: "评分标准不能为空", trigger: "blur" }
        ],
        registrationStartTime: [
          { required: true, message: "报名开始时间不能为空", trigger: "blur" }
        ],
        registrationEndTime: [
          { required: true, message: "报名结束时间不能为空", trigger: "blur" }
        ],
        submitStartTime: [
          { required: true, message: "作品提交开始时间不能为空", trigger: "blur" }
        ],
        submitEndTime: [
          { required: true, message: "作品提交结束时间不能为空", trigger: "blur" }
        ],
        publishResultStartTime: [
          { required: true, message: "结果公示开始时间不能为空", trigger: "blur" }
        ],
        publishResultEndTime: [
          { required: true, message: "结果公示结束时间不能为空", trigger: "blur" }
        ],
        coverOssUrl: [
          { required: true, message: "赛事封面不能为空", trigger: "blur" }
        ],
        dataOssUrl: [
          { required: true, message: "赛事资料不能为空", trigger: "blur" }
        ],
        datasetOssUrl: [
          { required: true, message: "数据集不能为空", trigger: "blur" }
        ],
        submitSourceCode: [
          { required: true, message: "是否提交源码 0不提交 1需要提交不能为空", trigger: "blur" }
        ],
        sourceCodeSubmissionInstructions: [
          { required: true, message: "源码提交说明不能为空", trigger: "blur" }
        ],
        submitCompetitionInformation: [
          { required: true, message: "是否提交参赛信息 0不提交 1需要提交不能为空", trigger: "blur" }
        ],
        submitCompetitionInformationInstructions: [
          { required: true, message: "参赛信息提交说明不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "状态不能为空", trigger: "change" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询赛事信息列表 */
    getList() {
      this.loading = true;
      listCompetitionInfo(this.queryParams).then(response => {
        this.competitionInfoList = response.rows;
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
        competitionName: undefined,
        typeId: undefined,
        typeName: undefined,
        teamUnit: undefined,
        teamNum: undefined,
        publishScopeId: undefined,
        publishScopeName: undefined,
        competitionSummary: undefined,
        rules: undefined,
        eventIntroduction: undefined,
        scoringCriteria: undefined,
        registrationStartTime: undefined,
        registrationEndTime: undefined,
        submitStartTime: undefined,
        submitEndTime: undefined,
        publishResultStartTime: undefined,
        publishResultEndTime: undefined,
        coverOssUrl: undefined,
        dataOssUrl: undefined,
        datasetOssUrl: undefined,
        submitSourceCode: undefined,
        sourceCodeSubmissionInstructions: undefined,
        submitCompetitionInformation: undefined,
        submitCompetitionInformationInstructions: undefined,
        createBy: undefined,
        updateBy: undefined,
        createTime: undefined,
        updateTime: undefined,
        delFlag: undefined,
        status: undefined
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
      this.title = "添加赛事信息";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getCompetitionInfo(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改赛事信息";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateCompetitionInfo(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addCompetitionInfo(this.form).then(response => {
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
      this.$modal.confirm('是否确认删除赛事信息编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delCompetitionInfo(ids);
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
      this.download('competition/competitionInfo/export', {
        ...this.queryParams
      }, `competitionInfo_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
