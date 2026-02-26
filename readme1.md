# 用户刷题记录(优化设计)
* 1.减少网络请求或调用次数
* 2.减少接口传输数据的体积
* 3.减少循环和计算


## 签到表(key)
- user:signins::{year}:{userId}

### To减少内存占用：Bitmap位图（redis）
- 将多个bit打包进一个字节
- 一年的签到记录只需要46字节（46*8 = 368）

#### 本地缓存
- RBitSet obj = redissionClient.getBitSet(Key) redission与redis交互
- RBitSet.get(dayOfYear) -> 会与redis请求获取值 -> 做本地缓存: Bitset obj = RbitSet.asBitSet();

#### 返回值优化：
- MAP(LocalDate, Boolean) -> List<Integer>

#### 计算优化： 
- 避免循环，消耗cpu资源
  - nextSetBit(index):查找从index下一位置 1 的索引，失败返回-1
  - nextClearBit(index):查找从index下一位置 0 的索引，失败返回大整数


# 分词题目搜索（ES）
## Elasticsearch
- 分布式的开源搜索引擎，用于全文检索，日志分析和监控数据分析
- Elastic Stack（ELK）
  - Kibana可视化平台（查询，分析，展示）
  - logstash数据处理管道（收集，过滤，增强，传输）
  - beats轻量级数据传输工具
- 分词的打分规则（BM25算法）
  - 词频
  - 反向文档频率
  - 文档长度
- 查询语法（支持DSL，EQL，SQL等）
  - 关于DSL部分语法: 
    - match 全文检索，分词匹配
    - term 精确查询（不分词）
    - terms 精确查询，满足其一
    - range 范围查询
    - bool 组合查询
    - wildcard 通配符查询 
    - prefix
    - fuzzy 模糊查询
    - exists 
    - match_phrase 短语按顺序
    - ids


## mapping定义
```{
  "mappings": {
    "properties": {
      "title": {
        "type": "text",
        "analyzer": "ik_max_word", //最大粒度的分词 生成较多词语 提高召回率
        "search_analyzer": "ik_smart", // 较为智能的分词 生成较少的词语 提高精度
        "fields": {
          "keyword": {
            "type": "keyword",
            "ignore_above": 256
          }
        }
      },
      "content": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "tags": {
        "type": "keyword"
      },
      "answer": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "userId": {
        "type": "long"
      },
      "editTime": {
        "type": "date",
        "format": "yyyy-MM-dd HH:mm:ss"
      },
      "createTime": {
        "type": "date",
        "format": "yyyy-MM-dd HH:mm:ss"
      },
      "updateTime": {
        "type": "date",
        "format": "yyyy-MM-dd HH:mm:ss"
      },
      "isDelete": {
        "type": "keyword"
      }
    }
  }
}
```

关于ES与mysql选择定时同步
- 根据请求参数拼装 ES 查询条件（构造组合条件过滤BoolQueryBuilder + 关键词检索BoolQueryBuilder + 排序 + 构造ES查询对象NativeSearchQuery + 分页），
去 ES 搜索 Question 数据，然后把结果封装成 MyBatis-Plus 的 Page<Question> 返回
- 增量同步:自定义注解 + AOP + Redisson 的分布式锁实现，防止重复执行定时任务

# 自动缓存热门题库和题目（hotkey，etcd）
![img.png](img.png)

## hotkey配置：
![img_1.png](img_1.png)

![img_2.png](img_2.png)

- 编写注解，自动对热门题库和题目进行热 key 探测，并将返回值作为本地缓存。
- 多级缓存：查本地缓存 → 查redis → 查mysql


# 网站流量控制和熔断（Sentinel）

Sentinel是阿里巴巴开源的限流、熔断、降级组件，旨在为分布式系统提供可靠的保护机制。它设计用于解决高并发流量下的稳定性问题，并且支持与Dubbo、Spring Cloud等多种框架集成。
它的功能:
- 限流:支持基于QPS、并发数量等条件的限流，支持滑动窗口、预热、漏桶等算法。
- 熔断降级:支持失败率、慢调用比例等指标触发熔断，并提供自动恢复机制。
- 热点参数限流:可以基于特定的参数进行限流，如限制特定用户ID的请求频率。
- 系统负载保护:可以根据系统的实际负载（如CPU、内存)动态调整流量。
- 丰富的规则配置:通过配置中心或控制台动态调整限流和熔断规则。

## 