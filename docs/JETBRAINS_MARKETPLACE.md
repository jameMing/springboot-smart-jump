# JetBrains Marketplace 上架资料（Spring Boot Smart Jump）

本文档用于在 [JetBrains Marketplace](https://plugins.jetbrains.com/) 提交/维护插件，与工程内 `plugin.xml`、`build.gradle.kts` 保持一致。

---

## 1. 基本信息（英文表单常用）

| 字段 | 建议填写 |
|------|----------|
| **Plugin ID** | `com.idea.springboot.smartjump`（不可改） |
| **Name** | Spring Boot Smart Jump |
| **Vendor** | Jame |
| **Email** | 329244119@qq.com |
| **Website** | （可选）GitHub 仓库或个人主页 |
| **Version** | 与 `build.gradle.kts` 中 `version` 一致（如 `1.0.11+`） |

### Short Description（约 1 行，英文）

```text
Bidirectional navigation between Spring Boot application.yml/.properties keys and Java bindings (@ConfigurationProperties, @Value, @ConditionalOnProperty).
```

### 中文简述（自定义区 / 补充说明）

```text
在 application.yml、application.properties 与 @ConfigurationProperties / @Value / @ConditionalOnProperty 之间 Ctrl+B 双向跳转，支持嵌套键与 kebab-case 松弛绑定。
```

---

## 2. 分类与标签

| 项 | 建议 |
|----|------|
| **Categories** | Framework Integration / Developer Tools |
| **Tags** | Spring, Spring Boot, YAML, Properties, Configuration Properties, Navigation |
| **Products** | IntelliJ IDEA (Ultimate + Community)，可勾选依赖同一平台的其他 IDE 若已测 |

---

## 3. 兼容性

| 项 | 当前工程配置 |
|----|----------------|
| **Since Build** | `242`（2024.2+） |
| **Until Build** | `259.*`（含 2025.3 / build 253） |
| **依赖插件** | `com.intellij.modules.java`、`org.jetbrains.plugins.yaml`；可选 `com.intellij.properties` |

审核说明可写：不依赖闭源 Spring 插件；Community / Ultimate 均可。

---

## 4. 详细说明（Description）

**来源**：直接复制 `src/main/resources/META-INF/plugin.xml` 中 `<description><![CDATA[ ... ]]></description>` 的 HTML。

**市场注意**：

- 外链图片可用 **HTTPS**（如 GitHub raw 赞赏图）；详情页可配 **Screenshots**（见下）。
- 插件内说明与网页描述可共用同一段 HTML，市场页展示效果更好。

### 建议补充到市场页的「Usage」段落（中英）

**EN**

1. Place caret on a **YAML key** (not value) → **Ctrl+B** / Cmd+B → Java field.
2. On a **`@ConfigurationProperties` field** or **`@Value` placeholder** → **Ctrl+B** → choose target **「配置键 (application.yml / .properties)」** if multiple.
3. Scans `application*` / `bootstrap*` under module content roots.

**ZH**

1. YAML **键名**上 Ctrl+B → Java 字段。  
2. Java 字段名 / `@Value` 字符串上 Ctrl+B，多目标时选「配置键」。  
3. 扫描各模块下 `application*` / `bootstrap*`。

---

## 5. 图标与截图（必做）

### 5.1 插件图标（IDE 列表小图标）

JetBrains **2022+ 要求 SVG**（非 JPG）：

| 文件 | 路径 |
|------|------|
| `pluginIcon.svg` | `src/main/resources/META-INF/` |
| `pluginIcon_dark.svg` | 同上（深色主题，可与浅色相同） |

本仓库可用脚本从 `pluginIcon.jpg` 生成（内嵌位图的 SVG，IDE 可识别）：

```bat
cd D:\workspace\idea-plugins\springboot-smart-jump
python tools\generate-plugin-icons.py
gradlew.bat buildPlugin
```

**为何只换 JPG 不显示**：新版 IDE 列表优先读 **`pluginIcon.svg`**，单独 `pluginIcon.jpg` 常被忽略。

### 5.2 市场大图 / Screenshots（网页展示）

在 Marketplace 后台 **单独上传**（非 JAR 内）：

| 类型 | 建议 |
|------|------|
| **Logo** | 128×128 PNG（可由 `pluginIcon.jpg` 缩放） |
| **Screenshots** | 1280×800 或 16:10，2～5 张 |

建议截图内容：

1. `application-test.yml` 键名 Ctrl+B 跳到 Java。  
2. `MaintenanceScheduleProperties` 字段 Ctrl+B 选「配置键」跳到 yml。  
3. 设置页搜索「赞赏」或帮助菜单赞赏对话框（可选）。

---

## 6. 分发包

| 产物 | 路径 |
|------|------|
| 上架 ZIP | `build/distributions/springboot-smart-jump-<version>.zip` |

构建：

```bat
gradlew.bat buildPlugin
```

### 签名（推荐）

Marketplace 建议 **代码签名**。可用 JetBrains 官方流程或 Marketplace 上传后由平台处理（以当前政策为准）。

使用 Gradle 发布（可选，需 Token）：

```properties
# gradle.properties（勿提交 Token）
intellij.platform.publish.host=https://plugins.jetbrains.com
intellij.platform.publish.token=<从 Marketplace 获取>
```

```bat
gradlew.bat publishPlugin
```

Token 获取：Marketplace → Account → Personal Tokens。

---

## 7. 隐私与权限

| 项 | 说明 |
|----|------|
| **数据收集** | 本插件不采集用户代码外传；仅本地 PSI/索引扫描工程内 `application*` / `bootstrap*`。 |
| **网络** | 可选：用户点击说明/赞赏链接触发浏览器打开 GitHub；插件核心跳转不依赖网络。 |
| **Privacy Policy** | 若审核要求，可写：无个人数据上传；联系邮箱 329244119@qq.com。 |

---

## 8. 更新日志模板（Release notes）

```text
1.0.11
- Marketplace 图标：META-INF/pluginIcon.svg
- Help 菜单赞赏对话框；设置页「Spring Boot 配置跳转（赞赏与支持）」
- Java→YAML：GotoDeclarationHandler + 全工程配置扫描

1.0.8
- 修复 YAML 嵌套路径；修复 PsiReference host；Java 反向跳转
```

---

## 9. 上架前检查清单

- [ ] `version` 已递增，`sinceBuild` / `untilBuild` 与目标 IDE 一致  
- [ ] 已执行 `python tools\generate-plugin-icons.py` 并 `buildPlugin`  
- [ ] ZIP 内 `META-INF` 含 `pluginIcon.svg`、`pluginIcon_dark.svg`  
- [ ] 本地 Install from Disk 后：**插件列表图标**、YAML↔Java 跳转、帮助菜单  
- [ ] Marketplace 填英文 Short Description、Tags、Screenshots、Logo  
- [ ] Vendor 邮箱可收审核邮件  

---

## 10. 常用链接

- 插件开发文档：https://plugins.jetbrains.com/docs/intellij/plugin-icon-file.html  
- 上传向导：https://plugins.jetbrains.com/docs/marketplace/uploading-to-marketplace.html  
- 你的插件页（上架后）：`https://plugins.jetbrains.com/plugin/<插件数字ID>`  

---

**维护**：Jame · QQ 329244119