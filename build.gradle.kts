//import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
//    id("org.jetbrains.kotlin.jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.5.0"
}

group = "com.codenow"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    intellijPlatform {
//        插件将基于 IntelliJ IDEA Community Edition (IC) 的 2022.3 版本 进行构建。
        create("IC", "2025.2")
//        添加 IntelliJ 平台自带的测试框架依赖，用于编写和运行插件的单元测试或 UI 测试。
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
//        声明你的插件 依赖于 IntelliJ 自带的 Java 插件（即 com.intellij.java）。
//        这意味着：
//        你的插件可以使用 Java 插件提供的 API（如 PSI、代码分析等）。
//        用户安装你的插件时，必须在其 IDE 中启用 Java 支持（通常在 IDEA 中默认启用）。
        bundledPlugin("com.intellij.java")
        bundledPlugin("com.intellij.modules.json")
        bundledPlugin("org.intellij.groovy")
    }
    implementation("com.alibaba.fastjson2:fastjson2:2.0.53")
//    implementation("org.java-websocket:Java-WebSocket:1.5.4")
    implementation("cn.hutool:hutool-all:5.8.42")
    implementation("org.codehaus.groovy:groovy:3.0.22")
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "223"
        }

        changeNotes = """
      init
    """.trimIndent()
    }
}

tasks {
    //  Java 编译设置
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    // Kotlin 编译设置
//    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
//        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
//    }

    signPlugin {
        certificateChain.set(file("chain.crt").readText())
        privateKey.set(file("private.pem").readText())
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
        // channels.set(listOf("beta"))  // 发布到 beta 频道，默认是 stable
    }
}
