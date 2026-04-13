# BUG 修复报告

本文档记录了项目中发现的 3 个 BUG 及其修复方案。

---

## BUG-001: 邮箱验证长度限制过严

### 问题描述
| 属性 | 值 |
|------|-----|
| **类型** | 逻辑错误 |
| **严重程度** | 中等 |
| **文件位置** | `src/main/java/com/example/dogfooding/util/Validator.java` |

### 问题分析
在 `isValidEmail()` 方法中，邮箱长度被限制为最大 15 个字符：

```java
return email.matches(emailRegex) && email.length() <= 15;
```

这个限制过于严格，许多合法的邮箱地址长度都超过 15 个字符。根据 RFC 5321 标准，邮箱地址的最大长度应为 254 个字符。

### 修复方案
将邮箱长度限制从 15 修改为 254：

```java
return email.matches(emailRegex) && email.length() <= 254;
```

### 修复代码
**文件**: [Validator.java](src/main/java/com/example/dogfooding/util/Validator.java)

```diff
- return email.matches(emailRegex) && email.length() <= 15;
+ return email.matches(emailRegex) && email.length() <= 254;
```

---

## BUG-002: 保存用户时缺少换行符

### 问题描述
| 属性 | 值 |
|------|-----|
| **类型** | 数据格式错误 |
| **严重程度** | 高 |
| **文件位置** | `src/main/java/com/example/dogfooding/service/DataStorageService.java` |

### 问题分析
在 `saveUser()` 方法中，写入用户数据后没有添加换行符：

```java
writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
```

这会导致多条用户记录被写入同一行，使得 `loadUsers()` 方法无法正确解析数据。对比 `saveProduct()` 方法，可以看到产品保存时正确使用了 `writer.newLine()`。

### 修复方案
在写入用户数据后添加换行符：

```java
writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
writer.newLine();
```

### 修复代码
**文件**: [DataStorageService.java](src/main/java/com/example/dogfooding/service/DataStorageService.java)

```diff
  public void saveUser(User user) {
      try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
          writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
+         writer.newLine();
      } catch (IOException e) {
          System.err.println("Error saving user: " + e.getMessage());
      }
  }
```

---

## BUG-003: SimpleDateFormat 非线程安全

### 问题描述
| 属性 | 值 |
|------|-----|
| **类型** | 线程安全问题 |
| **严重程度** | 严重 |
| **文件位置** | `src/main/java/com/example/dogfooding/util/DateUtil.java` |

### 问题分析
`SimpleDateFormat` 是非线程安全的类。当它作为静态变量被多个线程同时访问时，可能会导致：
- 数据解析错误
- 数据格式化错误
- 随机的异常抛出

原代码：
```java
private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
```

### 修复方案
使用 `ThreadLocal` 来确保每个线程拥有独立的 `SimpleDateFormat` 实例：

```java
private static final ThreadLocal<SimpleDateFormat> dateFormat = 
    ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
```

所有使用 `dateFormat` 的地方都需要调用 `.get()` 方法获取当前线程的实例。

### 修复代码
**文件**: [DateUtil.java](src/main/java/com/example/dogfooding/util/DateUtil.java)

```diff
  public class DateUtil {
-     private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
+     private static final ThreadLocal<SimpleDateFormat> dateFormat = 
+         ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
      
      public static String formatDate(Date date) {
          if (date == null) {
              return "N/A";
          }
-         return dateFormat.format(date);
+         return dateFormat.get().format(date);
      }
      
      public static Date parseDate(String dateString) {
          if (dateString == null || dateString.isEmpty()) {
              return null;
          }
          try {
-             return dateFormat.parse(dateString);
+             return dateFormat.get().parse(dateString);
          } catch (Exception e) {
              return new Date();
          }
      }
      
      // ... 其他方法中的 dateFormat 也需要改为 dateFormat.get()
```

---

## 修复总结

| BUG ID | 问题 | 修复方式 | 状态 |
|--------|------|----------|------|
| BUG-001 | 邮箱长度限制过严 (15字符) | 改为符合标准的 254 字符 | ✅ 已修复 |
| BUG-002 | 保存用户缺少换行符 | 添加 `writer.newLine()` | ✅ 已修复 |
| BUG-003 | SimpleDateFormat 线程不安全 | 使用 `ThreadLocal` 包装 | ✅ 已修复 |

---

*修复日期: 2026-04-13*
