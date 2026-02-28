# TikRise —— 智能刷题平台（后端）

> TikRise 是一个基于 **Spring Boot** 的刷题 / 题库平台后端项目，聚焦 **高并发性能、稳定性与安全风控**。  
> 集成 **Elasticsearch 搜索、Redis 多级缓存、JD-HotKey 热点探测、Sentinel 限流熔断、Sa-Token 鉴权、Nacos 动态黑名单 + WebFilter + BloomFilter 拦截** 等能力。

---
## ✨ 功能特性

- **题目批量管理**
- **分词题目搜索**：基于 Elasticsearch + IK 分词器实现关键词检索与多条件组合查询
- **用户刷题记录日历图**：按日聚合用户刷题行为，生成日历热力图 / 日历视图数据
- **自动缓存热门题目**：基于HotKey、Caffeine和Redis缓存热门题目与题库列表，并实现多级缓存
- **网站流量控制和熔断**：使用 Sentinel 对核心接口限流、熔断与降级，保障高并发下稳定性
- **动态 IP 黑白名单过滤**：Nacos 动态管理规则，后端 WebFilter 获取请求 IP 并结合 BloomFilter 快速判定拦截
- **同端登录冲突检测**：基于 Sa-Token 识别同端重复登录并进行冲突处理
- **分级题目反爬虫策略**：对题目相关接口进行分级防护与频控，降低内容被批量爬取风险

---
## 🧱 技术栈

- 后端：Spring Boot、MyBatis、 MyBatis-Plus
- 存储：MySQL、Redis、Elasticsearch
- 组件：Sa-Token、Sentinel、Nacos、Druid、Caffeine、JD-HotKey

---
## 🏗️ 系统架构


---
## 功能介绍，展示
![img_3.png](img_3.png)
### 管理员功能
- 用户管理：管理用户信息，包括注册、登录、权限管理等。
- 题库管理：可轻松管理题库，包括创建新库、为不同场景准备题目集合。
- 题目批量管理：能在已有题库中添加多种类型题目。
- AI 生成题目。
- ![img_4.png](img_4.png)
- ![img_11.png](img_11.png)
- ![img_12.png](img_12.png)
### 用户功能
- 注册与登录：便捷注册登录，开启刷题。
- 分词检索题目：借助 Elasticsearch 分词检索快速找题目。
- AI模拟面试：模拟面试，根据题目进行答题。
- 在线刷题，查看记录：查看题目详情，通过日历图查看刷题历程和进度。
- ![img_5.png](img_5.png)
- ![img_6.png](img_6.png)
- ![img_13.png](img_13.png)
- ![img_14.png](img_14.png)
### 安全性
- 缓存热点与热 key：用三级缓存技术处理热点数据和热 key，监测访问频率，优化性能，保障稳定。
- ![img_1.png](img_1.png)
- ![img_2.png](img_2.png)
- 限流与熔断：运用限流与熔断机制，监控和控制流量，过载时防止系统崩溃。
- ![img_8.png](img_8.png)
- IP 管理：采用 IP 黑白名单技术，区分可信和恶意 IP，保障网络安全。
- ![img_10.png](img_10.png)
- 同端登录检测：通过同端登录检测机制，监控账号状态，防止异常登录，保护账号安全。
- ![img_9.png](img_9.png)
- 反爬虫策略：依据分级反爬虫策略，对访问请求监测，超限制先警告后封号，保护平台。

---
