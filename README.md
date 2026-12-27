# project-showcase

## 课序与栖居 · 软件作品集

首页模拟世纪之交的电脑桌面。默认打开简介，点击「作品集」查看[项目图文介绍](https://dongqianzi.github.io/project-showcase/gallery.html)。可并排查看项目窗口，在任务栏切换应用，或点击时钟旁的按钮显示桌面。「我的电脑」收录项目、画图、计算器、贪吃蛇、记忆翻牌、探雷和原创庭院轴测示意图。画布只保存在当前窗口，关闭前可下载 PNG。贪吃蛇支持方向键、触屏滑动和屏幕按钮。

在 portfolio 目录启动下表中的本地服务后，从仓库根目录运行 `python3 checks/desktop.py` 可验证桌面交互，需安装 Playwright 和 Chromium。

[打开作品集](https://dongqianzi.github.io/project-showcase/)　·　[课序交互演示](https://dongqianzi.github.io/project-showcase/campus/)　·　[栖居交互演示](https://dongqianzi.github.io/project-showcase/home/)

两个使用 AI 辅助开发的个人课程项目，提供虚构数据、独立演示和可执行验证。

| 目录 | 从哪里开始 | 验证重点 |
| --- | --- | --- |
| [校园作业管理](campus-homework/README.md) | Spring Boot、JPA、Thymeleaf、Apache POI | 跨班访问、Excel 与 ZIP 内容、评分和会话 |
| [智能家居](smart-home-ui/README.md) | Vue 3 与浏览器本地模拟层 | 设备联动、定时、存储及重置 |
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
