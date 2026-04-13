package com.example.order

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

/*
 * ĐOẠN CODE NÀY LÀ GÌ?
 * Đây là một "Interface" dùng để định nghĩa các cổng kết nối (API) giữa ứng dụng Android và máy chủ PHP.
 * Nó đóng vai trò như một bản thiết kế để thư viện Retrofit biết cần gọi địa chỉ nào và gửi/nhận dữ liệu gì.
 *
 * TẠI SAO CÓ ĐOẠN CODE NÀY?
 * 1. Để kết nối với Cơ sở dữ liệu: Android không thể trực tiếp truy cập vào Database, nó phải thông qua các file PHP này.
 * 2. Để quản lý tập trung: Gom tất cả các thao tác Lấy, Thêm, Sửa, Xóa vào một nơi cho dễ quản lý.
 * 3. Hỗ trợ bất đồng bộ: Sử dụng từ khóa 'suspend' để các lệnh gọi mạng không làm đứng máy người dùng.
 */
interface ApiService {

    /**
     * Lấy danh sách tất cả các đơn hàng.
     * @GET: Phương thức lấy dữ liệu từ Server.
     */
    @GET("order/get_order.php")
    suspend fun getOrders(): List<Order>

    /**
     * Thêm một đơn hàng mới vào hệ thống.
     * @FormUrlEncoded: Mã hóa dữ liệu gửi đi giống như một biểu mẫu (Form).
     * @POST: Gửi dữ liệu mới lên máy chủ để xử lý.
     * @Field: Khai báo các tên biến sẽ gửi lên PHP (phải khớp với $_POST['...']).
     */
    @FormUrlEncoded
    @POST("order/add_order.php")
    suspend fun addOrder(
        @Field("product_name") productName: String,
        @Field("customer_name") customerName: String
    ): AddOrderResponse

    /**
     * Cập nhật thông tin của một đơn hàng dựa trên ID.
     */
    @FormUrlEncoded
    @POST("order/update_order.php")
    suspend fun updateOrder(
        @Field("id") id: Int,
        @Field("product_name") productName: String,
        @Field("customer_name") customerName: String
    ): AddOrderResponse

    /**
     * Xóa một đơn hàng khỏi hệ thống dựa trên ID.
     */
    @FormUrlEncoded
    @POST("order/delete_order.php")
    suspend fun deleteOrder(
        @Field("id") id: Int
    ): AddOrderResponse
}

/**
 * Lớp dữ liệu đại diện cho phản hồi từ máy chủ sau các lệnh Thêm/Sửa/Xóa.
 */
data class AddOrderResponse(val status: String)
