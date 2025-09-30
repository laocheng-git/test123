package com.ruoyi.competition.controller.api;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.enums.CollectTypeEnum;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.facade.CompetitionFacadeService;
import com.ruoyi.competition.repository.RemindMessageRepository;
import com.ruoyi.system.repository.SysUserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhangyd
 */
@Tag(name = "用户端接口————用户Controller", description = "用户端接口————用户")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
public class ApiUserController extends BaseController {

    private final SysUserRepository userRepository;
    private final CompetitionFacadeService competitionFacadeService;
    private final RemindMessageRepository remindMessageRepository;

    private final ApplicationEventPublisher eventPublisher;

    /**
     * 用户中心详情
     * @param userId
     * @return
     */
    @GetMapping("/{userId}")
    public R<BizSysUserVo> getUserInfo(@PathVariable Long userId) {
        SysUser sysUser = userRepository.selectById(userId);
        if (sysUser == null) {
            return R.fail("用户不存在");
        }
        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);
        return R.ok(sysUserVo);
    }

    /**
     * 通过账户查找用户信息
     */
    @GetMapping("/getUserByAccount")
    public R<BizSysUserVo> getUserByAccount(@RequestParam String account) {
        // 包含自己
        boolean containSelfFlag = false;
        return R.ok(userRepository.getBizSysUserVoByAccount(account, containSelfFlag));
    }


    /**
     * 用户信息编辑
     * @param apiUserEditBo
     * @return
     */
    @PostMapping("/editUser")
    public R<Void> editUser(@RequestBody ApiUserReqBo.ApiUserEditBo apiUserEditBo) {
        SysUser sysUser = userRepository.selectById(apiUserEditBo.getUserId());
        if (sysUser == null) {
            return R.fail("用户不存在");
        }

        sysUser.setTechnicalAdvantage(apiUserEditBo.getTechnicalAdvantage());
        sysUser.setFieldAdvantage(apiUserEditBo.getFieldAdvantage());
        return toAjax(userRepository.updateById(sysUser));
    }


    /**
     * 相关赛事列表
     */
    @GetMapping("/relatedCompetitionList")
    public R<List<BizCompetitionInfoVo>> relatedCompetitionList() {
        eventPublisher.publishEvent(new SynStatusEvent(this,null));
        return R.ok(competitionFacadeService.relatedCompetitionList());
    }


    /**
     * 团队提交模型
     * @param bo
     * @return
     */
    @PostMapping("/submitTeamModel")
    public R<Void> submitTeamModel(@Validated @RequestBody ApiUserReqBo.SubmitTeamModelBo bo) throws Exception {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getCompetitionId()));
        return toAjax(competitionFacadeService.submitTeamModel(bo));
    }

    /**
     * 个人提交模型
     * @param bo
     * @return
     */
    @PostMapping("/submitPersonalModel")
    public R<Void> submitPersonalModel(@Validated @RequestBody ApiUserReqBo.SubmitPersonalModelBo bo) throws Exception {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getCompetitionId()));
        return toAjax(competitionFacadeService.submitPersonalModel(bo));
    }

    /**
     * 查询模型成绩
     * @param bo
     * @return
     */
    @PostMapping("/queryScoreList")
    public TableDataInfo<BizCompetitionModelVo> queryPageList(@RequestBody ApiUserReqBo.ScoreBo bo, PageQuery pageQuery) {
        BizCompetitionModelBo modelBo = new BizCompetitionModelBo();
        modelBo.setCompetitionId(bo.getCompetitionId());
        return competitionFacadeService.queryModelPageList(modelBo, pageQuery);
    }

    // todo:在线开发


    // todo:下载赛事资料


    /**
     * 赛事收藏列表
     * @return
     */
    @GetMapping("/myCollectCompetitionList")
    public R<List<BizCompetitionInfoVo>> myCollectCompetitionList() {
        return R.ok(competitionFacadeService.myCollectCompetitionList(CollectTypeEnum.COMPETITION.getCode()));
    }

    /**
     * 评论收藏列表
     * @return
     */
    @GetMapping("/myCollectCommentList")
    public R<List<BizEcoCommunityVo>> myCollectCommentList() {
        return R.ok(competitionFacadeService.myCollectCommentList(CollectTypeEnum.COMMENT.getCode()));
    }

    // 评论详情

    /**
     * 获取消息列表 readFlag 0未读， 已读1
     */
    @GetMapping("/messageList/{readFlag}")
    public R<TableDataInfo<BizRemindMessageVo>> messageList(@PathVariable Long readFlag, PageQuery pageQuery) {
        return R.ok(remindMessageRepository.myMessageList(readFlag, pageQuery));
    }

    /**
     * 获取我的所有消息
     * @param pageQuery
     * @return
     */
    @GetMapping("/myMessage")
    public TableDataInfo<BizRemindMessageVo> myMessageList(PageQuery pageQuery) {
        return remindMessageRepository.myMessageList(null, pageQuery);
    }

    /**
     * 修改消息为已读
     */
    @PostMapping("/messageList/read")
    public R<Void> readMsg(@RequestParam Long id) {
        return toAjax(remindMessageRepository.readMsg(id));
    }

    /**
     * 全部已读
     */
    @PostMapping("/readAllMsg")
    public R<Void> readAllMsg() {
        return toAjax(remindMessageRepository.readAllMsg());
    }
}
