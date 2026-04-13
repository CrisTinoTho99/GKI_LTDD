package com.example.order

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/*
 * ĐOẠN CODE NÀY LÀ GÌ?

 *
 * TẠI SAO CÓ ĐOẠN CODE NÀY?
 * 1. Cấu hình tập trung: Giúp quản lý địa chỉ Server (BASE_URL) và các thiết lập mạng ở một nơi duy nhất.
 * 2. Tối ưu hiệu năng: Sử dụng cơ chế khởi tạo trễ (lazy) để tiết kiệm bộ nhớ, chỉ khi nào cần gọi API thì mới khởi tạo.
 * 3. Hỗ trợ Debug: Tích hợp bộ ghi nhật ký (Logging) để lập trình viên có thể soi được dữ liệu JSON trả về trong Logcat.
 *
 * GIẢI THÍCH CÚ PHÁP:
 * - object RetrofitClient: Tạo một Singleton, đảm bảo trong cả app chỉ có 1 bộ điều khiển mạng duy nhất.
 * - BASE_URL: Địa chỉ gốc của máy chủ. "10.0.2.2" là địa chỉ đặc biệt để máy ảo Android truy cập vào localhost của máy tính.
 * - HttpLoggingInterceptor: Công cụ "soi" dữ liệu mạng. Level.BODY nghĩa là in ra toàn bộ nội dung gửi và nhận.
 * - OkHttpClient: Bộ máy thực thi việc gửi các gói tin HTTP.
 * - by lazy: Chỉ khởi tạo biến 'instance' khi nó được gọi lần đầu tiên (giúp app mở nhanh hơn).
 * - addConverterFactory: Sử dụng GSON để tự động chuyển dữ liệu từ chuỗi JSON sang các đối tượng Kotlin (Data Class).
 */

/*
Đây là một Singleton object (đối tượng duy nhất) dùng để cấu hình và khởi tạo thư viện Retrofit.
 * Nó đóng vai trò là "trạm phát tín hiệu" chính để kết nối ứng dụng Android với máy chủ.
 */
object RetrofitClient {
    // Địa chỉ IP của Server (XAMPP)
    private const val BASE_URL = "http://10.0.2.2/"

    // Cấu hình bộ ghi nhật ký cho yêu cầu mạng
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Xem TOÀN BỘ nội dung trả về trong Logcat
    }

    // Khởi tạo Client thực thi mạng với bộ Log đi kèm
    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    /**
     * Biến instance dùng để gọi các hàm trong ApiService.
     * Cách dùng: RetrofitClient.instance.getOrders()
     */

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client) // Gán client đã có log vào đây
            .addConverterFactory(GsonConverterFactory.create()) // Chuyển JSON -> Object
            .build()
            .create(ApiService::class.java)
    }
}
