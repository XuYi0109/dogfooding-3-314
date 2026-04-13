# BUG 修复报告

本文档记录了项目中发现的 3 个 BUG 及其修复方案。

---

## BUG-001: 邮箱验证长度限制过严

### 问题位置
`src/main/java/com/example/dogfooding/util/Validator.java` 第 12 行

### 问题描述
邮箱验证方法 `isValidEmail()` 中将邮箱最大长度限制为 15 个字符：
```java
return email.matches(emailRegex) && email.length() <= 15;
```

这个限制过于严格，大多数正常邮箱地址都会超过 15 个字符。例如：
- `zhangsan@example.com` (21 字符)
- `test.user@gmail.com` (19 字符)

### 影响
- 用户无法使用正常的邮箱地址注册
- 导致合法用户无法正常使用系统

### 修复方案
将邮箱长度限制从 15 调整为 254 个字符，符合 RFC 5321 标准：
```java
return email.matches(emailRegex) && email.length() <= 254;
```

### 修复解释
根据 RFC 5321 标准，邮箱地址的最大长度为 254 个字符。将限制设置为 254 可以覆盖所有合法邮箱地址，同时仍然防止过长的恶意输入。

---

## BUG-002: 保存用户时缺少换行符

### 问题位置
`src/main/java/com/example/dogfooding/service/DataStorageService.java` 第 27-31 行

### 问题描述
`saveUser()` 方法在写入用户数据后没有添加换行符：
```java
public void saveUser(User user) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
        writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
    } catch (IOException e) {
        System.err.println("Error saving user: " + e.getMessage());
    }
}
```

对比 `saveProduct()` 方法，可以看到产品保存时正确调用了 `writer.newLine()`。

### 影响
- 连续保存多个用户时，所有用户数据会连在同一行
- 导致 `loadUsers()` 方法无法正确解析用户数据
- 用户列表显示异常或数据丢失

### 修复方案
在写入用户数据后添加换行符：
```java
public void saveUser(User user) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
        writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
        writer.newLine();
    } catch (IOException e) {
        System.err.println("Error saving user: " + e.getMessage());
    }
}
```

### 修复解释
`BufferedWriter.newLine()` 方法会根据操作系统自动写入适当的换行符（Windows 下为 `\r\n`，Linux/Mac 下为 `\n`），确保数据文件格式的一致性和可移植性。

---

## BUG-003: SimpleDateFormat 非线程安全

### 问题位置
`src/main/java/com/example/dogfooding/util/DateUtil.java` 第 8 行

### 问题描述
`SimpleDateFormat` 被声明为静态变量共享使用：
```java
private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
```

`SimpleDateFormat` 类不是线程安全的。当多个线程同时调用 `formatDate()`、`parseDate()` 等方法时，可能会产生以下问题：
- 数据格式错误
- 解析结果不正确
- 抛出 `NumberFormatException` 或 `ArrayIndexOutOfBoundsException`

### 影响
- 在多线程环境下，日期格式化和解析结果不可预测
- 可能导致应用程序崩溃或数据损坏
- 问题难以复现和调试

### 修复方案
使用 `ThreadLocal` 为每个线程提供独立的 `SimpleDateFormat` 实例：
```java
private static final ThreadLocal<SimpleDateFormat> dateFormatHolder = 
    ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

private static SimpleDateFormat getDateFormat() {
    return dateFormatHolder.get();
}
```

所有使用 `dateFormat` 的地方改为调用 `getDateFormat()` 方法。

### 修复解释
`ThreadLocal` 是 Java 提供的线程本地变量机制：
- 每个线程都有自己独立的 `SimpleDateFormat` 实例
- 线程之间互不干扰，避免了并发问题
- 相比每次创建新实例，`ThreadLocal` 减少了对象创建开销
- 这是处理非线程安全对象的标准实践

---

## 修复总结

| BUG | 类型 | 严重程度 | 状态 |
|-----|------|---------|------|
| BUG-001 | 逻辑错误 | 中等 | ✅ 已修复 |
| BUG-002 | 数据格式 | 高 | ✅ 已修复 |
| BUG-003 | 线程安全 | 严重 | ✅ 已修复 |

所有 BUG 均已修复完成，建议进行完整的回归测试以确保修复效果。
