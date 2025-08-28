package com.example.posapp.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.posapp.api.OrderRequest
import com.example.posapp.api.RetrofitClient
import com.example.posapp.model.Order
import com.example.posapp.model.Product
import kotlinx.coroutines.delay
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun PosScreen() {
    val context = LocalContext.current

    var products by remember { mutableStateOf(listOf<Product>()) }
    var orders by remember { mutableStateOf(listOf<Order>()) }
    var loadingProducts by remember { mutableStateOf(false) }
    var loadingOrders by remember { mutableStateOf(false) }

    // Quantity map
    val productQty = remember { mutableStateMapOf<Int, Int>() }

    // 🛒 Local Cart
    var cart by remember { mutableStateOf(mutableListOf<Pair<Product, Int>>()) }

    // Load products
    LaunchedEffect(Unit) {
        loadingProducts = true
        RetrofitClient.instance.getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                loadingProducts = false
                if (response.isSuccessful) {
                    products = response.body() ?: emptyList()
                    products.forEach { p -> productQty[p.id] = 1 }
                } else Toast.makeText(context, "Failed to load products", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                loadingProducts = false
                Toast.makeText(context, "Error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun loadOrders() {
        loadingOrders = true
        RetrofitClient.instance.getOrders().enqueue(object : Callback<List<Order>> {
            override fun onResponse(call: Call<List<Order>>, response: Response<List<Order>>) {
                loadingOrders = false
                if (response.isSuccessful) {
                    orders = response.body()?.filter { it.status.lowercase() != "served" } ?: emptyList()
                }
            }

            override fun onFailure(call: Call<List<Order>>, t: Throwable) {
                loadingOrders = false
                Toast.makeText(context, "Orders load error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    LaunchedEffect(Unit) {
        while (true) {
            loadOrders()
            delay(3000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0))
            .padding(12.dp)
    ) {
        Text(
            "🍽 POS - Order Screen",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3436)
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Products Section
        Text("Products", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        if (loadingProducts) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, false)) {
                items(products) { p ->
                    var qty by remember { mutableStateOf(productQty[p.id] ?: 1) }
                    val total = remember(qty) { p.price.toDouble() * qty.toDouble() }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFffecd2),
                                            Color(0xFFfcb69f)
                                        )
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Product image
                                Image(
                                    painter = rememberAsyncImagePainter(p.image),
                                    contentDescription = p.name,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .background(Color.LightGray, RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("₹${p.price}", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF636e72))
                                    Text(
                                        "Total: ₹${String.format("%.2f", total)}",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFd63031)
                                    )
                                }

                                // Quantity selector
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = { if (qty > 1) { qty--; productQty[p.id] = qty } },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2d3436), contentColor = Color.White),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.size(36.dp)
                                    ) { Text("-", fontWeight = FontWeight.Bold) }

                                    Text(qty.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))

                                    Button(
                                        onClick = { qty++; productQty[p.id] = qty },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2d3436), contentColor = Color.White),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.size(36.dp)
                                    ) { Text("+", fontWeight = FontWeight.Bold) }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Add to Cart (not direct order)
                                Button(
                                    onClick = {
                                        cart.add(Pair(p, qty))
                                        Toast.makeText(context, "${p.name} x$qty added to cart", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0984e3), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Add")
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Place Order Button
        if (cart.isNotEmpty()) {
            Button(
                onClick = {
                    cart.forEach { (product, qty) ->
                        RetrofitClient.instance.submitOrder(OrderRequest(product.id, qty))
                            .enqueue(object : Callback<com.example.posapp.model.OrderResponse> {
                                override fun onResponse(
                                    call: Call<com.example.posapp.model.OrderResponse>,
                                    response: Response<com.example.posapp.model.OrderResponse>
                                ) {
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Order placed", Toast.LENGTH_SHORT).show()
                                        loadOrders()
                                    }
                                }

                                override fun onFailure(call: Call<com.example.posapp.model.OrderResponse>, t: Throwable) {
                                    Toast.makeText(context, "Order error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            })
                    }
                    cart.clear()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00b894), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Place Order 🛒", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Orders Section
        Text("Live Orders", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        if (loadingOrders && orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, true)) {
                items(orders) { o ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFffecd2),
                                            Color(0xFFfcb69f)
                                        )
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = rememberAsyncImagePainter(o.image),
                                    contentDescription = o.name,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(Color.White, RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Order #${o.id}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${o.name} x${o.quantity}", style = MaterialTheme.typography.bodyMedium)
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (o.status.lowercase()) {
                                        "pending" -> Color(0xFFFFC048)
                                        "preparing" -> Color(0xFF74b9ff)
                                        "ready" -> Color(0xFF55efc4)
                                        "completed" -> Color(0xFF00b894)
                                        else -> Color.LightGray
                                    },
                                    tonalElevation = 2.dp,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        o.status.uppercase(),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
