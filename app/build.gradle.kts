/*
 * ĐOẠN CODE NÀY LÀ GÌ?
 * Đây là file cấu hình cấp độ Module (app). Nó định nghĩa cách ứng dụng được biên dịch, 
 * đóng gói và các thư viện (dependencies) mà ứng dụng cần để hoạt động.
 *
 * TẠI SAO CÓ ĐOẠN CODE NÀY?
 * 1. Cấu hình SDK: Xác định phiên bản Android tối thiểu (minSdk) và phiên bản biên dịch (compileSdk).
 * 2. Quản lý thư viện: Khai báo các công cụ như Retrofit (mạng), Compose (giao diện) để Gradle tự động tải về.
 * 3. Thiết lập Java/Kotlin: Đảm bảo mã nguồn được biên dịch đúng với phiên bản ngôn ngữ mong muốn (Java 17).
 */

plugins {
    // Plugin dành cho ứng dụng Android
    alias(libs.plugins.android.application)
    // Plugin hỗ trợ ngôn ngữ Kotlin cho Android
    id("org.jetbrains.kotlin.android")
    // Plugin hỗ trợ Jetpack Compose (giao diện hiện đại)
    alias(libs.plugins.kotlin.compose)
}

android {
    // Định danh duy nhất cho code của bạn trong hệ thống
    namespace = "com.example.order"
    // compileSdk 36: Dùng công cụ mới nhất để biên dịch code
    compileSdk = 36

    defaultConfig {
        // ID duy nhất của app trên Google Play
        applicationId = "com.example.order"
        // minSdk 24: App có thể cài trên điện thoại từ Android 7.0 trở lên
        minSdk = 24
        // targetSdk 35: App được tối ưu hóa cho Android 15
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Cấu hình khi xuất bản app (minify = thu gọn code)
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // Ép kiểu biên dịch sang Java 17 để đồng bộ với thư viện hiện đại
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    // Cấu hình Kotlin sử dụng máy ảo Java 17
    kotlinOptions {
        jvmTarget = "17"
    }
    
    // Bật tính năng Jetpack Compose cho dự án
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Nhóm thư viện cốt lõi của Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    
    // Nhóm thư viện Jetpack Compose UI
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // Nhóm thư viện kết nối mạng và xử lý JSON
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    // logging-interceptor: Công cụ in dữ liệu mạng ra Logcat để dễ debug
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Các thư viện phục vụ việc viết code Test (kiểm thử)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
