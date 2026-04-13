# Java 桌面应用程序 - 数据管理系统

## 项目简介

这是一个基于 Java Swing 的桌面应用程序，用于管理用户和产品数据。数据以文本文件形式存储。

**注意**: 本项目故意包含了 3 个 BUG 用于教学目的。详细信息请查看 [BUGS.md](BUGS.md)。

## 快速开始

### 编译项目
```bash
build.bat
```

### 运行程序
```bash
run.bat
```

## 功能特性

- ✅ 用户管理：添加、查看用户信息
- ✅ 产品管理：添加、查看产品信息
- ✅ 数据持久化：数据以文本文件形式存储
- ✅ 图形界面：简洁直观的 Swing 界面

## 技术栈

- Java SE 8+
- Swing (GUI)
- 文件 I/O
- 面向对象设计

## 项目结构

```
dogfooding-3-314/
├── src/                          # 源代码目录
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── example/
│   │               └── dogfooding/
│   │                   ├── Application.java          # 程序入口
│   │                   ├── model/                    # 数据模型
│   │                   │   ├── User.java
│   │                   │   └── Product.java
│   │                   ├── service/                  # 业务逻辑
│   │                   │   └── DataStorageService.java
│   │                   ├── ui/                       # 用户界面
│   │                   │   └── MainFrame.java
│   │                   └── util/                     # 工具类
│   │                       ├── Validator.java
│   │                       └── DateUtil.java
│   └── data/                       # 数据存储目录
│       ├── users.txt
│       └── products.txt
├── out/                            # 编译输出目录
├── build.bat                       # 编译脚本
├── run.bat                         # 运行脚本
├── BUGS.md                         # BUG 详细说明文档
└── README.md                       # 本文件
```

## 使用说明

### 用户管理
1. 启动应用程序
2. 切换到"用户管理"标签页
3. 输入用户 ID、姓名和邮箱
4. 点击"添加用户"保存
5. 点击"刷新列表"重新加载数据

### 产品管理
1. 切换到"产品管理"标签页
2. 输入产品 ID、名称、价格和数量
3. 点击"添加产品"保存
4. 点击"刷新列表"重新加载数据

## 数据存储格式

### users.txt
```
ID，姓名，邮箱
1，张三，zhangsan@example.com
2，李四，lisi@example.com
```

### products.txt
```
ID，名称，价格，数量
1，苹果，5.5,100
2，香蕉，3.0,200
```

## BUG 说明

本项目包含 3 个故意埋入的 BUG：

| BUG | 类型 | 严重程度 | 描述 |
|-----|------|---------|------|
| BUG-001 | 逻辑错误 | 中等 | 邮箱验证长度限制过严 |
| BUG-002 | 数据格式 | 高 | 保存用户时缺少换行符 |
| BUG-003 | 线程安全 | 严重 | SimpleDateFormat 非线程安全 |

详细信息请查看 [BUGS.md](BUGS.md) 文档。

## 手动编译和运行

如果批处理脚本无法运行，可以手动执行以下命令：

### 编译
```bash
javac -encoding UTF-8 -d out -sourcepath src\main\java ^
    src\main\java\com\example\dogfooding\Application.java ^
    src\main\java\com\example\dogfooding\model\User.java ^
    src\main\java\com\example\dogfooding\model\Product.java ^
    src\main\java\com\example\dogfooding\service\DataStorageService.java ^
    src\main\java\com\example\dogfooding\ui\MainFrame.java ^
    src\main\java\com\example\dogfooding\util\Validator.java ^
    src\main\java\com\example\dogfooding\util\DateUtil.java
```

### 运行
```bash
java -cp out com.example.dogfooding.Application
```

## 系统要求

- Java SE 8 或更高版本
- Windows 操作系统（或使用兼容的命令行工具）

## 学习资源

通过分析和修复本项目中的 BUG，可以学习：
- 输入验证的最佳实践
- 文件 I/O 的正确使用方法
- 线程安全和并发编程
- Java Swing 桌面应用开发

## 许可证

本项目仅供学习和教学用途。
