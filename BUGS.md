# BUG 修复记录

本文档记录了项目中所有 BUG 的详细信息、修复方案和修改内容。

---

## BUG-001: 邮箱验证长度限制过严

### 问题描述
**类型**: 逻辑错误  
**严重程度**: 中等  
**文件位置**: `src/main/java/com/example/dogfooding/util/Validator.java`

邮箱验证功能设置了过于严格的长度限制（15字符）。例如，一个正常的邮箱地址如 `zhangsan@example.com` 长度为19字符，会被错误地拒绝。

### 问题代码
```java
public static boolean isValidEmail(String email) {
    if (email == null || email.isEmpty()) {
        return false;
    }
    
    String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
    return email.matches(emailRegex) && email.length() <= 15;  // 问题：15字符限制过严
}
```

### 修复方案
根据邮件标准（RFC 5321），邮箱地址最大长度为255字符。将长度限制从 15 改为 255。

### 修改内容
```java
// 修改前
return email.matches(emailRegex) && email.length() <= 15;

// 修改后
return email.matches(emailRegex) && email.length() <= 255;
```

### 修复验证
- `a@b.com` (7字符): ✓ 通过
- `zhangsan@example.com` (19字符): ✓ 通过 (修复前无法通过)
- 超过255字符的邮箱: ✗ 正确拒绝

---

## BUG-002: 保存用户时缺少换行符

### 问题描述
**类型**: 数据格式错误  
**严重程度**: 高  
**文件位置**: `src/main/java/com/example/dogfooding/service/DataStorageService.java`

保存用户数据时没有写入换行符，导致多条用户数据会被写在同一行，后续加载时无法正确解析。

### 问题代码
```java
public void saveUser(User user) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
        writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
        // 问题：缺少 writer.newLine()
    } catch (IOException e) {
        System.err.println("Error saving user: " + e.getMessage());
    }
}
```

对比 `saveProduct()` 方法可以发现，保存产品时是正确添加了换行符的。

### 修复方案
在 `writer.write()` 后添加 `writer.newLine()` 调用。

### 修改内容
```java
// 修改前
writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());

// 修改后
writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
writer.newLine();
```

### 修复验证
- 保存多个用户后，每个用户单独一行
- `loadUsers()` 能够正确解析所有用户数据
- 与产品保存格式保持一致

---

## BUG-003: SimpleDateFormat 非线程安全

### 问题描述
**类型**: 线程安全问题  
**严重程度**: 严重  
**文件位置**: `src/main/java/com/example/dogfooding/util/DateUtil.java`

`SimpleDateFormat` 被声明为静态共享变量，但该类本身不是线程安全的。在多线程环境下（如Web应用或并发处理），同时调用日期格式化/解析方法会导致数据错乱、异常甚至死循环。

### 问题代码
```java
public class DateUtil {
    // 问题：SimpleDateFormat 非线程安全，被多线程共享使用
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public static String formatDate(Date date) {
        return dateFormat.format(date);  // 并发调用会出问题
    }
    
    public static Date parseDate(String dateString) {
        return dateFormat.parse(dateString);  // 并发调用会出问题
    }
}
```

### 修复方案
使用 Java 8+ 引入的 `DateTimeFormatter` 替代 `SimpleDateFormat`。`DateTimeFormatter` 是不可变且线程安全的，可以安全地在多线程环境下作为静态变量共享。

### 修改内容
```java
// 修改前
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public static String formatDate(Date date) {
        return dateFormat.format(date);
    }
}

// 修改后
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateUtil {
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static String formatDate(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dateFormatter.format(localDateTime);
    }
}
```

同时更新了所有相关方法（`parseDate`, `isValidDate`, `formatTimestamp`）的实现。

### 修复验证
- `DateTimeFormatter` 是官方文档明确标注的线程安全类
- 多线程并发调用格式化/解析方法不再有竞态条件风险
- 方法对外接口保持不变，调用方代码无需修改

---

## 修复总结

| BUG 编号 | 状态 | 修复文件 | 修改行数 |
|---------|------|---------|---------|
| BUG-001 | ✅ 已修复 | Validator.java | 1 |
| BUG-002 | ✅ 已修复 | DataStorageService.java | 1 |
| BUG-003 | ✅ 已修复 | DateUtil.java | 约30行 |

所有修复已通过编译验证。
