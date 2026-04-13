package com.example.order

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.order.ui.theme.OrderTheme
import kotlinx.coroutines.launch

class UpdateActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val orderId = intent.getIntExtra("order_id", -1)
        val initialProductName = intent.getStringExtra("product_name") ?: ""
        val initialCustomerName = intent.getStringExtra("customer_name") ?: ""

        setContent {
            OrderTheme {
                var productName by remember { mutableStateOf(initialProductName) }
                var customerName by remember { mutableStateOf(initialCustomerName) }
                var isSubmitting by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                val indigo = Color(0xFF3F51B5)
                val bgGradient = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF5F7FF), Color.White)
                )

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("Chi Tiết Đơn Hàng", fontWeight = FontWeight.Bold) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                ) { padding ->
                    Box(modifier = Modifier.fillMaxSize().background(bgGradient).padding(padding)) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                ElevatedCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(28.dp),
                                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Text(
                                            "Mã đơn hàng: #$orderId",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = indigo
                                        )

                                        OutlinedTextField(
                                            value = productName,
                                            onValueChange = { productName = it },
                                            label = { Text("Tên sản phẩm") },
                                            leadingIcon = { Icon(Icons.Default.ShoppingCart, null, tint = indigo) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp)
                                        )

                                        OutlinedTextField(
                                            value = customerName,
                                            onValueChange = { customerName = it },
                                            label = { Text("Tên khách hàng") },
                                            leadingIcon = { Icon(Icons.Default.Person, null, tint = indigo) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Nút Cập Nhật
                            Button(
                                onClick = {
                                    if (productName.isNotEmpty() && customerName.isNotEmpty()) {
                                        scope.launch {
                                            isSubmitting = true
                                            try {
                                                val response = RetrofitClient.instance.updateOrder(orderId, productName, customerName)
                                                if (response.status == "success") {
                                                    Toast.makeText(this@UpdateActivity, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                                                    finish()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(this@UpdateActivity, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                                            } finally {
                                                isSubmitting = false
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = indigo)
                            ) {
                                Icon(Icons.Default.Edit, null)
                                Spacer(Modifier.width(8.dp))
                                Text("LƯU THAY ĐỔI", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Nút Xóa
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isSubmitting = true
                                        try {
                                            val response = RetrofitClient.instance.deleteOrder(orderId)
                                            if (response.status == "success") {
                                                Toast.makeText(this@UpdateActivity, "Đã xóa đơn hàng", Toast.LENGTH_SHORT).show()
                                                finish()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(this@UpdateActivity, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                                        } finally {
                                            isSubmitting = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.error)))
                            ) {
                                Icon(Icons.Default.Delete, null)
                                Spacer(Modifier.width(8.dp))
                                Text("XÓA ĐƠN HÀNG", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
