package com.ruoyi.competition.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import org.springframework.stereotype.Repository;
import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * @author zhangyd
 */
@Repository
public class CompetitionInfoRepository {

    @Resource
    private BizCompetitionInfoMapper baseMapper;


    public BizCompetitionInfoVo selectVoById(Long id) {
        return baseMapper.selectVoById(id);
    }

    public BizCompetitionInfo selectById(Long id) {
        return baseMapper.selectById(id);
    }

    public int updateById(BizCompetitionInfo update) {
        return baseMapper.updateById(update);
    }


    public Page<BizCompetitionInfoVo> selectVoPage(Page<BizCompetitionInfo> build, LambdaQueryWrapper<BizCompetitionInfo> lqw) {
        return baseMapper.selectVoPage(build, lqw);
    }

    public List<BizCompetitionInfoVo> selectVoList(LambdaQueryWrapper<BizCompetitionInfo> lqw) {
        return baseMapper.selectVoList(lqw);
    }

    public List<BizCompetitionInfo> selectList(LambdaQueryWrapper<BizCompetitionInfo> lqw) {
        return baseMapper.selectList(lqw);
    }


    public int insert(BizCompetitionInfo add) {
        return baseMapper.insert(add);
    }

    public long selectCount(LambdaQueryWrapper<BizCompetitionInfo> lqw) {
        return baseMapper.selectCount(lqw);
    }

    public int deleteBatchIds(Collection<Long> ids) {
        return baseMapper.deleteBatchIds(ids);
    }

    public long selectCountByIdsAndModelType(List<Long> competitionIdList, Long bizType, List<Long> status) {
        return baseMapper.selectCount(new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getId, competitionIdList)
            .eq(BizCompetitionInfo::getModelTypeId, bizType)
            .notIn(BizCompetitionInfo::getStatus, status));
    }
}
