# 东子桌面 3.0

[打开桌面](https://dongqianzi.github.io/project-showcase/)　·　[快速浏览](https://dongqianzi.github.io/project-showcase/gallery.html)　·　[未央早期体验](https://hiweiyang.top/)

这是我的软件、建筑与 AI 视觉作品集。可以在桌面上并排打开多个项目，也可以从下表直接进入演示。

| 作品 | 可以试什么 | 技术与工具 |
| --- | --- | --- |
| [课序 · 校园作业](https://dongqianzi.github.io/project-showcase/campus/) | 提交作业、批改、核对班级名单和导出结果 | Java、Spring Boot、JPA、Apache POI |
| [栖居 · 智能家居](https://dongqianzi.github.io/project-showcase/home/) | 选择阅读或离家场景，观察六台模拟设备的状态与估算功率 | Vue 3、Vite |
| [泊岸 · 酒店前台](https://dongqianzi.github.io/project-showcase/hotel/) | 从预订走到退房，核对三晚房费与流水 | Python、SQLite |
| [AI 创作室](https://dongqianzi.github.io/project-showcase/ai.html) | 浏览栖月的三组画面，观看 20 秒短片《这下，我们都在了》 | AI 图像生成、分镜与剪辑 |
| [建筑作品集](https://dongqianzi.github.io/project-showcase/architecture.html) | 老城区改造、居住区设计、大二手绘作业 | SketchUp、AutoCAD、D5 Render、Lumion、Enscape、Adobe Photoshop（PS） |
| [断潮令 · TideEdict](https://dongqianzi.github.io/project-showcase/tide/) | 组建八张牌的卡组，体验双路攻防和 21 站远征 | JavaScript、Canvas、Web Audio |

**断潮令试玩版**　建议电脑或横屏打开，先选「电脑陪练」，选牌后点击上桥或下桥。网页提供单机与同屏模式，进度保存在当前浏览器。公开目录 `portfolio/tide` 只包含独立网页版和封面。桌面端局域网开房不在网页上提供。

课序、栖居为个人课程项目，泊岸为重做版。开发使用 AI 辅助。网页演示使用虚构数据，课序和泊岸的服务端可在本机运行。

## 桌面操作与本地运行

拖动标题栏可将窗口吸附到左右两侧。手机上可用开始菜单切换项目。记事本和图标布局保存在当前浏览器，请避免输入敏感信息。画图窗口关闭前可下载 PNG。

进入 `portfolio` 目录，运行 `python3 -m http.server 9000 --bind 127.0.0.1`，访问 http://127.0.0.1:9000/ 。在仓库根目录运行 `python3 checks/desktop.py` 和 `python3 checks/v3.py` 可检查桌面交互，需安装 Playwright 和 Chromium。

![东子桌面](desktop.png)

| 目录 | 从哪里开始 | 验证重点 |
| --- | --- | --- |
| [校园作业管理](campus-homework/README.md) | Spring Boot、JPA、Thymeleaf、Apache POI | 跨班访问、Excel 与 ZIP 内容、评分和会话 |
| [智能家居](smart-home-ui/README.md) | Vue 3 与浏览器本地模拟层 | 设备联动、定时、存储及重置 |
| [酒店前台](hotel/README.md) | Python 与 SQLite | 房态转换、重复结算及回滚 |
| [静态作品集](portfolio/index.html) | 在 portfolio 下执行 python3 -m http.server 9000 --bind 127.0.0.1 | 访问 http://127.0.0.1:9000/ |
| [浏览器回归](checks/browser.py) | 下方说明 | 1340 与 390 像素视口 |

![课序](campus-homework/docs/campus1340.png)
![栖居](smart-home-ui/docs/home1340.png)

## 复现测试

先进入 campus-homework 按说明执行 checks/verify.sh。它会使用独立的 H2 内存库。随后在 smart-home-ui 中执行 npm ci、npm test 和 npm run build。项目 README 中包含容器启动方法。

要复现浏览器检查，使用全新的两个容器，分别在本机 9135、9136 端口启动，保持同一终端的两个临时口令环境变量。在 Python 虚拟环境中安装 campus-homework/checks/requirements.txt 的依赖，并安装 Chromium。回到仓库根目录执行：

```bash
python3 -m playwright install chromium
DEMO_PORT=9135 python3 campus-homework/checks/flow.py
python3 checks/browser.py
```

只在空白演示库按此顺序执行一次。脚本会创建虚构学生、更改其口令、导出验证文件，并在 shots 目录生成截图。重新验证请重新创建容器。完整 Java 服务请限制在本机，公开静态版仅在浏览器中模拟师生操作。栖居公开版不含旧管理端、真实设备连接或云端服务。
