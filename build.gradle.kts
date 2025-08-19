plugins { id("com.android.application"); kotlin("android") }
android {
  namespace = "org.fdroid.peoplegifts"
  compileSdk = 34
  defaultConfig { applicationId = "org.fdroid.peoplegifts"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "1.0.0" }
  buildTypes { release { isMinifyEnabled = false; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") } debug { isMinifyEnabled = false } }
  buildFeatures { viewBinding = true }
  packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
  kotlinOptions { jvmTarget = "17" }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17; isCoreLibraryDesugaringEnabled = true }
}
dependencies {
  implementation("androidx.core:core-ktx:1.13.1")
  implementation("androidx.appcompat:appcompat:1.7.0")
  implementation("com.google.android.material:material:1.12.0")
  implementation("androidx.recyclerview:recyclerview:1.3.2")
  implementation("androidx.activity:activity-ktx:1.9.2")
  implementation("com.google.code.gson:gson:2.11.0")
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")
}
