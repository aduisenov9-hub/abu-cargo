package com.abucargo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF11100E)
private val Panel = Color(0xFF24211B)
private val Gold = Color(0xFFD7AD55)
private val Cream = Color(0xFFF5EEDC)
private val Muted = Color(0xFFB8AD98)
private val Line = Color(0xFF51452F)

data class Product(
    val id: Int, val name: String, val price: Int, val category: String,
    val emoji: String, val description: String
)

data class CargoOrder(
    val id: String, val productName: String, val amount: Int,
    val status: String, val tracking: String
)

private val initialProducts = listOf(
    Product(1, "Эркектердин спорттук бут кийими", 574, "Бут кийим", "👟", "Күнүмдүк кийүүгө ылайыктуу спорттук бут кийим."),
    Product(2, "Тоого арналган көз айнек", 495, "Аксессуар", "🕶️", "Күндөн коргоочу көз айнек."),
    Product(3, "Аялдардын узун жеңдүү футболкасы", 139, "Кийим", "👚", "Жумшак кездемеден тигилген футболка."),
    Product(4, "Гиалурон косметика топтому", 350, "Сулуулук", "🧴", "Косметикалык каражаттардын үлгү топтому."),
    Product(5, "Күнүмдүк сумка", 420, "Сумкалар", "👜", "Күнүмдүк колдонууга арналган сумка."),
    Product(6, "Үй үчүн LED чырак", 210, "Үй буюмдары", "💡", "Үйгө арналган LED чырак."),
    Product(7, "Зымсыз кулакчын", 690, "Электроника", "🎧", "Зымсыз кулакчындын үлгүсү."),
    Product(8, "Балдар рюкзагы", 380, "Балдар", "🎒", "Мектепке жана сейилдөөгө арналган рюкзак."),
    Product(9, "Кол саат", 520, "Аксессуар", "⌚", "Күнүмдүк стилдеги кол саат."),
    Product(10, "Ашкана идиштери", 310, "Үй буюмдары", "🍽️", "Ашкана үчүн идиштер топтому."),
    Product(11, "Спорттук футболка", 260, "Кийим", "👕", "Спортко жана күнүмдүк кийүүгө ылайыктуу."),
    Product(12, "Косметикалык баштык", 180, "Сумкалар", "👝", "Майда буюмдарды сактоого арналган баштык.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AbuCargoApp() }
    }
}

@Composable
fun AbuCargoApp() {
    var lang by remember { mutableStateOf("KY") }
    var tab by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf("Баары") }
    var search by remember { mutableStateOf("") }
    var products by remember { mutableStateOf(initialProducts) }
    val cart = remember { mutableStateMapOf<Int, Int>() }
    val favorites = remember { mutableStateListOf<Int>() }
    val orders = remember { mutableStateListOf<CargoOrder>() }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var tracking by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Каракол") }
    var rate by remember { mutableStateOf("250") }
    var newProductName by remember { mutableStateOf("") }
    var newProductPrice by remember { mutableStateOf("") }
    var newProductCategory by remember { mutableStateOf("Кийим") }
    var adminMode by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val ky = lang == "KY"
    val categories = listOf("Баары", "Кийим", "Бут кийим", "Сулуулук", "Сумкалар", "Электроника", "Аксессуар", "Үй буюмдары", "Балдар")
    val visibleProducts = products.filter {
        (category == "Баары" || it.category == category) &&
        (search.isBlank() || it.name.contains(search, ignoreCase = true))
    }
    val cartCount = cart.values.sum()
    val cartTotal = cart.entries.sumOf { (id, count) -> (products.find { it.id == id }?.price ?: 0) * count }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, onPrimary = Ink, background = Ink, surface = Panel,
        onBackground = Cream, onSurface = Cream, secondary = Gold
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val labels = if (ky) listOf("Маркет", "Сакталган", "Себет", "Жүктөр", "Профиль")
                                 else listOf("Маркет", "Избранное", "Корзина", "Грузы", "Профиль")
                    val symbols = listOf("▦", "♡", "🛒", "▣", "●")
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index; selectedProduct = null },
                            icon = { Text(if (index == 2 && cartCount > 0) "🛒 $cartCount" else symbols[index], color = Gold) },
                            label = { Text(label, fontSize = 9.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold, selectedTextColor = Gold,
                                indicatorColor = Color(0xFF493A1F),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header(lang = lang, onLanguage = { lang = if (ky) "RU" else "KY" })
                if (selectedProduct != null) {
                    ProductDetails(
                        product = selectedProduct!!,
                        isFavorite = favorites.contains(selectedProduct!!.id),
                        onFavorite = {
                            val id = selectedProduct!!.id
                            if (favorites.contains(id)) favorites.remove(id) else favorites.add(id)
                        },
                        onAdd = {
                            val id = selectedProduct!!.id
                            cart[id] = (cart[id] ?: 0) + 1
                            message = if (ky) "Себетке кошулду" else "Добавлено в корзину"
                        },
                        onBack = { selectedProduct = null }, ky = ky
                    )
                } else when (tab) {
                    0 -> Marketplace(
                        ky, categories, category, { category = it }, search, { search = it },
                        visibleProducts, { selectedProduct = it }
                    )
                    1 -> {
                        SimpleTitle(if (ky) "Сакталган товарлар" else "Избранное")
                        val favProducts = products.filter { favorites.contains(it.id) }
                        if (favProducts.isEmpty()) EmptyText(if (ky) "Азырынча сакталган товар жок." else "Пока нет избранных товаров.")
                        else ProductGrid(favProducts) { selectedProduct = it }
                    }
                    2 -> CartScreen(
                        ky, products, cart, cartTotal,
                        onPlus = { id -> cart[id] = (cart[id] ?: 0) + 1 },
                        onMinus = { id -> val n = (cart[id] ?: 0) - 1; if (n <= 0) cart.remove(id) else cart[id] = n },
                        onCheckout = {
                            if (cart.isEmpty()) message = if (ky) "Себет бош" else "Корзина пуста"
                            else tab = 5
                        }
                    )
                    3 -> CargoScreen(ky, orders, tracking, { tracking = it })
                    4 -> ProfileScreen(
                        ky, customerName, { customerName = it }, phone, { phone = it },
                        city, { city = it }, onAdmin = { adminMode = true }
                    )
                    else -> CheckoutScreen(
                        ky, customerName, { customerName = it }, phone, { phone = it },
                        city, { city = it }, cartTotal,
                        onConfirm = {
                            if (customerName.isBlank() || phone.isBlank()) {
                                message = if (ky) "Атыңызды жана телефонуңузду жазыңыз" else "Введите имя и телефон"
                            } else {
                                val orderId = "ABU-${1000 + orders.size + 1}"
                                orders.add(CargoOrder(orderId, "${cartCount} товар", cartTotal, "Заказ кабыл алынды", orderId))
                                cart.clear()
                                tracking = orderId
                                message = if (ky) "Заказ демо катары түзүлдү: $orderId" else "Демо-заказ создан: $orderId"
                                tab = 3
                            }
                        }
                    )
                }
            }
        }

        if (adminMode) {
            AlertDialog(
                onDismissRequest = { adminMode = false },
                containerColor = Panel,
                title = { Text(if (ky) "Администратор (демо)" else "Администратор (демо)", color = Gold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (ky) "1 кг жеткирүү баасы (сом)" else "Цена доставки за 1 кг (сом)", color = Cream)
                        OutlinedTextField(rate, { rate = it }, label = { Text("сом") }, singleLine = true)
                        Text(if (ky) "Жаңы товар кошуу" else "Добавить товар", color = Gold, fontWeight = FontWeight.Bold)
                        OutlinedTextField(newProductName, { newProductName = it }, label = { Text(if (ky) "Товардын аты" else "Название товара") }, singleLine = true)
                        OutlinedTextField(newProductPrice, { newProductPrice = it }, label = { Text(if (ky) "Баасы (сом)" else "Цена (сом)") }, singleLine = true)
                        OutlinedTextField(newProductCategory, { newProductCategory = it }, label = { Text(if (ky) "Категория" else "Категория") }, singleLine = true)
                        Text(if (ky) "Бул башкаруу телефонуңдагы демо гана; онлайнга сакталбайт." else "Это локальная демо-панель; онлайн данные не сохраняются.", color = Muted, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val p = newProductPrice.toIntOrNull()
                        if (newProductName.isNotBlank() && p != null) {
                            products = products + Product((products.maxOfOrNull { it.id } ?: 0) + 1, newProductName, p, newProductCategory, "📦", "Администратор кошкон демо товар.")
                            newProductName = ""; newProductPrice = ""
                        }
                        adminMode = false
                    }) { Text(if (ky) "Сактоо" else "Сохранить", color = Gold) }
                },
                dismissButton = { TextButton(onClick = { adminMode = false }) { Text(if (ky) "Жабуу" else "Закрыть", color = Muted) } }
            )
        }
        if (message.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { message = "" },
                confirmButton = { TextButton(onClick = { message = "" }) { Text("OK", color = Gold) } },
                title = { Text("ABU CARGO", color = Gold) },
                text = { Text(message, color = Cream) },
                containerColor = Panel
            )
        }
    }
}

@Composable
private fun Header(lang: String, onLanguage: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Ink).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("ABU CARGO", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text(if (lang == "KY") "Кытайдан Кыргызстанга" else "Из Китая в Кыргызстан", color = Muted, fontSize = 11.sp)
        }
        TextButton(onClick = onLanguage) { Text("$lang  ⇄", color = Gold, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun Marketplace(
    ky: Boolean, categories: List<String>, category: String, onCategory: (String) -> Unit,
    search: String, onSearch: (String) -> Unit, products: List<Product>, onProduct: (Product) -> Unit
) {
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            categories.take(6).forEach { c ->
                FilterChip(
                    selected = category == c, onClick = { onCategory(c) },
                    label = { Text(c, fontSize = 10.sp, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold, selectedLabelColor = Ink,
                        labelColor = Cream, containerColor = Panel
                    )
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                .background(Panel, RoundedCornerShape(26.dp)).padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⌕", color = Gold, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = search, onValueChange = onSearch, modifier = Modifier.weight(1f),
                singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Cream, fontSize = 14.sp),
                decorationBox = { inner ->
                    if (search.isEmpty()) Text(if (ky) "Товар издөө" else "Найти товар", color = Muted)
                    inner()
                }
            )
        }
        Text(if (ky) "Сунушталган товарлар" else "Рекомендуемые товары",
            color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 4.dp))
        ProductGrid(products, onProduct)
    }
}

@Composable
private fun ProductGrid(products: List<Product>, onProduct: (Product) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(products) { product ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onProduct(product) },
                shape = RoundedCornerShape(13.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column {
                    Box(Modifier.fillMaxWidth().height(132.dp).background(Color(0xFF393126)), contentAlignment = Alignment.Center) {
                        Text(product.emoji, fontSize = 55.sp)
                        Text("ABU CARGO", color = Gold.copy(alpha = .7f), fontSize = 9.sp,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp))
                    }
                    Column(Modifier.padding(9.dp)) {
                        Text("${product.price} сом", color = Gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(product.name, color = Cream, fontSize = 12.sp, minLines = 2, maxLines = 2)
                        Text(product.category, color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetails(
    product: Product, isFavorite: Boolean, onFavorite: () -> Unit,
    onAdd: () -> Unit, onBack: () -> Unit, ky: Boolean
) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("‹  ${if (ky) "Артка" else "Назад"}", color = Gold, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(220.dp).background(Panel, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
            Text(product.emoji, fontSize = 90.sp)
        }
        Spacer(Modifier.height(15.dp))
        Text(product.name, color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("${product.price} сом", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(product.description, color = Muted)
        Spacer(Modifier.height(18.dp))
        OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth()) {
            Text(if (isFavorite) "♥  ${if (ky) "Сакталган" else "В избранном"}" else "♡  ${if (ky) "Сүйүктүүлөргө кошуу" else "В избранное"}", color = Gold)
        }
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
            Text(if (ky) "Себетке кошуу" else "Добавить в корзину", color = Ink)
        }
        Text(if (ky) "Баалар жана товарлар азырынча демо үчүн берилген." else "Цены и товары пока демонстрационные.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun CartScreen(
    ky: Boolean, products: List<Product>, cart: Map<Int, Int>, total: Int,
    onPlus: (Int) -> Unit, onMinus: (Int) -> Unit, onCheckout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SimpleTitle(if (ky) "Себет" else "Корзина")
        if (cart.isEmpty()) EmptyText(if (ky) "Себетиңиз азырынча бош." else "Корзина пока пуста.")
        else {
            LazyColumn(Modifier.weight(1f)) {
                items(cart.keys.toList().size) { index ->
                    val id = cart.keys.toList()[index]
                    val product = products.find { it.id == id }
                    if (product != null) Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Panel, RoundedCornerShape(12.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(product.emoji, fontSize = 30.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, color = Cream, fontSize = 13.sp)
                            Text("${product.price} сом", color = Gold, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { onMinus(id) }) { Text("−", color = Gold) }
                        Text("${cart[id]}", color = Cream)
                        TextButton(onClick = { onPlus(id) }) { Text("+", color = Gold) }
                    }
                }
            }
            Text("${if (ky) "Жалпы сумма" else "Итого"}: $total сом", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                Text(if (ky) "Заказды улантуу" else "Оформить заказ", color = Ink)
            }
        }
    }
}

@Composable
private fun CheckoutScreen(
    ky: Boolean, name: String, onName: (String) -> Unit, phone: String, onPhone: (String) -> Unit,
    city: String, onCity: (String) -> Unit, total: Int, onConfirm: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SimpleTitle(if (ky) "Заказ берүү" else "Оформление заказа")
        OutlinedTextField(name, onName, label = { Text(if (ky) "Атыңыз" else "Ваше имя") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, onPhone, label = { Text(if (ky) "Телефон номери" else "Номер телефона") }, modifier = Modifier.fillMaxWidth())
        Text(if (ky) "Жеткирүү шаары" else "Город доставки", color = Gold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Каракол", "Бишкек").forEach { c ->
                FilterChip(selected = city == c, onClick = { onCity(c) }, label = { Text(c) })
            }
        }
        Text("${if (ky) "Товарлардын суммасы" else "Сумма товаров"}: $total сом", color = Gold, fontWeight = FontWeight.Bold)
        Text(if (ky) "Жеткирүү акысы жана акыркы сумма оператор тарабынан такталат." else "Стоимость доставки и итоговая сумма уточняются оператором.", color = Muted, fontSize = 12.sp)
        Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
            Text(if (ky) "Заказды ырастоо" else "Подтвердить заказ", color = Ink)
        }
    }
}

@Composable
private fun CargoScreen(ky: Boolean, orders: List<CargoOrder>, tracking: String, onTracking: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SimpleTitle(if (ky) "Жүктөрдү көзөмөлдөө" else "Отслеживание грузов")
        OutlinedTextField(
            tracking, onTracking, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (ky) "Трек-номер же заказ номери" else "Трек-номер или номер заказа") },
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        val found = orders.find { it.tracking.equals(tracking.trim(), ignoreCase = true) || it.id.equals(tracking.trim(), ignoreCase = true) }
        if (tracking.isNotBlank()) {
            if (found != null) {
                Text("${if (ky) "Заказ" else "Заказ"}: ${found.id}", color = Gold, fontWeight = FontWeight.Bold)
                Text(found.status, color = Cream)
                Text("${found.amount} сом • ${found.productName}", color = Muted)
            } else {
                Text(if (ky) "Бул номер бул телефондогу демо заказдардан табылган жок." else "Номер не найден среди демо-заказов на этом телефоне.", color = Muted)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(if (ky) "Заказдардын тарыхы" else "История заказов", color = Gold, fontWeight = FontWeight.Bold)
        if (orders.isEmpty()) EmptyText(if (ky) "Заказдарыңыз азырынча жок." else "Заказов пока нет.")
        else orders.forEach { order ->
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(12.dp)) {
                    Text(order.id, color = Gold, fontWeight = FontWeight.Bold)
                    Text(order.status, color = Cream)
                    Text("${order.amount} сом", color = Muted)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    ky: Boolean, name: String, onName: (String) -> Unit, phone: String, onPhone: (String) -> Unit,
    city: String, onCity: (String) -> Unit, onAdmin: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SimpleTitle(if (ky) "Профиль" else "Профиль")
        OutlinedTextField(name, onName, label = { Text(if (ky) "Атыңыз" else "Имя") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, onPhone, label = { Text(if (ky) "Телефон" else "Телефон") }, modifier = Modifier.fillMaxWidth())
        Text(if (ky) "Шаар: $city" else "Город: $city", color = Muted)
        Text(if (ky) "Колдоо кызматы" else "Служба поддержки", color = Gold, fontWeight = FontWeight.Bold)
        Text("0227 041575", color = Cream, fontSize = 20.sp)
        Text(if (ky) "Иш убактысы жана заказ боюнча маалыматты колдоо кызматынан тактаңыз." else "Уточняйте график и информацию о заказе в службе поддержки.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) {
            Text(if (ky) "Администратор бөлүмү (демо)" else "Раздел администратора (демо)", color = Gold)
        }
    }
}

@Composable
private fun SimpleTitle(title: String) {
    Text(title, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun EmptyText(text: String) {
    Text(text, color = Muted, modifier = Modifier.padding(vertical = 18.dp))
}
