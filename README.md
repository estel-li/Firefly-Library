# 本地图书管理

一个 Android 本地图书管理 MVP App，适合小型学校、班级图书角、个人图书室进行图书入库、借书、还书、超期查看和统计搜索。

## 功能简介

- 图书入库：支持手动输入条码、书名、作者，也支持摄像头扫码回填条码。
- 借书登记：只能从当前可借图书中选择，记录学校、姓名、班级和借书期限。
- 还书登记：显示所有未归还记录，确认后登记归还。
- 超期提醒：首页显示超期未还图书和超期天数。
- 统计面板：首页显示在库数量、已借出数量、超期数量。
- 搜索：支持按书名、条码、借书人姓名、学校、班级搜索，并显示可借、已借出、已超期状态。

## 技术栈

- Kotlin
- Jetpack Compose + Material 3
- MVVM + Repository
- Room + SQLite + Flow
- CameraX
- ML Kit Barcode Scanning bundled model
- Navigation Compose
- minSdk 23

## 如何运行

```bash
./gradlew clean assembleDebug
```

使用 Android Studio 打开本目录，连接 Android 设备或启动模拟器后运行 `app` 模块。真实扫码需要带摄像头的 Android 设备或支持摄像头输入的模拟器。

## 主要页面

- 首页：统计卡片、搜索框、超期未还列表。
- 入库：条码、扫码、书名、作者、保存。
- 借书：可借图书搜索与选择、借书人信息、期限和应还日期。
- 还书：未归还列表、超期突出显示、确认还书弹窗。
- 扫码：CameraX 预览，ML Kit 识别 EAN/UPC/CODE_128 条码。

## 数据库说明

本 App 数据只存储在手机本地 SQLite 中。Room 数据库包含：

- `books`：图书表，`barcode` 唯一，一个条码对应一本图书。
- `borrow_records`：借阅记录表，`returnDateEpochDay` 为空表示未归还。

日期统一存储为 `epochDay`，超期定义为 `returnDateEpochDay IS NULL AND dueDateEpochDay < today`。

## 扫码说明

本 App 不需要网络，不包含网络权限。扫码使用 CameraX + ML Kit bundled barcode model，支持常见图书 ISBN 条形码格式：

- EAN-13
- EAN-8
- UPC-A
- UPC-E
- CODE-128

## 验收清单

- 可手动入库，作者可为空。
- 条码和书名为空时显示中文错误。
- 重复条码显示“该条码已入库”。
- 点击扫码打开摄像头页面，识别后回填条码。
- 入库后的图书出现在可借列表。
- 借出成功后图书不再出现在可借列表。
- 还书成功后图书重新进入可借列表。
- 首页显示在库、已借出、超期数量。
- 首页显示超期未还列表，无超期时显示“暂无超期图书”。
- 搜索支持书名、条码、借书人姓名、学校、班级。
- Manifest 只声明摄像头权限，不声明网络权限。
