package cn.itcast.hotel;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.core.joran.conditional.ElseAction;
import cn.itcast.hotel.mapper.HotelMapper;
import cn.itcast.hotel.pojo.Hotel;
import cn.itcast.hotel.service.impl.HotelService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.elasticsearch.client.Node;
import org.elasticsearch.client.RestClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringBufferInputStream;
import java.lang.ref.Reference;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.List;

@Slf4j
@SpringBootTest
class HotelDemoApplicationTests {


    @Test
    void contextLoads() {
        //client.
    }

    String obj = "    {\n" +
            "        \"id\": 36934,\n" +
            "            \"name\": \"7天连锁酒店(上海宝山路地铁站店)\",\n" +
            "            \"address\": \"静安交通路40号\",\n" +
            "            \"price\": 336,\n" +
            "            \"score\": 37,\n" +
            "            \"brand\": \"7天酒店\",\n" +
            "            \"city\": \"上海\",\n" +
            "            \"star_name\": \"二钻\",\n" +
            "            \"business\": \"四川北路商业区\",\n" +
            "            \"latitude\": \"31.251433\",\n" +
            "            \"longitude\": \"121.47522\",\n" +
            "            \"pic\": \"https://m.tuniucdn.com/fb2/t1/G1/M00/3E/40/Cii9EVkyLrKIXo1vAAHgrxo_pUcAALcKQLD688AAeDH564_w200_h200_c1_t0.jpg\"\n" +
            "    }";

    ObjectMapper mapper = new ObjectMapper();

    {
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    }

    ElasticsearchClient elasticsearchClient;
    RestClient restClient = RestClient.builder(new Node(new HttpHost("localhost",9200,"http"))).build();

    @BeforeEach
    void setUp() throws IOException {
        //Inet4Address locahost = new Inet4Address("locahost",9020);
        elasticsearchClient = new ElasticsearchClient(new RestClientTransport(restClient,new JacksonJsonpMapper()));
    }

    @Test
    void create() throws IOException {
        Hotel hotel = mapper.readValue(obj,Hotel.class);
        // 使用链式api最后的嵌套结构应该和restapi保持一致
        //CreateIndexRequest creq = CreateIndexRequest.of(b->b.index("test_index_java").mappings(m->m.properties("name",p->p.text(t->t.index(true).analyzer())).properties()
        IndexRequest<Hotel> req = IndexRequest.of(b->b.index("hotel").id(String.valueOf(hotel.getId())).document(hotel).refresh(Refresh.True));
        elasticsearchClient.index(req);
    }


    @Test
    void delete() {

    }

    @Resource
    HotelMapper hotelMapper;
    @Resource
    HotelService hotelService;

    @Test
    void transfer() throws IOException {
        //read from db
        LambdaQueryChainWrapper<Hotel> query = hotelService.lambdaQuery();
        List<Hotel> list = query.list();
        //transfer to the data style we need
        //IndexRequest<Hotel>reqs = IndexRequest.of()
        BulkRequest.Builder builder = new BulkRequest.Builder().index("hotel");
        for(Hotel hotel : list) {
            ObjectNode node = mapper.createObjectNode();
            JsonNode jsonNode = mapper.valueToTree(hotel);
            jsonNode.fields().forEachRemaining(e->node.put(e.getKey(),e.getValue()));
            ObjectNode oe = mapper.createObjectNode();
            oe.put("lat",hotel.getLatitude());
            oe.put("lon",hotel.getLongitude());
            node.put("location",oe);
            builder.operations(o->o.index(i->i.id(node.get("id").toString()).document(node)));
        }
        BulkRequest req  = builder.refresh(Refresh.True).build();
        BulkResponse response = elasticsearchClient.bulk(req);
        log.info("response:{}",JSON.toJSONString(response));
    }

    @Test
    void Query() throws IOException {
        Query nameq = Query.of(f->f.term(t->t.field("name").value("7天")));
        Query idq = Query.of(f->f.term(t->t.field("id").value(36934)));

        SearchRequest request = SearchRequest.of(
                b1->b1.index("hotel")
                      .query(
                              q->q.bool(
                                      b->b.must(List.of(nameq,idq)))));
        SearchResponse<Hotel> search = elasticsearchClient.search(request,Hotel.class);
        for(Hit<Hotel> hit : search.hits().hits()) {
            log.info("{}",mapper.writeValueAsString(hit.source()));
        }
        log.info(mapper.writeValueAsString(search));
    }

    @Test
    void update() throws IOException {
        Query nameq = Query.of(f->f.term(t->t.field("name").value("7天")));
        Query idq = Query.of(f->f.term(t->t.field("id").value(36934)));
        SearchRequest request = SearchRequest.of(
                b1->b1.index("hotel")
                      .query(
                              q->q.bool(
                                      b->b.must(List.of(nameq,idq)))));
        SearchResponse<Hotel> search = elasticsearchClient.search(request,Hotel.class);
        for(Hit<Hotel> hit : search.hits().hits()) {
            log.info("{}",mapper.writeValueAsString(hit.source()));
        }
        log.info(mapper.writeValueAsString(search));
    }


    @AfterEach
    void close() throws IOException {
        restClient.close();
    }

}
