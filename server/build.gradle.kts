plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktor)
    alias(libs.plugins.sqldelight)
}

group = "christianzoeller.dev.matane.backend"
version = "1.0.0"

application {
    mainClass = "christianzoeller.dev.matane.backend.ApplicationKt"
}

sqldelight {
    databases {
        create("DictionaryDatabase") {
            packageName.set("christianzoeller.dev.matane.backend.db")
            dialect(libs.sqldelight.dialect.sqlite)
        }
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.logback)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.di)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.request.validation)
    implementation(libs.sqldelight.coroutines.extensions)
    implementation(libs.sqldelight.primitive.adapters)
    implementation(libs.sqldelight.sqlite.driver)

    testImplementation(libs.konsist)
    testImplementation(libs.ktor.client.content.negotiation)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

tasks.register("prepareAcceptanceServer") {
    group = "verification"
    description = "Prepares the Java launcher arguments for the seeded HTTP acceptance server."
    val acceptanceServerClasspath = sourceSets.test.get().runtimeClasspath
    val acceptanceServerArgs = layout.buildDirectory.file("acceptance/server.args")
    inputs.files(acceptanceServerClasspath)
    outputs.file(acceptanceServerArgs)

    doLast {
        val classpath = acceptanceServerClasspath.asPath
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        val argsFile = acceptanceServerArgs.get().asFile
        argsFile.parentFile.mkdirs()
        argsFile.writeText(
            "-classpath\n\"$classpath\"\n" +
                "christianzoeller.dev.matane.backend.testsupport.AcceptanceServerKt\n"
        )
    }
}
