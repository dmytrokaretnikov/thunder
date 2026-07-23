// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ktlint)
    jacoco
}

jacoco {
    toolVersion = "0.8.14"
}

val fileFilter =
    listOf(
        // Android boilerplate
        "**/R.class",
        "**/R\$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        // Test classes
        "**/*Test*.*",
        "android/**/*.*",
        // Generated (Room, kotlinx.serialization)
        "**/*_Impl.*",
        "**/di/**",
        "**/*\$serializer.*",
        // Compose UI — not meaningful to measure with unit tests
        "**/presentation/**",
        "**/ui/**",
        "**/*ComposableSingletons*.*",
    )

val modules =
    listOf(
        project(":app"),
        project(":core"),
        project(":feature:tasklist"),
    )

tasks.register<JacocoReport>("jacocoAggregateReport") {
    dependsOn(modules.map { "${it.path}:testDebugUnitTest" })
    group = "verification"
    description = "Aggregates JaCoCo unit test coverage from all modules."

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/html"))
    }

    sourceDirectories.setFrom(
        files(modules.map { "${it.projectDir}/src/main/java" }),
    )

    classDirectories.setFrom(
        files(
            modules.map { mod ->
                fileTree(mod.layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
                    exclude(fileFilter)
                }
            },
        ),
    )

    executionData.setFrom(
        fileTree(rootDir) {
            include(
                "**/build/jacoco/testDebugUnitTest.exec",
                "**/build/outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
            )
        },
    )
}
