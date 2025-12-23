package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamUpdateBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamVo;
import com.ruoyi.competition.facade.CompetitionFacadeService;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhangyd
 */
@Tag(name = "用户端接口————队伍Controller", description = "用户端接口————队伍")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/team")
public class ApiTeamController extends BaseController {

    private final IBizCompetitionTeamService teamService;
    private final CompetitionFacadeService competitionFacadeService;

    /**
     * 我的队伍列表
     * @return
     */
    @PostMapping("/myTeamList")
    public R<List<BizCompetitionTeamVo>> myTeamList() {
        return R.ok(teamService.myTeamList());
    }

    /**
     * 队长是本人的列表
     * @return
     */
    @PostMapping("/myLeaderTeamList")
    public R<List<BizCompetitionTeamVo>> myLeaderTeamList() {
        return R.ok(teamService.myLeaderTeamList());
    }


    /**
     * 队伍基本信息编辑
     * @return
     */
    @PostMapping("/updateMyTeamInfo")
    public R<Boolean> updateMyTeamInfo(@RequestBody ApiTeamUpdateBo bo) {
        return R.ok(teamService.updateMyTeamInfo(bo));
    }

    /**
     * 队伍详情
     * @return
     */
    @GetMapping("/teamDetail/{teamId}")
    public R<BizCompetitionTeamVo> teamDetail(@PathVariable Long teamId) {

        return R.ok(teamService.queryApiById(teamId));
    }


    /**
     * 创建队伍
     * @param createBo
     * @return
     */
    @PostMapping("/create")
    public R<Void> create(@Validated @RequestBody ApiTeamReqBo.CreateBo createBo) {

        return toAjax(teamService.createTeam(createBo));
    }

    /**
     * 加入队伍
     * @param joinBo
     * @return
     */
    @PostMapping("/join")
    public R<Void> join(@Validated @RequestBody ApiTeamReqBo.JoinBo joinBo) {

        return toAjax(teamService.join(joinBo));
    }

    /**
     * 解散队伍
     * @param dismissBo
     * @return
     */
    @PostMapping("/dismiss")
    public R<Void> dismiss(@Validated @RequestBody ApiTeamReqBo.DismissBo dismissBo) {
        return toAjax(teamService.dismiss(dismissBo));
    }

    /**
     * 退出队伍
     */
    @PostMapping("/quit")
    public R<Void> quit(@Validated  @RequestBody ApiTeamReqBo.QuitBo quitBo) {
        return toAjax(teamService.quit(quitBo));
    }

    /**
     * 申请列表
     * @return
     */
    @PostMapping("/applyList")
    public R<List<BizCompetitionTeamApplyVo>> applyList() {
        return R.ok(competitionFacadeService.applyList());
    }


    /**
     * 申请通过
     * @param bo
     * @return
     */
    @PostMapping("/applyPass")
    public R<Void> applyPass(@Validated  @RequestBody ApiTeamReqBo.ApplyPassBo bo) {
        return toAjax(competitionFacadeService.applyPass(bo));
    }

    /**
     * 申请拒绝
     * @param bo
     * @return
     */
    @PostMapping("/applyRefuse")
    public R<Void> applyRefuse(@Validated @RequestBody ApiTeamReqBo.ApplyRefuseBo bo) {
        return toAjax(competitionFacadeService.applyRefuse(bo));
    }

    /**
     * 移除队员
     * @param bo
     * @return
     */
    @PostMapping("/removeUser")
    public R<Void> removeUser(@Validated @RequestBody ApiTeamReqBo.RemoveUserBo bo) {
        return toAjax(teamService.removeUser(bo));
    }

    /**
     * 移交队长
     * @param bo
     * @return
     */
    @PostMapping("/transferLeader")
    public R<Void> transferLeader(@Validated @RequestBody ApiTeamReqBo.TransferLeaderBo bo) {
        return toAjax(teamService.transferLeader(bo));
    }

    /**
     * 邀请队员
     */
    @PostMapping("/inviteUser")
    public R<Void> inviteUser(@Validated @RequestBody ApiTeamReqBo.InviteUserBo bo) {
        return toAjax(teamService.inviteUser(bo));
    }
}
