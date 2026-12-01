# 中小学生阅读偏好分析与心理状态预警系统

本项目是一个可运行的毕业设计原型，使用 Vue 3、Spring Boot、Python 和 MySQL 完成学生与图书管理、借阅分析、阅读画像、行为异常预警和个性化推荐。

系统输出是基于借阅行为的辅助筛查结果，不是心理诊断。对学生采取任何干预前，应由教师结合访谈、规范量表和学校工作流程复核。

## 已实现功能

- 管理端：学生、图书、借阅记录的分页查询、增删改、批量导入导出和封面上传。
- 分析端：阅读排行、类别分布、月度趋势、班级统计和首页看板。
- Python 流水线：阅读频率、活跃度变化、借阅时长、类别多样性、类别切换、时段偏好等特征；KMeans 画像；Isolation Forest 异常检测；三级规则预警；偏好、热门和关怀类推荐。
- 角色权限：管理员、教师、学生三类角色；学生账号绑定单个学生档案，不能读取全校名单或其他学生的画像与推荐。
- 数据完整性：批量导入使用事务；画像、预警、推荐结果在一个事务内整体替换，避免半成品数据。
- AI 阅读助手：支持通过 `VITE_FASTGPT_URL` 嵌入或新窗口打开 FastGPT。

完整完成度与方案书差距见 [docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md)。

## 目录

```text
frontend/        Vue 3 前端
backend/         Spring Boot API
python-service/  特征工程、画像、预警和推荐流水线
sql/             初始化与升级脚本
docs/            完成度和后续计划
uploads/         图书封面上传目录
```

## 本地启动

每个步骤的命令都从项目根目录执行。

### 1. 初始化数据库

新数据库执行：

```powershell
mysql -uroot -p --execute="source sql/full.sql"
```

已有数据库执行：

```powershell
mysql -uroot -p reading_warning_system --execute="source sql/upgrade.sql"
```

默认数据库名为 `reading_warning_system`。通过本地环境变量 `DB_USER` 和 `DB_PASSWORD` 配置数据库账号和密码。后端连接地址可用 `DB_URL` 覆盖，Python 连接地址可用 `DB_HOST`、`DB_PORT` 和 `DB_NAME` 配置。

### 2. 配置 Python

```powershell
cd python-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

可选环境变量 `ANALYSIS_DATE=2026-12-01` 可固定分析基准日，便于论文实验复现；未设置时使用当天日期。

### 3. 启动后端

```powershell
cd backend
$dbCredential = Get-Credential -UserName root -Message '请输入 MySQL 账号和密码'
$env:DB_USER = $dbCredential.UserName
$env:DB_PASSWORD = $dbCredential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Python 路径默认按 `../python-service/.venv/Scripts/python.exe` 解析，不再依赖某台电脑的绝对路径。也可用 `PYTHON_WORKING_DIR`、`PYTHON_EXECUTABLE`、`PYTHON_SCRIPT_PATH` 覆盖。

本地启动时后端会生成临时 JWT 签名密钥。需要在后端重启后继续使用之前签发的令牌时，可通过本地环境变量 `JWT_SECRET` 配置至少 32 字节的随机值。

### 4. 启动前端

```powershell
cd frontend
$env:VITE_APP_BASE_API = 'http://localhost:8080'
npm install
npm run dev
```

访问 `http://localhost:5173`。

## 演示账号

完整初始化脚本会创建以下账号，并在 MySQL 输出中显示各自随机生成的初始密码。

- 管理员：`admin`
- 教师：`teacher`
- 学生：`202300101`，绑定学生张小明

升级脚本只为新建的演示账号生成并显示密码。独立运行 Python 流水线时，请在同一终端设置数据库环境变量。

## 验证命令

```powershell
cd frontend
npm run build
.\node_modules\.bin\eslint.cmd .
.\node_modules\.bin\oxlint.cmd .

cd ..\backend
.\mvnw.cmd test

cd ..\python-service
.\.venv\Scripts\python.exe -m unittest discover -s tests -v
.\.venv\Scripts\python.exe run_pipeline.py
```

## 研究边界

当前代码实现的是仅依赖借阅数据的软件原型。方案书中的 RFID 空间轨迹、HRV/皮电、BERT 书评情感、LDA 主题、Transformer-XL、SHAP、联邦学习、差分隐私、跨校部署与真实量表验证，需要真实数据、伦理审批、硬件或外部平台支持，不应使用模拟结果冒充已完成实验。
