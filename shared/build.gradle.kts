import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	alias(libs.plugins.kotlinMultiplatform)
	alias(libs.plugins.androidMultiplatformLibrary)
	alias(libs.plugins.composeMultiplatform)
	alias(libs.plugins.composeCompiler)
	alias(libs.plugins.kotlinxSerialization)
}

kotlin {
	listOf(
		iosArm64(),
		iosSimulatorArm64()
	).forEach { iosTarget ->
		iosTarget.binaries.framework {
			baseName = "Shared"
			isStatic = true
		}
	}

	androidLibrary {
		namespace = "dev.apercorn.typstry.shared"
		compileSdk = libs.versions.android.compileSdk.get().toInt()
		minSdk = libs.versions.android.minSdk.get().toInt()

		compilerOptions {
			jvmTarget = JvmTarget.JVM_11
		}
		androidResources {
			enable = true
		}
		withHostTest {
			isIncludeAndroidResources = true
		}
	}

	sourceSets {
		androidMain.dependencies {
			implementation(libs.compose.uiToolingPreview)
		}
		commonMain.dependencies {
			implementation(libs.compose.runtime)
			implementation(libs.compose.foundation)
			implementation(libs.compose.material3)
			implementation(libs.compose.ui)
			implementation(libs.compose.components.resources)
			implementation(libs.compose.uiToolingPreview)
			implementation(libs.androidx.lifecycle.viewmodelCompose)
			implementation(libs.androidx.lifecycle.runtimeCompose)
			implementation(libs.voyager.navigator)
			implementation(libs.voyager.tab.navigator)
			implementation(libs.haze)
			implementation(libs.haze.materials)
			implementation(libs.material.icons.extended)
			implementation(libs.kotlinx.coroutines.core)
			implementation(libs.kotlinx.serialization.json)
			implementation(libs.androidx.datastore.preferences)
			implementation(libs.datastore.okio)
			implementation(libs.okio)
			implementation(libs.filekit.core)
			implementation(libs.napier)
			implementation(libs.filekit.core)
			implementation(libs.filekit.dialogs)
			implementation(libs.filekit.dialogs.compose)
			// KodeMirror code editor
			implementation(libs.kodemirror.view)
			implementation(libs.kodemirror.basic.setup)
			implementation(libs.kodemirror.commands)
			implementation(libs.kodemirror.language)
			implementation(libs.kodemirror.lang.markdown)
			implementation(libs.kodemirror.search)
			implementation(libs.kodemirror.autocomplete)
			implementation(libs.kodemirror.lint)
			implementation(libs.kodemirror.theme.one.dark)
		}
		commonTest.dependencies {
			implementation(libs.kotlin.test)
		}
	}
}

dependencies {
	androidRuntimeClasspath(libs.compose.uiTooling)
}