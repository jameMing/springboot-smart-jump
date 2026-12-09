plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.2.1"
}

group = "com.idea.springboot"
version = "1.0.12"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2024.2.6")
        bundledPlugin("com.intellij.java")
        bundledPlugin("com.intellij.properties")
        bundledPlugin("org.jetbrains.plugins.yaml")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        name = "Spring Boot Smart Jump"
        id = "com.idea.springboot.smartjump"
        version = project.version.toString()
        vendor {
            name = "Jame"
            email = "329244119@qq.com"
        }
        ideaVersion {
            // 242 = IDEA 2024.2；不设过窄的 until-build，避免 Gradle 默认生成 until-build="242.*"
            sinceBuild = "242"
            // 覆盖至 2025.x 系列，含 IU-253；更晚的大版本需在对应 IDE 上回归后可再抬高
            untilBuild = "259.*"
        }
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}