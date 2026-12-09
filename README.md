# Spring Boot Smart Jump

IntelliJ IDEA 插件：在 `application.yml` / `application.properties` 与 Spring Java 绑定点之间双向跳转。

支持：

- `@ConfigurationProperties`（含嵌套字段、kebab-case 松弛绑定）
- `@Value("${...}")`
- `@ConditionalOnProperty`（`prefix` / `name` / `value` 字符串形式）

兼容 **IntelliJ IDEA Community** 与 **Ultimate**（不依赖闭源 Spring 插件模块）。

**IDE 版本**：`since-build 242`（2024.2 起）～ `until-build 259.*`（含 2025.3 / build **253**）。更晚的 IDEA 大版本若提示不兼容，需抬高 `build.gradle.kts` 中的 `untilBuild` 后重打包。

**Properties 插件**：`.properties` 跳转依赖 JetBrains 自带插件 **`com.intellij.properties`**（Plugins 里名称一般为 **Properties**）。主功能（YAML/Java）在未启用该插件时也可加载；启用后才有 `.properties` 双向跳转。

## 创作不易 · 支持与联系

插件持续维护需要业余时间。若对你有帮助，**有条件的欢迎支持一发（一分也是爱）**；如需 **定制软件 / 企业插件 / 二次开发**，欢迎联系。

- **开发者**：Jame  
- **联系 QQ**：329244119  

微信赞赏（**帮助 → 微信赞赏 Spring Boot Smart Jump**；或设置里搜索 **赞赏** / **配置跳转**）：

![微信赞赏码](https://raw.githubusercontent.com/jameMing/pay/refs/heads/main/d200831c1929264488f0a9b4e8c0c1da.jpg)

完整免责与说明见安装后 **Plugins** 详情页。

## JetBrains Marketplace 上架

见 **`docs/JETBRAINS_MARKETPLACE.md`**（表单字段、截图、签名、检查清单）。

图标：IDE 2022+ 需 **`META-INF/pluginIcon.svg`**，仅 `pluginIcon.jpg` 不会显示；生成：

```bat
python tools\generate-plugin-icons.py
gradlew.bat buildPlugin
```

## 构建

环境：JDK **17+**，网络可访问 Gradle / JetBrains 仓库。

```bat
cd D:\workspace\idea-plugins\springboot-smart-jump
gradlew.bat buildPlugin
```

产出 ZIP：

```text
build\distributions\springboot-smart-jump-1.0.12.zip
```

单元测试：

```bat
gradlew.bat test
```

## 安装

1. **Settings** → **Plugins** → 齿轮 → **Install Plugin from Disk…**
2. 选择 `springboot-smart-jump-1.0.12.zip`
3. **Restart IDE**

## 使用

1. 用 IDEA 打开任意 **Spring Boot** 工程（Maven/Gradle 均可）。
2. **配置 → Java**：在 `application*.yml` / `application*.properties` / `bootstrap*` 的**键**上 **Ctrl+Click**（macOS：**Cmd+Click**），或 **Navigate → Declaration**（**Ctrl+B**）。
3. **Java → 配置**：在 `@ConfigurationProperties` 字段名、`@Value` 字符串上 **Ctrl+B**；若出现多个目标，选 **「配置键 (application.yml / .properties)」**。
4. 多个候选时 IDE 会弹出 **Choose Target**。
5. **Alt+F7（查找用法）** 目前不列出 yml 配置项；请用 **Ctrl+B** 做配置↔Java 跳转。

## 1.0.12

- 生成 `META-INF/pluginIcon.svg` / `pluginIcon_dark.svg`（修复仅 JPG 时 IDE 不显示图标）。
- 新增 `docs/JETBRAINS_MARKETPLACE.md` 上架资料。

## 1.0.11

- 更新插件列表图标源图 `META-INF/pluginIcon.jpg`。

## 1.0.10

- **帮助** 菜单增加「微信赞赏」对话框（本地二维码 + 浏览器打开）。
- 设置页改名为 **Spring Boot 配置跳转（赞赏与支持）**，用 `ConfigurableProvider` 注册，设置内可搜「赞赏」。
- 插件说明去掉无效外链图，改为可点击链接与菜单指引。

## 1.0.9

- 插件说明内嵌微信赞赏图（GitHub HTTPS 外链）。

## 1.0.8 修复

- **Java → yml/properties**：增加 `GotoDeclarationHandler`，字段上 Ctrl+B 可选「配置键」目标。
- 赞赏图：插件详情 HTML 不支持本地图片 → 在 **Settings → Tools → Spring Boot Smart Jump** 展示桌面源图。
- 强化 `@ConfigurationProperties` 注解解析回退；`.properties` 命中整行属性便于跳转。

## 1.0.7 修复

- 修复 **Java → YAML** 不跳转：扫描模块时纳入 `resources` / `testResources` 根（`application*.yml` 不再被漏掉）。
- 查找范围合并 **当前模块 + 全工程**；命中后跳到 `YAMLKeyValue` 整行便于定位。

## 1.0.6 修复

- 修复启动时报 `Reference element is not the same element`：YAML/Java 引用的 host 必须与 Provider 注册节点一致（不再把 host 设成子节点 key/identifier）。

## 1.0.5 修复

- 修复嵌套 YAML 键路径只解析最后一节（如 `enabled` 而非 `edp.gisp.maintenance.station-message.enabled`）。
- 修复点在子键整行 `YAMLKeyValue` 时被误判为父键 value、无法挂引用的问题。
- 支持在 `@Value` 字段名上 Ctrl+B 跳转到配置键。

## 开发调试

```bat
gradlew.bat runIde
```

会启动沙箱 IDEA 并加载本插件。

## 已知限制

- 主要扫描 `application*` / `bootstrap*` 配置；自定义 `@PropertySource` 路径尚未支持。
- YAML **列表项**内键、复杂 `Map` 结构仅基础支持。
- `@Value` 深度嵌套占位符只做最外层键提取。
- 项目须能被 IDEA 识别为 Java 模块；配置建议在 `resources` 根或标准资源目录下。

## 工程路径

本插件与业务仓库无关，固定位于：

`D:\workspace\idea-plugins\springboot-smart-jump`