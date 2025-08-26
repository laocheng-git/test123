package com.ruoyi.competition.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.competition.domain.BizIndicatorSystemItem;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.mapper.BizIndicatorSystemItemMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Repository
public class IndicatorSystemItemRepository {

    private final BizIndicatorSystemItemMapper itemMapper;

    public void insert(BizIndicatorSystemItem entity) {
        itemMapper.insert(entity);
    }

    public void deleteSystemItemBySystemId(Long systemId) {
        itemMapper.delete(new LambdaQueryWrapper<BizIndicatorSystemItem>().eq(BizIndicatorSystemItem::getSystemId, systemId));
    }

    public BizIndicatorSystemItemVo selectBySystemId(Long systemId) {
        List<BizIndicatorSystemItemVo> voList = itemMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>().eq(BizIndicatorSystemItem::getSystemId, systemId));
        List<BizIndicatorSystemItemVo> treeList = buildTree(voList);
        return treeList.isEmpty() ? null : treeList.get(0);
    }

    private List<BizIndicatorSystemItemVo> buildTree(List<BizIndicatorSystemItemVo> list) {
        Map<Long, BizIndicatorSystemItemVo> map = list.stream()
            .collect(Collectors.toMap(BizIndicatorSystemItemVo::getId, Function.identity()));

        List<BizIndicatorSystemItemVo> roots = new ArrayList<>();

        for (BizIndicatorSystemItemVo node : list) {
            if (node.getNodeParent() == null || node.getNodeParent() == 0) {
                roots.add(node);
            } else {
                BizIndicatorSystemItemVo parent = map.get(node.getNodeParent());
                if (parent != null) {
                    parent.getChildren().add(node);
                }
            }
        }
        return roots;
    }

    public List<BizIndicatorSystemItemVo> selectListBySystemId(Long systemId) {
        return itemMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>().eq(BizIndicatorSystemItem::getSystemId, systemId));
    }
}
