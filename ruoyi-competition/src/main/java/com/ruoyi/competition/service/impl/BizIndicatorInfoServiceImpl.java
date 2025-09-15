package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizIndicatorInfo;
import com.ruoyi.competition.domain.bo.BizIndicatorInfoBo;
import com.ruoyi.competition.domain.bo.IndicatorInfoReqBo;
import com.ruoyi.competition.domain.vo.BizIndicatorInfoVo;
import com.ruoyi.competition.domain.vo.IndicatorInfoTreeVo;
import com.ruoyi.competition.mapper.BizIndicatorInfoMapper;
import com.ruoyi.competition.service.IBizIndicatorInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 指标信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@RequiredArgsConstructor
@Service
public class BizIndicatorInfoServiceImpl implements IBizIndicatorInfoService {

    private final BizIndicatorInfoMapper baseMapper;

    /**
     * 查询指标信息
     */
    @Override
    public BizIndicatorInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询指标信息列表
     */
    @Override
    public TableDataInfo<BizIndicatorInfoVo> queryPageList(BizIndicatorInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizIndicatorInfo> lqw = buildQueryWrapper(bo);
        Page<BizIndicatorInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询指标信息列表
     */
    @Override
    public List<BizIndicatorInfoVo> queryList(BizIndicatorInfoBo bo) {
        LambdaQueryWrapper<BizIndicatorInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizIndicatorInfo> buildQueryWrapper(BizIndicatorInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizIndicatorInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getBizType() != null, BizIndicatorInfo::getBizType, bo.getBizType());
        lqw.eq(bo.getNodeLevel() != null, BizIndicatorInfo::getNodeLevel, bo.getNodeLevel());
        lqw.like(StringUtils.isNotBlank(bo.getNodeName()), BizIndicatorInfo::getNodeName, bo.getNodeName());
        lqw.eq(bo.getNodeParent() != null, BizIndicatorInfo::getNodeParent, bo.getNodeParent());
        return lqw;
    }

    /**
     * 新增指标信息
     */
    @Override
    public Boolean insertByBo(BizIndicatorInfoBo bo) {
        BizIndicatorInfo add = BeanUtil.toBean(bo, BizIndicatorInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改指标信息
     */
    @Override
    public Boolean updateByBo(BizIndicatorInfoBo bo) {
        BizIndicatorInfo update = BeanUtil.toBean(bo, BizIndicatorInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizIndicatorInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除指标信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizIndicatorInfoVo> queryBizList(IndicatorInfoReqBo bo) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorInfo>()
            .eq(BizIndicatorInfo::getBizType, bo.getBizType())
            .eq(bo.getNodeLevel()!=null, BizIndicatorInfo::getNodeLevel, bo.getNodeLevel())
            .eq(bo.getNodeParent()!=null, BizIndicatorInfo::getNodeParent, bo.getNodeParent())
            .like(StringUtils.isNotBlank(bo.getNodeName()), BizIndicatorInfo::getNodeName, bo.getNodeName())
        );
    }

    /**
     * 构建树形结构
     * @param bizType
     * @return
     */
    @Override
    public IndicatorInfoTreeVo queryTree(Long bizType) {

        List<BizIndicatorInfoVo> list = baseMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorInfo>().eq(BizIndicatorInfo::getBizType, bizType));

        BizIndicatorInfoVo bizIndicatorInfoVo = list.stream().filter(item -> item.getNodeLevel().equals(1L)).findFirst().orElse(null);
        // 构建树形结构
        IndicatorInfoTreeVo root = new IndicatorInfoTreeVo();
        root.setId(bizIndicatorInfoVo.getId());
        root.setNodeName(bizIndicatorInfoVo.getNodeName());

        // 递归构建树
        buildTree(root, list, bizIndicatorInfoVo.getId());

        return root;
    }

    /**
     * 递归构建树形结构
     * @param parent 父节点
     * @param allNodes 所有节点列表
     * @param parentId 父节点ID
     */
    private void buildTree(IndicatorInfoTreeVo parent, List<BizIndicatorInfoVo> allNodes, Long parentId) {
        List<IndicatorInfoTreeVo> children = new ArrayList<>();

        for (BizIndicatorInfoVo node : allNodes) {
            if (Objects.equals(node.getNodeParent(), parentId)) {
                IndicatorInfoTreeVo child = new IndicatorInfoTreeVo();
                BeanUtil.copyProperties(node, child);
                buildTree(child, allNodes, node.getId());
                children.add(child);
            }
        }

        if (!children.isEmpty()) {
            parent.setChildren(children);
        }
    }
}
