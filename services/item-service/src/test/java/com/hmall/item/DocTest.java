package com.hmall.item;

import cn.hutool.core.bean.BeanUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.UpdateRequest;
import com.hmall.item.domain.po.Item;
import com.hmall.item.domain.po.ItemDoc;
import com.hmall.item.service.IItemService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.Map;

@Slf4j
@SpringBootTest
public class DocTest {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Autowired
    private IItemService itemService;

    /**
     * 新增文档
     */
    @Test
    public void testAddDoc() throws IOException {
        //0、准备数据（将什么数据写入ES）
        Item item = itemService.getById(317578L);
        ItemDoc doc = BeanUtil.toBean(item, ItemDoc.class);

        //2、elasticSearchClient.行为(XxxRequest)
        elasticsearchClient.index(b ->
                //1、准备XxxRequest
                b.index("items")
                        .id("317578")
                        .document(doc));
    }

    /**
     * 根据ID查询
     */
    @Test
    public void testGetById() throws IOException {
        GetResponse<ItemDoc> response = elasticsearchClient.get(GetRequest.of(
                b -> b.index("items").id("317578")), ItemDoc.class);
        log.info("查询结果:{}", response.source());
    }

    /**
     * 删除文档
     */
    @Test
    public void testDeleteById() throws IOException {
        elasticsearchClient.delete(DeleteRequest.of(
                b -> b.index("items").id("317578")));
    }

    /**
     * 增量修改
     */
    @Test
    public void testUpdateDoc() throws IOException {
        UpdateRequest<ItemDoc, Map<String, Object>> request =
                new UpdateRequest.Builder<ItemDoc, Map<String, Object>>()
                        .index("items")
                        .id("317578")
                        .doc(Map.of("price", 200000))
                        .build();
        elasticsearchClient.update(request, ItemDoc.class);
    }

    /**
     * 根据ID修改文档
     * @throws IOException
     */
    @Test
    public void testUpdateById() throws IOException {
        //2.elasticSearchClient.行为(XxxRequest)
        elasticsearchClient.update(b ->
                //1.准备XxxRequest
                b.index("items")
                        .id("317578")
                        .doc(Map.of("price", 100)), ItemDoc.class);
    }

    /**
     * 批量新增
     */
    @Test
    public void testBatchAdd() throws IOException {
        //.创建Bulk封装对象
        BulkRequest.Builder builder = new BulkRequest.Builder();

        //1.查询所有数据
        itemService.list().forEach(i ->
                //2.封装Request
                builder.operations(b -> b.index(
                        bu -> bu.index("items") //索引库名字
                                .id(i.getId().toString())
                                .document(BeanUtil.toBean(i, ItemDoc.class))))); //文档信息

        //3.批量新增
        BulkResponse response = elasticsearchClient.bulk(builder.build());
        log.info("成功导入条数:{}", response.items().size());
    }
}
