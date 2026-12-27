# 泊岸酒店管理系统

东子作品集中的重做版。原始源码缺失，本版按酒店前台当期房态重新实现。所有代号和记录均为虚构。没有实名登记、支付、未来日期排房或多店权限，请勿用作生产系统。

[在线试用](https://dongqianzi.github.io/project-showcase/hotel/) · [返回桌面](https://dongqianzi.github.io/project-showcase/)

## 先体验一笔结算

选 101 房，入住晚数改为 3，依次预订、办理入住、结算退房。流水应显示 3 晚共 804 元，可导出 CSV。清扫完成后 101 重新可售。取消预订不会生成账单。重置会清空本演示的所有流水。

![前台看板](../portfolio/hotel.png)

## 数据流

```mermaid
flowchart LR
    A[前台界面] --> B{运行方式}
    B -->|GitHub Pages| C[JS 状态转换]
    C --> D[当前标签页 sessionStorage]
    B -->|本地| E[Python HTTP /api]
    E --> F[校验房态和版本]
    F --> G[(SQLite rooms bills meta)]
    G -->|返回新快照| A
```

浏览器模拟刷新保留当前会话，关闭标签页后可能丢失。Python 版只绑定本机，数据库文件为 hotel/demo.sqlite。后端在同一事务更新版本、房态和结算记录。版本过旧或无效操作返回 409，刷新后核对。两种环境不互通。

## 本地运行

使用 Python 3.9 或更高版本，在仓库根目录运行以下命令。保留相邻的 portfolio/hotel 目录供服务端读取。

```sh
python3 -m unittest discover -s hotel
python3 hotel/server.py
```

访问 http://127.0.0.1:8765/ 。单元测试使用内存数据库。另开终端安装 Playwright 和 Chromium 后，在专用空白演示环境执行以下浏览器测试。它会重置演示数据。

```sh
python3 checks/hotel.py http://127.0.0.1:8765/
python3 checks/hotel.py https://dongqianzi.github.io/project-showcase/hotel/
```
