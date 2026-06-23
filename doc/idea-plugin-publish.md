# IDEA 插件发布到 JetBrains Marketplace 详细流程

## 1. 准备工作

### 注册 JetBrains 账号

1. 访问 [JetBrains Marketplace](https://plugins.jetbrains.com/)
2. 点击右上角 **Sign In**，注册或登录 JetBrains 账号
3. 登录后进入 [Vendor Profile](https://plugins.jetbrains.com/author/me)，完善个人/组织信息

---

## 2. 插件项目配置

### 2.1 build.gradle.kts 配置

```kotlin
plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.0"
    id("org.jetbrains.intellij") version "1.17.0"  // IntelliJ Gradle Plugin
}

group = "com.yourcompany"
version = "1.0.0"  // 插件版本，发布前必须更新

intellij {
    version.set("2023.3")       // 目标 IDE 版本
    type.set("IC")              // IC=Community, IU=Ultimate, PY=PyCharm 等
    plugins.set(listOf())       // 依赖的其他插件
}

tasks {
    patchPluginXml {
        sinceBuild.set("233")    // 最低兼容 build 号
        untilBuild.set("243.*")  // 最高兼容 build 号（留空表示不限）
        changeNotes.set("""
            <ul>
                <li>Initial release</li>
            </ul>
        """.trimIndent())
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        privateKeyPassword.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
        // channels.set(listOf("beta"))  // 发布到 beta 频道，默认是 stable
    }
}
```

### 2.2 plugin.xml 配置

```xml
<!-- src/main/resources/META-INF/plugin.xml -->
<idea-plugin>
    <!-- 唯一插件 ID，格式建议：com.company.plugin-name，发布后不可更改 -->
    <id>com.yourcompany.your-plugin</id>

    <name>Your Plugin Name</name>

    <vendor email="you@example.com" url="https://yourwebsite.com">
        YourCompany
    </vendor>

    <!-- 在 Marketplace 上展示的描述，支持 HTML，不少于 40 个字符 -->
    <description><![CDATA[
        <p>A brief description of what your plugin does.</p>
        <p>Key features:</p>
        <ul>
            <li>Feature 1</li>
            <li>Feature 2</li>
        </ul>
    ]]></description>

    <!-- 版本更新说明 -->
    <change-notes><![CDATA[
        <b>1.0.0</b>
        <ul>
            <li>Initial release</li>
        </ul>
    ]]></change-notes>

    <!-- 兼容的 IDE 版本范围 -->
    <idea-version since-build="233" until-build="243.*"/>

    <extensions defaultExtensionNs="com.intellij">
        <!-- 你的扩展点 -->
    </extensions>

    <actions>
        <!-- 你的 Action -->
    </actions>
</idea-plugin>
```

---

## 3. 本地验证

```bash
# 运行插件兼容性检查
./gradlew runPluginVerifier

# 在沙箱 IDE 中运行插件（功能测试）
./gradlew runIde

# 运行单元测试
./gradlew test

# 构建发布包，输出到 build/distributions/your-plugin-1.0.0.zip
./gradlew buildPlugin
```

---

## 4. 生成签名证书

JetBrains 要求所有上传的插件必须签名（2022 年后强制）。

### 原理

JetBrains 使用标准的**非对称加密签名**方案：

```
你持有：私钥（private.pem）+ 证书（chain.crt）
           ↓
用私钥对插件 zip 进行签名，生成签名文件
           ↓
上传插件时一并提交证书
           ↓
JetBrains / 用户的 IDE 用证书中的公钥验证签名
→ 确认插件确实来自你，且内容未被篡改
```

三个核心概念：

- **私钥（Private Key）**：只有你持有，用来"签名"，绝对不能泄露
- **公钥（Public Key）**：从私钥派生，嵌入在证书里，任何人都可以用来"验签"
- **证书（Certificate）**：把公钥 + 身份信息打包在一起的文件，这里使用自签名证书即可（不需要 CA 机构颁发）

### 4.1 生成私钥

```bash
openssl genrsa -out private.pem 2048
```

参数说明：

- `genrsa`：生成 RSA 类型的私钥
- `-out private.pem`：输出到 `private.pem` 文件
- `2048`：密钥长度，2048 位是目前的安全基准，也可以用 `4096`（更安全但更慢）

生成后文件内容类似：

```
-----BEGIN RSA PRIVATE KEY-----
MIIEowIBAAKCAQEA3c7TMDMfFCHGRJBGFRk...
-----END RSA PRIVATE KEY-----
```

如果需要加密保护私钥（设置访问密码）：

```bash
openssl genrsa -aes256 -out private.pem 2048
# 执行后会提示输入并确认密码
```

### 4.2 生成自签名证书

```bash
openssl req -x509 \
  -key private.pem \
  -out chain.crt \
  -days 3650 \
  -subj "/C=CN/ST=Beijing/L=Beijing/O=CodeNow/CN=Plugin Signing"
```

参数说明：

| 参数 | 说明 |
|------|------|
| `req -x509` | 生成 X.509 格式的自签名证书（跳过 CSR 流程）|
| `-key private.pem` | 使用上一步生成的私钥 |
| `-out chain.crt` | 输出证书文件 |
| `-days 3650` | 证书有效期，3650 天约等于 10 年 |
| `-subj` | 证书持有者信息 |

`-subj` 字段含义：

| 字段 | 含义 | 示例 |
|------|------|------|
| `C` | 国家代码（2 位） | `CN` |
| `ST` | 省/州 | `Beijing` |
| `L` | 城市 | `Beijing` |
| `O` | 组织/公司名 | `CodeNow` |
| `CN` | 通用名称 | `Plugin Signing` |

> 这些信息只是描述性的，JetBrains 不会验证真实性，填写规范即可。

### 4.3 验证生成结果

```bash
# 查看证书详情
openssl x509 -in chain.crt -text -noout
```

输出中重点核查：

```
Validity
    Not Before: Jun 15 00:00:00 2026 GMT
    Not After : Jun 12 00:00:00 2036 GMT   ← 确认有效期
Subject Public Key Info:
    RSA Public-Key: (2048 bit)             ← 确认密钥长度
```

验证私钥与证书是否匹配（两行 md5 必须一致）：

```bash
openssl rsa  -noout -modulus -in private.pem | openssl md5
openssl x509 -noout -modulus -in chain.crt  | openssl md5
```

### 4.4 配置环境变量

```bash
# 建议存入 CI/CD 的 secret，不要提交到 git
export CERTIFICATE_CHAIN=$(cat chain.crt)
export PRIVATE_KEY=$(cat private.pem)
export PRIVATE_KEY_PASSWORD=""   # 如果私钥有密码则填写
```

本地开发时将证书文件加入 `.gitignore`：

```
# .gitignore
private.pem
chain.crt
*.p12
```

CI/CD 环境中复制文件内容到 GitHub Secrets（macOS）：

```bash
cat private.pem | pbcopy   # 粘贴到 Secret: PRIVATE_KEY
cat chain.crt  | pbcopy    # 粘贴到 Secret: CERTIFICATE_CHAIN
```

### 4.5 执行签名

```bash
./gradlew signPlugin
# 签名后的文件在 build/distributions/your-plugin-1.0.0-signed.zip
```

整体流程小结：

```
openssl genrsa          →  private.pem（私钥，保密）
       ↓
openssl req -x509       →  chain.crt（证书，含公钥，可公开）
       ↓
./gradlew signPlugin    →  your-plugin-signed.zip（签名后的插件）
       ↓
./gradlew publishPlugin →  上传到 Marketplace
```

---

## 5. 获取 Marketplace Token

1. 登录 [JetBrains Marketplace](https://plugins.jetbrains.com/)
2. 点击头像 → **My Profile** → **Tokens**
3. 点击 **Generate Token**，填写描述后复制 Token

```bash
export PUBLISH_TOKEN="your_token_here"
```

---

## 6. 发布插件

### 方式一：Gradle 命令发布（推荐）

```bash
./gradlew publishPlugin
```

### 方式二：手动上传

1. 进入 [https://plugins.jetbrains.com/](https://plugins.jetbrains.com/)
2. 点击头像 → **Upload plugin**
3. 填写信息并上传签名后的 zip 文件

---

## 7. 在 Marketplace 完善插件信息

发布成功后，在插件管理页面补全以下内容：

| 项目 | 说明 |
|------|------|
| **Icon** | 建议 40×40 SVG 或 PNG，圆角风格 |
| **Screenshots** | 至少 1 张，建议 1280×800 |
| **Category** | 选择合适的分类（Editor, Tools 等）|
| **Tags** | 添加相关标签提升搜索曝光 |
| **License** | 选择开源协议或商业协议 |
| **Source Code URL** | GitHub 仓库地址（可选但推荐）|

---

## 8. 审核流程

```
上传提交
   ↓
自动化检查（几分钟）- 格式、签名、兼容性校验
   ↓
人工审核（1~3 个工作日）- 首次发布需要人工审核
   ↓
发布上线（或退回修改）
```

**常见被拒原因：**

- `plugin.xml` 中描述太短或不清晰
- 没有签名或证书无效
- 兼容版本范围设置不合理
- 插件 ID 与已有插件冲突

---

## 9. 后续版本更新

```bash
# 1. 修改 build.gradle.kts 中的 version
version = "1.1.0"

# 2. 更新 plugin.xml 中的 change-notes

# 3. 构建 → 签名 → 发布
./gradlew buildPlugin signPlugin publishPlugin
```

---

## 10. GitHub Actions 自动发布

```yaml
# .github/workflows/release.yml
name: Release Plugin

on:
  push:
    tags:
      - 'v*'

jobs:
  release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Setup Java
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17

      - name: Build Plugin
        run: ./gradlew buildPlugin

      - name: Verify Plugin
        run: ./gradlew runPluginVerifier

      - name: Sign Plugin
        env:
          CERTIFICATE_CHAIN: ${{ secrets.CERTIFICATE_CHAIN }}
          PRIVATE_KEY: ${{ secrets.PRIVATE_KEY }}
          PRIVATE_KEY_PASSWORD: ${{ secrets.PRIVATE_KEY_PASSWORD }}
        run: ./gradlew signPlugin

      - name: Publish Plugin
        env:
          PUBLISH_TOKEN: ${{ secrets.PUBLISH_TOKEN }}
        run: ./gradlew publishPlugin
```

在 GitHub 仓库的 **Settings → Secrets** 中添加对应的 secret 值，推送 tag 后自动触发发布。

---

## 快速检查清单

- [ ] `plugin.xml` 中 ID 全局唯一且不会再改
- [ ] 版本号遵循语义化版本（如 1.0.0）
- [ ] `since-build` / `until-build` 范围合理
- [ ] 已运行 `runPluginVerifier` 无报错
- [ ] 插件已签名（`signPlugin`）
- [ ] Marketplace 页面填写了截图和完整描述
