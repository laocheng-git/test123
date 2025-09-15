package com.ruoyi.competition.controller.demand;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.competition.config.milvus.MilvusDemandClient;
import com.ruoyi.competition.config.milvus.MilvusModelSelectionClient;
import com.ruoyi.competition.domain.MilvusModelSelectionOptrate;
import com.ruoyi.competition.domain.MilvusOptrate;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.vo.MilvusOptrateVo;
import io.milvus.response.QueryResultsWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 向量数据库操作
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/vectorsDB")
public class MilvusOperateController extends BaseController {

    private final MilvusDemandClient milvusClient;
    private final MilvusModelSelectionClient modelSelectionMilvusClient;

    @GetMapping("/insertRecord")
    public R<MilvusOptrate> insertRecord(MilvusOptrate mo) {
        milvusClient.insertMilvus(mo);
        return R.ok();
    }

    @GetMapping("/insertModelRecord")
    public R<MilvusOptrate> insertRecord(MilvusModelSelectionOptrate mo) {
        modelSelectionMilvusClient.insertMilvus(mo);
        return R.ok();
    }

    @GetMapping("/delete")
    public R<MilvusOptrate> getRecord(@RequestParam(name = "id") List<Long> ids){
        milvusClient.delete(ids);
        return R.ok();
    }

    @GetMapping("/list")
    public R<List<QueryResultsWrapper.RowRecord>> getList(){
        List<QueryResultsWrapper.RowRecord> s = milvusClient.list();
        return R.ok(s);
    }

    @GetMapping("/search")
    public List<MilvusOptrateVo> getSearch(@RequestParam String keyword , @RequestParam int topk) throws Exception {
        List<MilvusOptrateVo> searchResults = milvusClient.search(new ArrayList<>(), keyword, topk);
        return searchResults;
    }
}
