package com.kariivoi.app.ui

import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.rememberAsyncImagePainter
import com.kariivoi.app.R
import com.kariivoi.app.data.AppDatabase
import com.kariivoi.app.data.AuthRepository
import com.kariivoi.app.data.MessageEntity
import com.kariivoi.app.data.PostEntity
import com.kariivoi.app.data.UserEntity
import com.kariivoi.app.ui.theme.KariiHeaderPurple
import com.kariivoi.app.ui.theme.KariiInk
import com.kariivoi.app.ui.theme.KariiMuted
import com.kariivoi.app.ui.theme.KariiPurple
import java.io.File
import kotlinx.coroutines.launch

private enum class Screen { DISCOVER, SEARCH, CREATE, MESSAGES, PROFILE }

private data class Contact(val name: String, val avatar: Int)
private val SampleContacts = listOf(
    Contact("Lily M", R.drawable.story_lily),
    Contact("Cornia", R.drawable.story_cornia),
    Contact("Kim009", R.drawable.story_kim),
    Contact("Mark07", R.drawable.story_mark)
)

@Composable
fun KariiVoiApp(database: AppDatabase, authRepository: AuthRepository) {
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }
    Box(Modifier.fillMaxSize().background(KariiInk)) {
        val user = currentUser
        if (user == null) {
            AuthGateScreen(authRepository) { currentUser = it }
        } else {
            MainScaffold(database, user, onLogout = { currentUser = null })
        }
    }
}

@Composable
private fun AuthGateScreen(authRepository: AuthRepository, onAuthenticated: (UserEntity) -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(KariiHeaderPurple, KariiInk))).padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("karii Voi", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(if (isLogin) "سجّل الدخول لمتابعة حسابك" else "أنشئ حسابك الجديد", color = KariiMuted, fontSize = 13.sp)
        Spacer(Modifier.height(28.dp))

        if (!isLogin) {
            AuthField(name, { name = it }, "الاسم الكامل")
            Spacer(Modifier.height(10.dp))
            AuthField(username, { username = it }, "اسم المستخدم")
            Spacer(Modifier.height(10.dp))
        }
        AuthField(email, { email = it }, if (isLogin) "البريد الإلكتروني أو اسم المستخدم" else "البريد الإلكتروني")
        Spacer(Modifier.height(10.dp))
        AuthField(password, { password = it }, "كلمة المرور", isPassword = true)

        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(error!!, color = Color(0xFFFF8A8A), fontSize = 12.sp)
        }

        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFD000F0), Color(0xFF9B00D8))))
                .clickable(enabled = !loading) {
                    error = null
                    loading = true
                    scope.launch {
                        val result: Result<UserEntity> = if (isLogin) {
                            authRepository.login(email, password)
                        } else {
                            authRepository.register(name, username, email, password).fold(
                                onSuccess = { authRepository.login(email, password) },
                                onFailure = { Result.failure(it) }
                            )
                        }
                        loading = false
                        result.onSuccess { onAuthenticated(it) }
                        result.onFailure { error = it.message ?: "حدث خطأ غير متوقع" }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(if (loading) "..." else if (isLogin) "تسجيل الدخول" else "إنشاء حساب", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            if (isLogin) "ليس لديك حساب؟ أنشئ حساباً جديداً" else "لديك حساب؟ سجّل الدخول",
            color = KariiPurple, fontSize = 13.sp,
            modifier = Modifier.clickable { isLogin = !isLogin; error = null }
        )
    }
}

@Composable
private fun AuthField(value: String, onChange: (String) -> Unit, placeholder: String, isPassword: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp)).background(Color(0xFF2A2430)).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
            cursorBrush = SolidColor(Color.White),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            decorationBox = { inner ->
                if (value.isEmpty()) Text(placeholder, color = KariiMuted, fontSize = 13.sp)
                inner()
            }
        )
    }
}

@Composable
private fun MainScaffold(database: AppDatabase, user: UserEntity, onLogout: () -> Unit) {
    var screen by remember { mutableStateOf(Screen.DISCOVER) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            when (screen) {
                Screen.DISCOVER -> DiscoverPage(database)
                Screen.SEARCH -> SearchPage()
                Screen.PROFILE -> ProfilePage(user, onLogout)
                Screen.CREATE -> CreatePage(database, user) { screen = Screen.DISCOVER }
                Screen.MESSAGES -> MessagesPage(database)
            }
        }
        FloatingNavigation(screen, { screen = it }, Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 10.dp))
    }
}

@Composable private fun PurpleHeader(title: String, leftIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Menu, leftDesc: String = "القائمة", rightIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.NotificationsNone, rightDesc: String = "الإشعارات", onLeftClick: () -> Unit = {}, onRightClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).height(76.dp).background(Brush.verticalGradient(listOf(KariiHeaderPurple, Color(0xFF1B0D24), KariiInk))).padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        HeaderButton(leftIcon, leftDesc, onLeftClick)
        Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        HeaderButton(rightIcon, rightDesc, onRightClick)
    }
}

@Composable private fun HeaderButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit = {}) {
    Box(Modifier.size(43.dp).clip(CircleShape).background(Color(0x665F5367)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = Color(0xFFE8E3EA), modifier = Modifier.size(22.dp))
    }
}

@Composable private fun FloatingNavigation(current: Screen, onSelect: (Screen) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 32.dp).height(62.dp).shadow(18.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)).background(Color(0xE65B5358)).padding(horizontal = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        NavIcon(Icons.Default.Home, "استكشاف", current == Screen.DISCOVER) { onSelect(Screen.DISCOVER) }
        NavIcon(Icons.Default.Search, "بحث", current == Screen.SEARCH) { onSelect(Screen.SEARCH) }
        Box(Modifier.size(51.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFE000F5), Color(0xFF9700DB)))).clickable { onSelect(Screen.CREATE) }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, "نشر منشور جديد", tint = Color.White, modifier = Modifier.size(30.dp)) }
        NavIcon(Icons.Default.ChatBubbleOutline, "الرسائل", current == Screen.MESSAGES) { onSelect(Screen.MESSAGES) }
        NavIcon(Icons.Default.Person, "الملف الشخصي", current == Screen.PROFILE) { onSelect(Screen.PROFILE) }
    }
}

@Composable private fun NavIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = if (selected) Color.White else Color(0xFFE1DCE3), modifier = Modifier.size(21.dp))
    }
}

@Composable private fun DiscoverPage(database: AppDatabase) {
    val posts by database.postDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 86.dp)) {
        item { PurpleHeader("استكشاف") }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 15.dp, end = 15.dp, top = 4.dp, bottom = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.width(58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF5A5360)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, "إضافة قصة", tint = Color.White, modifier = Modifier.size(31.dp)) }
                    Text("قصتك", color = Color.White, fontSize = 10.sp, maxLines = 1)
                }
                SampleContacts.forEach { contact ->
                    Column(Modifier.width(58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painterResource(contact.avatar), "قصة ${contact.name}", Modifier.size(58.dp).clip(CircleShape).border(2.dp, Brush.linearGradient(listOf(KariiPurple, Color(0xFFFFA24D))), CircleShape), contentScale = ContentScale.Crop)
                        Text(contact.name, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        items(posts) { post ->
            DiscoverPhotoCard(post) { updated -> scope.launch { database.postDao().update(updated) } }
        }
    }
}

@Composable private fun DiscoverPhotoCard(post: PostEntity, onUpdate: (PostEntity) -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 7.dp).height(330.dp).clip(RoundedCornerShape(26.dp))) {
        val painter = if (post.imagePath != null) rememberAsyncImagePainter(File(post.imagePath)) else painterResource(post.imageRes ?: R.drawable.post_charlotte)
        Image(painter, post.caption, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0x99000000)))))
        Column(Modifier.align(Alignment.BottomStart).padding(start = 15.dp, bottom = 17.dp).fillMaxWidth(.78f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(KariiPurple), contentAlignment = Alignment.Center) {
                    Text(post.authorName.take(1), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.padding(start = 8.dp)) { Text(post.authorName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(post.authorHandle, color = Color(0xFFD9D3D9), fontSize = 11.sp) }
            }
            Spacer(Modifier.height(8.dp)); Text(post.caption, color = Color.White, fontSize = 11.sp, maxLines = 2)
        }
        Column(Modifier.align(Alignment.CenterEnd).padding(end = 13.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = {
                val liked = !post.liked
                onUpdate(post.copy(liked = liked, likeCount = post.likeCount + if (liked) 1 else -1))
            }) { Icon(if (post.liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "إعجاب", tint = Color.White, modifier = Modifier.size(24.dp)) }
            Text(formatCount(post.likeCount), color = Color.White, fontSize = 11.sp)
        }
    }
}

private fun formatCount(count: Int): String = when {
    count >= 1000 -> "%.1fk".format(count / 1000.0)
    else -> count.coerceAtLeast(0).toString()
}

@Composable private fun SearchPage() {
    var query by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
        item { PurpleHeader("بحث") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp).clip(RoundedCornerShape(27.dp)).background(Color(0xFF594F5E)).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, "بحث", tint = Color(0xFFE1DCE4)); Spacer(Modifier.width(8.dp))
                BasicTextField(query, { query = it }, Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp), decorationBox = { inner -> if (query.isEmpty()) Text("بحث", color = Color(0xFFD0C9D2), fontSize = 12.sp); inner() })
                Box(Modifier.size(39.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Icon(Icons.Default.Tune, "فلاتر", tint = Color(0xFF343039)) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchTile(R.drawable.search_fire, "مباشر", "1.2k", "358", 210.dp)
                SearchTile(R.drawable.search_cafe, "مميز", "1.2k", "125", 210.dp)
            }
        }
        item { Text("الأكثر رواجاً", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 17.dp, top = 12.dp, bottom = 8.dp)) }
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(340.dp).clip(RoundedCornerShape(24.dp))) {
                Image(painterResource(R.drawable.trending_olivia), "منشور رائج لأوليفيا كايرا", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0xAA000000)))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) { Text("أوليفيا كايرا", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("@olivia", color = Color.LightGray, fontSize = 11.sp) }
                Column(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Favorite, "إعجابات", tint = Color.White); Text("23.5k", color = Color.White, fontSize = 11.sp); Spacer(Modifier.height(12.dp)); Icon(Icons.Default.Share, "مشاركة", tint = Color.White); Text("358", color = Color.White, fontSize = 11.sp) }
            }
        }
    }
}

@Composable private fun SearchTile(image: Int, tag: String, views: String, likes: String, height: Dp) {
    Box(Modifier.width(170.dp).height(height).clip(RoundedCornerShape(23.dp))) {
        Image(painterResource(image), tag, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x22000000), Color.Transparent, Color(0x99000000)))))
        Box(Modifier.padding(11.dp).clip(RoundedCornerShape(15.dp)).background(if (tag == "مباشر") KariiPurple else Color.Black).padding(horizontal = 12.dp, vertical = 5.dp)) { Text(tag, color = Color.White, fontSize = 10.sp) }
        Row(Modifier.align(Alignment.TopEnd).padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Visibility, "عدد المشاهدات", tint = Color.White, modifier = Modifier.size(14.dp)); Text(" $views", color = Color.White, fontSize = 10.sp) }
        Row(Modifier.align(Alignment.BottomStart).padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.FavoriteBorder, "إعجابات", tint = Color.White, modifier = Modifier.size(17.dp)); Text(" $likes   ", color = Color.White, fontSize = 11.sp) }
    }
}

@Composable private fun CreatePage(database: AppDatabase, user: UserEntity, onPosted: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var posting by remember { mutableStateOf(false) }

    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) pickedUri = uri }

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(KariiHeaderPurple, KariiInk, KariiInk)))) {
        PurpleHeader("نشر منشور", leftIcon = Icons.Default.Close, leftDesc = "إغلاق", onLeftClick = onPosted)
        Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF231C29))
                    .clickable { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                if (pickedUri != null) {
                    Image(rememberAsyncImagePainter(pickedUri), "الصورة المختارة", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, "اختيار صورة", tint = KariiMuted, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("اضغط لاختيار صورة من المعرض", color = KariiMuted, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF231C29)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(caption, { caption = it }, Modifier.fillMaxWidth(), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp), decorationBox = { inner -> if (caption.isEmpty()) Text("اكتب تعليقاً...", color = KariiMuted, fontSize = 13.sp); inner() })
            }
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFD000F0), Color(0xFF9B00D8))))
                    .clickable(enabled = pickedUri != null && !posting) {
                        val uri = pickedUri ?: return@clickable
                        posting = true
                        scope.launch {
                            val savedPath = copyImageToInternalStorage(context, uri)
                            database.postDao().insert(
                                PostEntity(authorName = user.displayName, authorHandle = "@${user.username}", imagePath = savedPath, caption = caption.ifBlank { "" })
                            )
                            posting = false
                            onPosted()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(if (posting) "..." else "نشر", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun copyImageToInternalStorage(context: android.content.Context, uri: Uri): String {
    val dir = File(context.filesDir, "posts").apply { mkdirs() }
    val outFile = File(dir, "post_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input -> outFile.outputStream().use { output -> input.copyTo(output) } }
    return outFile.absolutePath
}

@Composable private fun MessagesPage(database: AppDatabase) {
    var openThread by remember { mutableStateOf<Contact?>(null) }
    val thread = openThread
    if (thread != null) {
        ChatThreadScreen(database, thread) { openThread = null }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
            item { PurpleHeader("الرسائل") }
            items(SampleContacts) { contact ->
                Row(
                    Modifier.fillMaxWidth().clickable { openThread = contact }.padding(horizontal = 17.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(contact.avatar), contact.name, Modifier.size(52.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(contact.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("اضغط لبدء محادثة", color = KariiMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable private fun ChatThreadScreen(database: AppDatabase, contact: Contact, onBack: () -> Unit) {
    val messages by remember(contact.name) { database.messageDao().observeThread(contact.name) }.collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        PurpleHeader(contact.name, leftIcon = Icons.Default.ArrowBack, leftDesc = "رجوع", onLeftClick = onBack)
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp), contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { message -> ChatBubble(message) }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(23.dp)).background(Color(0xFF231C29)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(text, { text = it }, Modifier.fillMaxWidth(), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp), decorationBox = { inner -> if (text.isEmpty()) Text("اكتب رسالة...", color = KariiMuted, fontSize = 13.sp); inner() })
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = {
                if (text.isNotBlank()) {
                    val toSend = text
                    text = ""
                    scope.launch { database.messageDao().insert(MessageEntity(peerName = contact.name, peerAvatarRes = contact.avatar, mine = true, text = toSend)) }
                }
            }) { Icon(Icons.Default.Send, "إرسال", tint = KariiPurple) }
        }
    }
}

@Composable private fun ChatBubble(message: MessageEntity) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier.widthIn(max = 260.dp).clip(RoundedCornerShape(18.dp))
                .background(if (message.mine) KariiPurple else Color(0xFF302A36))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) { Text(message.text, color = Color.White, fontSize = 13.sp) }
    }
}

@Composable private fun ProfilePage(user: UserEntity, onLogout: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
        item { PurpleHeader("الملف الشخصي", Icons.Default.ArrowBack, "رجوع", Icons.Default.Logout, "تسجيل الخروج", onRightClick = onLogout) }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 17.dp).clip(RoundedCornerShape(29.dp)).background(Brush.verticalGradient(listOf(Color(0xFF28172F), Color(0xFF17131A)))).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(94.dp).offset(y = (-28).dp).clip(CircleShape).background(KariiPurple).border(2.dp, Color(0xFFB8A6C1), CircleShape), contentAlignment = Alignment.Center) {
                    Text(user.displayName.take(1), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Text(user.displayName, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.offset(y = (-20).dp))
                Text("@${user.username}", color = KariiMuted, fontSize = 11.sp, modifier = Modifier.offset(y = (-17).dp))
                Row(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) { ProfileStat("0", "المتابعون"); ProfileStat("0", "يتابع"); ProfileStat("0", "الإعجابات") }
                Box(
                    Modifier.fillMaxWidth().height(43.dp).padding(bottom = 16.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF555258)).clickable(onClick = onLogout),
                    contentAlignment = Alignment.Center
                ) { Text("تسجيل الخروج", color = Color.White, fontSize = 13.sp) }
            }
        }
    }
}

@Composable private fun ProfileStat(value: String, label: String) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold); Text(label, color = KariiMuted, fontSize = 11.sp) } }
