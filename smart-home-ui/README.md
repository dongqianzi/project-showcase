# 栖居 · 智能家居控制台

[浏览器试用](https://dongqianzi-projects.politeeucalyptus256.chatgpt.site/home/) · [手机截图](docs/home390.png)

![控制台](docs/home1340.png)

## 运行与测试

使用 Node 24、npm，在项目根目录执行。只用虚构数据，未连接设备，开发中使用 AI 辅助。

```bash
npm ci
npm test
npm run dev
```

生产构建和本机 Docker 演示：

```bash
npm run build
docker build -t nest-demo .
docker run --rm -p 127.0.0.1:9136:80 nest-demo
```

访问 http://127.0.0.1:9136/ 。构建结果位于 dist-demo，支持相对资源路径。

## 操作建议

1. 切换至阅读场景，筛选书房，拖动阅读灯的强度。功率由全部运行设备的额定功率乘以强度比例后相加，仅为演示估算。
2. 选择离家，六台设备应全部关闭，估算功率归零。刷新核对状态保存情况。
3. 在定时与记录中指定一个本地时间。任务按下一个对应时间执行一次，页面关闭期间到期的任务在再次打开后补执行。可取消单项，也可重置全部演示数据。

![运行结构](docs/architecture.png)

演示端由 demo/Dashboard.vue、demo/model.js 和本地存储构成。模拟层负责初始设备、场景、功率和状态存取。Node 测试覆盖场景、不变性、保存读取及非法 JSON 恢复。仅支持单浏览器演示，不提供云端同步或真实硬件反馈。
