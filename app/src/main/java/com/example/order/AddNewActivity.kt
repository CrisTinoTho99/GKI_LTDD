package com.example.order

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.order.ui.theme.OrderTheme
import kotlinx.coroutines.launch

/*

 */

class AddNewActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge: Cho phép giao diện hiển thị tràn ra cả phần thanh trạng thái và điều hướng.
        enableEdgeToEdge()
        
        setContent {
            OrderTheme {
                // remember { mutableStateOf(...) }: Cú pháp khai báo biến trạng thái. 
                // Khi giá trị này thay đổi, giao diện sẽ tự động vẽ lại (Recompose).
                var productName by remember { mutableStateOf("") }
                var customerName by remember { mutableStateOf("") }
                var isSubmitting by remember { mutableStateOf(false) } // Trạng thái đang gửi dữ liệu
                
                // rememberCoroutineScope: Tạo một phạm vi để chạy các tác vụ chạy ngầm (gọi API).
                val scope = rememberCoroutineScope()
                
                // Cấu hình hiệu ứng co giãn của thanh công cụ khi cuộn trang.
                val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                val indigo = Color(0xFF3F51B5)
                val bgGradient = Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color.White))

                // Trạng thái điều khiển việc hiện/ẩn hoạt ảnh (Animation) của thẻ nhập liệu.
                val visible = remember { mutableStateOf(false) }
                
                // LaunchedEffect(Unit): Chạy một lần duy nhất khi màn hình vừa mở.
                LaunchedEffect(Unit) { visible.value = true }

                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = {
                        LargeTopAppBar(
                            title = { Text("Tạo Đơn Mới", fontWeight = FontWeight.Black) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) { // finish(): Đóng màn hình hiện tại để quay về.
                                    Icon(Icons.Default.ArrowBack, "Back", tint = indigo)
                                }
                            },
                            scrollBehavior = scrollBehavior,
                            colors = TopAppBarDefaults.largeTopAppBarColors(containerColor = Color.Transparent)
                        )
                    }
                ) { padding ->
                    Box(modifier = Modifier.fillMaxSize().background(bgGradient).padding(padding)) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState()), // Cho phép cuộn trang nếu màn hình nhỏ.
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // AnimatedVisibility: Hiệu ứng trượt và mờ dần cho thẻ nội dung.
                            AnimatedVisibility(
                                visible = visible.value,
                                enter = slideInVertically(initialOffsetY = { 400 }) + fadeIn()
                            ) {
                                ElevatedCard(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    shape = RoundedCornerShape(32.dp),
                                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                                        Text("Chi tiết đơn hàng", style = MaterialTheme.typography.titleMedium, color = indigo, fontWeight = FontWeight.Bold)
                                        
                                        // OutlinedTextField: Ô nhập liệu có đường viền bo tròn hiện đại.
                                        OutlinedTextField(
                                            value = productName,
                                            onValueChange = { productName = it },
                                            label = { Text("Sản phẩm yêu cầu") },
                                            leadingIcon = { Icon(Icons.Default.ShoppingCart, null, tint = indigo) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(20.dp),
                                            enabled = !isSubmitting, // Vô hiệu hóa khi đang gửi dữ liệu.
                                            singleLine = true
                                        )

                                        OutlinedTextField(
                                            value = customerName,
                                            onValueChange = { customerName = it },
                                            label = { Text("Tên khách hàng") },
                                            leadingIcon = { Icon(Icons.Default.Person, null, tint = indigo) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(20.dp),
                                            enabled = !isSubmitting,
                                            singleLine = true
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(48.dp))

                            // Hiệu ứng nút bấm hơi thu nhỏ lại khi đang gửi dữ liệu.
                            val buttonScale by animateFloatAsState(if (isSubmitting) 0.95f else 1f)

                            Button(
                                onClick = {
                                    if (productName.isNotEmpty() && customerName.isNotEmpty()) {
                                        // scope.launch: Bắt đầu một tiến trình chạy ngầm để không làm treo UI.
                                        scope.launch {
                                            isSubmitting = true
                                            try {
                                                // Gọi API addOrder thông qua Retrofit Client.
                                                val response = RetrofitClient.instance.addOrder(productName, customerName)
                                                if (response.status == "success") {
                                                    Toast.makeText(this@AddNewActivity, "Thành công!", Toast.LENGTH_SHORT).show()
                                                    finish() // Quay lại màn hình chính.
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(this@AddNewActivity, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                                            } finally { 
                                                isSubmitting = false // Mở khóa lại nút bấm.
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(64.dp).scale(buttonScale),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = indigo),
                                enabled = !isSubmitting
                            ) {
                                // AnimatedContent: Chuyển đổi mượt mà giữa chữ và vòng xoay Loading.
                                AnimatedContent(targetState = isSubmitting) { submitting ->
                                    if (submitting) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                                    } else {
                                        Text("XÁC NHẬN ĐẶT HÀNG", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
