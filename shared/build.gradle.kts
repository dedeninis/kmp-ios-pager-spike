plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.kotlin.compose)
}

kotlin {
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "Shared"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies {
      implementation(libs.cmp.runtime)
      implementation(libs.cmp.foundation)
      implementation(libs.cmp.ui)
      implementation(libs.cmp.material3)
      implementation(libs.cmp.material.icons.extended)
      implementation(libs.navigationevent.compose)
    }
  }
}
