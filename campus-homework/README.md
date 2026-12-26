# 课序 · 校园作业管理

教师按班级发布作业、导入学生、批改与导出，学生首次改密后查看要求、提交附件并读取反馈。课程项目使用 AI 辅助开发。完整服务仅供隔离的本地演示。

[试用静态演示](https://dongqianzi-projects.politeeucalyptus256.chatgpt.site/campus/) · [查看成绩统计](docs/submissions1340.png) · [学生工作台](docs/student1340.png) · [手机布局](docs/campus390.png)

![教师工作台](docs/campus1340.png)

## 本地运行

使用 JDK 21 和 Maven 3.9，源码和目标字节码版本为 Java 8。请在本项目目录下执行，先确认没有设置指向其他数据库的 SPRING_DATASOURCE_* 或 SPRING_JPA_* 变量。以下为 macOS / Linux 示例，两个临时口令只在自己的终端查看，勿提交。

```bash
export DEMO_TEACHER_PASSWORD="$(openssl rand -hex 16)"
export DEMO_STUDENT_PASSWORD="$(openssl rand -hex 16)"
printf 'Teacher: %s\nStudent: %s\n' "$DEMO_TEACHER_PASSWORD" "$DEMO_STUDENT_PASSWORD"
mvn clean verify
java -jar target/campus-homework-system-1.0.0.jar --spring.profiles.active=demo --server.port=9134
```

打开 http://127.0.0.1:9134/ ，教师账号 demo_teacher。学生账号为学号，首次密码取自 DEMO_STUDENT_PASSWORD。demo 使用 H2 内存库，重启后清空数据，宿主机上传文件放在 uploads/demo。请只用虚构数据。

### Docker 方式

保留上面的两个环境变量并先完成 Maven 打包，再运行以下命令。容器仅映射到本机，销毁后文件不保留。

```bash
docker build -t lesson-demo .
docker run --rm -p 127.0.0.1:9135:8080 -e DEMO_TEACHER_PASSWORD -e DEMO_STUDENT_PASSWORD lesson-demo
```

### 自动化回归

```bash
python3 -m venv .venv
source .venv/bin/activate
python3 -m pip install -r checks/requirements.txt
bash checks/verify.sh
```

脚本执行 Maven 测试、在随机本地端口另起空库、运行 checks/flow.py 并结束测试进程。HTTP 客户端使用 Playwright API，无需安装浏览器。脚本会重置测试库口令，不要在已有数据库单独执行 flow.py。

1. 教师创建课程，导入名册，验证撤销与已有提交保护。Excel 第一行是表头，第一张表依次为专业、班级、学号、姓名，学号列用文本。跳过缺列及已存在的学号。撤销针对最近一个有新增的批次。
2. 两名不同班级学生改密，验证越权请求、附件字节、学生提交及 ZIP 内容。教师评分后，核对学生看到的反馈，拒绝 101 分。
3. 一班名册包含 0001、0003，二班包含 0002。修复前导出返回三人，修复后工作簿第五列只应出现一班学号。检查分数、评语、操作日志和密码重置后的会话失效。

## 设计与边界

![请求和存储架构](docs/architecture.png)

从 RoleConfig 的会话检查进入 TeacherController、StudentController。教师首页批量读取作业提交，按班级聚合。ScoreBands 统计五个分数段，未评分记录不进入平均值。文件按 UUID 存储，保留清理后的显示名。网页公开演示使用内置的虚拟学生和 CSV，未开放真实文件上传。

### SQL Server 另行配置

默认配置读取 DB_URL、DB_USER、DB_PASSWORD。仅在全新的隔离实例用支持 GO 的客户端执行 schema.sql，使用 HomeworkPortfolioDemo 专用最小权限账号、可信证书，设置两个演示口令，不启用 demo。此路径保留原设计，本轮没有实际 SQL Server 联调。

### 使用限制

共享临时口令、单教师名册、批量文件内存消耗以及旧版 Spring Boot 依赖限制了使用范围。勿暴露服务到公网。生产应用还需升级依赖、逐人凭据、CSRF 防护、上传内容检查、并发与大文件测试、备份恢复和授权审查。手动删除学生或作业可能清除关联记录。
