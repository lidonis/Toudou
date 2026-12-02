plugins {
    alias(libs.plugins.kotlin.jvm)
}

listOf("domain", "server").forEach {
    sourceSets {
        create("${it}Test") {}
    }
    configurations {
        "${it}TestImplementation" {
            extendsFrom(configurations.testImplementation.get())
        }
    }

    val newTest = tasks.register<Test>("${it}Test") {
        description = "Runs $it tests."
        group = "verification"

        testClassesDirs = sourceSets["${it}Test"].output.classesDirs
        classpath = sourceSets["${it}Test"].runtimeClasspath
        shouldRunAfter("test")
    }
    tasks.check {
        dependsOn(newTest)
    }
}

dependencies {
    testImplementation(libs.cucumber.java8)
    testImplementation(libs.cucumber.junit)
    testImplementation(libs.kotest.assertions.core)
    "domainTestImplementation"(project(":toudou-domain"))
    "serverTestImplementation"(project(":toudou-server"))
    "serverTestImplementation"(libs.ktor.server.test.host)
    "serverTestImplementation"(libs.kotest.assertions.json)
}
