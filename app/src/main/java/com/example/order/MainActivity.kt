package com.example.order

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.order.ui.theme.OrderTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * ĐOẠN CODE NÀY LÀ GÌ?
 * Đây là màn hình chính (MainActivity) của ứng dụng. Nó hiển thị danh sách toàn bộ đơn hàng 
 * được lấy từ cơ sở dữ liệu thông qua Server PHP.
 *
 * TẠI SAO CÓ ĐOẠN CODE NÀY?
 * 1. Hiển thị dữ liệu: Là trung tâm điều hướng, giúp người dùng xem danh sách, nhấn vào để sửa/xóa 
 *    hoặc nhấn nút thêm mới.
 * 2. Tự động cập nhật: Sử dụng cơ chế nhận kết quả trả về từ các màn hình khác để tự động load lại dữ liệu.
 * 3. Giao diện hiện đại (UX): Tích hợp hiệu ứng chuyển động (Animation) giúp ứng dụng chuyên nghiệp hơn.
 */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // enableEdgeToEdge: Ép giao diện hiển thị tràn màn hình (StatusBar trong suốt).
        enableEdgeToEdge()
        
        setContent {
            OrderTheme {
                // refreshTrigger: Một biến số dùng để "kích hoạt" việc tải lại danh sách.
                val refreshTrigger = remember { mutableStateOf(0) }
                
                // rememberLauncherForActivityResult: Công cụ hiện đại để khởi chạy màn hình khác 
                // và lắng nghe khi màn hình đó đóng lại (thay thế startActivityForResult cũ).
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { 
                    // Khi quay lại từ màn hình Thêm/Sửa, tăng trigger để tự động gọi lại API.
                    refreshTrigger.value++ 
                }

                OrderListScreen(
                    refreshTrigger = refreshTrigger.value,
                    onAddNewClick = {
                        // Mở màn hình Thêm mới
                        launcher.launch(Intent(this, AddNewActivity::class.java))
                    },
                    onOrderClick = { order ->
                        // Mở màn hình Cập nhật và gửi dữ liệu đơn hàng đi kèm qua Intent
                        val intent = Intent(this, UpdateActivity::class.java).apply {
                            putExtra("order_id", order.id)
                            putExtra("product_name", order.product_name)
                            putExtra("customer_name", order.customer_name)
                        }
                        launcher.launch(intent)
                    }
                )
            }
        }
    }
}

/**
 * Màn hình hiển thị danh sách đơn hàng.
 * @param refreshTrigger Biến theo dõi để tải lại dữ liệu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(refreshTrigger: Int, onAddNewClick: () -> Unit, onOrderClick: (Order) -> Unit) {
    // Biến trạng thái lưu trữ danh sách đơn hàng
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    // scrollBehavior: Điều khiển hiệu ứng của thanh tiêu đề khi người dùng cuộn danh sách.
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val indigo = Color(0xFF3F51B5)
    val lightPurple = Color(0xFFEDE7F6)

    // Hàm thực hiện gọi API lấy dữ liệu từ Server
    fun loadOrders() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                // delay(500): Giả lập độ trễ để người dùng thấy hiệu ứng Loading mượt mà.
                delay(500)
                orders = RetrofitClient.instance.getOrders()
            } catch (e: Exception) {
                errorMessage = e.localizedMessage
            } finally {
                isLoading = false
            }
        }
    }

    // LaunchedEffect: Tự động chạy mỗi khi refreshTrigger thay đổi.
    LaunchedEffect(refreshTrigger) { loadOrders() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            // LargeTopAppBar: Thanh tiêu đề lớn, có thể co giãn khi cuộn.
            LargeTopAppBar(
                title = {
                    Column {
                        Text("Đơn Hàng", fontWeight = FontWeight.Black, fontSize = 32.sp)
                        AnimatedVisibility(visible = orders.isNotEmpty()) {
                            Text(
                                "${orders.size} mục đang quản lý",
                                style = MaterialTheme.typography.labelMedium,
                                color = indigo
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { loadOrders() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = indigo)
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.White.copy(alpha = 0.9f)
                )
            )
        },
        floatingActionButton = {
            // ExtendedFloatingActionButton: Nút hành động nổi có cả biểu tượng và chữ.
            ExtendedFloatingActionButton(
                onClick = onAddNewClick,
                containerColor = indigo,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Tạo Mới") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(lightPurple, Color.White)))
            .padding(padding)
        ) {
            // AnimatedContent: Hiệu ứng chuyển cảnh mượt mà giữa các trạng thái Loading/Error/List.
            AnimatedContent(
                targetState = Triple(isLoading, errorMessage, orders),
                transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(400)) },
                label = "StateTransition"
            ) { (loading, error, list) ->
                when {
                    loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = indigo, strokeWidth = 4.dp)
                        }
                    }
                    error != null -> {
                        ErrorView(error) { loadOrders() }
                    }
                    list.isEmpty() -> {
                        EmptyView()
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Hiển thị danh sách kèm hiệu ứng Staggered (xuất hiện lần lượt).
                            itemsIndexed(list) { index, order ->
                                var isVisible by remember { mutableStateOf(false) }
                                LaunchedEffect(Unit) { 
                                    delay(index * 100L) // Từng item hiện sau nhau 100ms
                                    isVisible = true 
                                }
                                
                                AnimatedVisibility(
                                    visible = isVisible,
                                    enter = slideInHorizontally(initialOffsetX = { -100 }) + fadeIn(tween(500))
                                ) {
                                    OrderItemCardModern(order, indigo, onClick = { onOrderClick(order) })
                                }
                            }
                            item { Spacer(modifier = Modifier.height(100.dp)) }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Thành phần hiển thị chi tiết một đơn hàng trong danh sách.
 */
@Composable
fun OrderItemCardModern(order: Order, accentColor: Color, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // animateFloatAsState: Tạo hiệu ứng thu nhỏ (Scale) khi người dùng nhấn tay vào thẻ.
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "Scale")

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Tắt hiệu ứng gợn sóng mặc định để dùng hiệu ứng Scale thủ công
                onClick = onClick
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isPressed) 2.dp else 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Hiển thị Icon sản phẩm trong một vòng tròn màu nhạt
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, null, tint = accentColor, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.product_name ?: "Sản phẩm không tên",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1C1E)
                    )
                    Text("Mã vận đơn: #${order.id}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                // Hiển thị ngày đặt hàng trong một Badge nhỏ
                Badge(containerColor = accentColor.copy(alpha = 0.1f), contentColor = accentColor) {
                    Text(order.date_ordered?.split(" ")?.get(0) ?: "N/A", modifier = Modifier.padding(4.dp))
                }
            }
            
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = order.customer_name ?: "Khách vãng lai",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray)
            }
        }
    }
}

/**
 * Giao diện khi danh sách trống.
 */
@Composable
fun EmptyView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.DateRange, null, modifier = Modifier.size(100.dp), tint = Color.LightGray.copy(alpha = 0.5f))
        Text("Kho đơn hàng đang trống", fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

/**
 * Giao diện hiển thị khi có lỗi kết nối mạng.
 */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Warning, null, modifier = Modifier.size(64.dp), tint = Color.Red.copy(alpha = 0.3f))
        Text("Không thể tải dữ liệu", fontWeight = FontWeight.ExtraBold)
        Text(message, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        Button(onClick = onRetry, modifier = Modifier.padding(top = 24.dp)) { Text("Thử lại ngay") }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMain() {
    OrderTheme {
        OrderListScreen(0, {}, {})
    }
}
