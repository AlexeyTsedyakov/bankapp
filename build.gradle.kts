import com.google.cloud.tools.jib.gradle.JibExtension

plugins {
    java
    id("org.springframework.boot") version "4.1.1" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
    id("com.google.cloud.tools.jib") version "3.5.5" apply false
}

allprojects {
    group = "org.example"
    version = "1.0"

    repositories {
        mavenCentral()
    }
}

subprojects {
    pluginManager.apply("java")

    // Jib - сборка Docker образов
    pluginManager.apply("com.google.cloud.tools.jib")
    val imageRegistry = providers.gradleProperty("jibRegistry").orNull
    val imagePrefix = if (imageRegistry.isNullOrBlank()) "" else "${imageRegistry.trimEnd('/')}/"

    extensions.configure<JibExtension> {
        from {
            image = "public.ecr.aws/docker/library/eclipse-temurin:25-jre-alpine"
        }
        to {
            image = "${imagePrefix}bankapp-${project.name}:${project.version}"
            tags = setOf("latest")
        }
        container {
            ports = listOf("8080", "9090")
            creationTime = "USE_CURRENT_TIMESTAMP"
        }
    }

    // Отдельная конфигурация для Mockito-агента
    val mockitoAgent = configurations.create("mockitoAgent")
    dependencies {
        mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
    }

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    // Оставляем только fat-jar при сборке
    tasks.jar {
        enabled = false
    }

    // Общие настройки для всех задач типа Test (и test, и integrationTest)
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        jvmArgumentProviders.add(CommandLineArgumentProvider {
            listOf("-javaagent:${mockitoAgent.singleFile.absolutePath}")
        })
    }

    // Обычный test — без интеграционных тестов
    tasks.named<Test>("test") {
        useJUnitPlatform {
            excludeTags("integration")
        }
    }

    // Отдельная задача для интеграционных тестов
    val testSourceSet = extensions.getByType<SourceSetContainer>().named("test")
    tasks.register<Test>("integrationTest") {
        description = "Runs integration tests."
        group = LifecycleBasePlugin.VERIFICATION_GROUP

        testClassesDirs = testSourceSet.get().output.classesDirs
        classpath = testSourceSet.get().runtimeClasspath

        useJUnitPlatform {
            includeTags("integration")
        }
        shouldRunAfter(tasks.named("test"))
    }
}