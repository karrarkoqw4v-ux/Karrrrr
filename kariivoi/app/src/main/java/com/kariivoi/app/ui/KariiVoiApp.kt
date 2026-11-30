package com.kariivoi.app.ui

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import com.kariivoi.app.R
import com.kariivoi.app.data.AppDatabase

private enum class Screen { DISCOVER, SEARCH, CREATE, MESSAGES, PROFILE }
private val Ink = Color(0xFF050407)
private val Purple = Color(0xFFC000F2)
private val HeaderPurple = Color(0xFF45105C)
private val Muted = Color(0xFFB9B4BF)

@Composable
fun KariiVoiApp(database: AppDatabase) {
    var screen by remember { mutableStateOf(Screen.DISCOVER) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Ink, surface = Color(0xFF17131B), onSurface = Color.White)) {
        Box(Modifier.fillMaxSize().background(Ink)) {
            Column(Modifier.fillMaxSize()) {
                when (screen) {
                    Screen.DISCOVER -> DiscoverPage()
                    Screen.SEARCH -> SearchPage()
                    Screen.PROFILE -> ProfilePage()
                    Screen.CREATE -> PlaceholderPage("Create", "Choose a photo or video to share")
                    Screen.MESSAGES -> PlaceholderPage("Messages", "Your conversations will appear here")
                }
            }
            FloatingNavigation(screen, { screen = it }, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
        }
    }
}

@Composable private fun PurpleHeader(title: String, leftIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Menu, rightIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.NotificationsNone) {
    Row(Modifier.fillMaxWidth().height(76.dp).background(Brush.verticalGradient(listOf(HeaderPurple, Color(0xFF1B0D24), Ink))).padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        HeaderButton(leftIcon)
        Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        HeaderButton(rightIcon)
    }
}

@Composable private fun HeaderButton(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(Modifier.size(43.dp).clip(CircleShape).background(Color(0x665F5367)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color(0xFFE8E3EA), modifier = Modifier.size(22.dp))
    }
}

@Composable private fun FloatingNavigation(current: Screen, onSelect: (Screen) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 32.dp).height(62.dp).shadow(18.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)).background(Color(0xE65B5358)).padding(horizontal = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        NavIcon(Icons.Default.Home, current == Screen.DISCOVER) { onSelect(Screen.DISCOVER) }
        NavIcon(Icons.Default.Search, current == Screen.SEARCH) { onSelect(Screen.SEARCH) }
        Box(Modifier.size(51.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFE000F5), Color(0xFF9700DB)))), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
        NavIcon(Icons.Default.ChatBubbleOutline, current == Screen.MESSAGES) { onSelect(Screen.MESSAGES) }
        NavIcon(Icons.Default.Person, current == Screen.PROFILE) { onSelect(Screen.PROFILE) }
    }
}

@Composable private fun NavIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = if (selected) Color.White else Color(0xFFE1DCE3), modifier = Modifier.size(21.dp))
    }
}

@Composable private fun DiscoverPage() {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 86.dp)) {
        item { PurpleHeader("Discover") }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 15.dp, end = 15.dp, top = 4.dp, bottom = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.width(58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF5A5360)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(31.dp)) }
                    Text("Add Story", color = Color.White, fontSize = 10.sp, maxLines = 1)
                }
                listOf("Lily M" to R.drawable.story_lily, "Cornia" to R.drawable.story_cornia, "Kim009" to R.drawable.story_kim, "Mark07" to R.drawable.story_mark).forEach { (label, image) ->
                    Column(Modifier.width(58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painterResource(image), null, Modifier.size(58.dp).clip(CircleShape).border(2.dp, Brush.linearGradient(listOf(Purple, Color(0xFFFFA24D))), CircleShape), contentScale = ContentScale.Crop)
                        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        item { DiscoverPhotoCard(R.drawable.post_charlotte, "Charlotte Ava", "@charlotte", "Woman sitting in a sunflower field, holding a flower.", "23.5k", "358", 330.dp) }
        item { DiscoverPhotoCard(R.drawable.post_pair, "Charlotte Ava", "@charlotte", "A moment worth remembering.", "18.9k", "125", 300.dp) }
    }
}

@Composable private fun DiscoverPhotoCard(image: Int, name: String, handle: String, caption: String, likes: String, shares: String, height: Dp) {
    var liked by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 7.dp).height(height).clip(RoundedCornerShape(26.dp))) {
        Image(painterResource(image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0x99000000)))))
        Column(Modifier.align(Alignment.BottomStart).padding(start = 15.dp, bottom = 17.dp).fillMaxWidth(.78f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.story_lily), null, Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                Column(Modifier.padding(start = 8.dp)) { Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(handle, color = Color(0xFFD9D3D9), fontSize = 11.sp) }
            }
            Spacer(Modifier.height(8.dp)); Text(caption, color = Color.White, fontSize = 11.sp, maxLines = 2)
        }
        Column(Modifier.align(Alignment.CenterEnd).padding(end = 13.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { liked = !liked }) { Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
            Text(if (liked) "$likes+" else likes, color = Color.White, fontSize = 11.sp)
            Spacer(Modifier.height(7.dp)); Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(22.dp)); Text(shares, color = Color.White, fontSize = 11.sp)
            Spacer(Modifier.height(7.dp)); Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.White, modifier = Modifier.size(22.dp)); Text("1.3k", color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable private fun SearchPage() {
    var query by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
        item { PurpleHeader("Search") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp).clip(RoundedCornerShape(27.dp)).background(Color(0xFF594F5E)).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, tint = Color(0xFFE1DCE4)); Spacer(Modifier.width(8.dp))
                BasicTextField(query, { query = it }, Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp), decorationBox = { inner -> if (query.isEmpty()) Text("Search", color = Color(0xFFD0C9D2), fontSize = 12.sp); inner() })
                Box(Modifier.size(39.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Icon(Icons.Default.Tune, null, tint = Color(0xFF343039)) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchTile(R.drawable.search_fire, "Live", "1.2k", "358", 210.dp)
                SearchTile(R.drawable.search_cafe, "Premier", "1.2k", "125", 210.dp)
            }
        }
        item { Text("Trending", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 17.dp, top = 12.dp, bottom = 8.dp)) }
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(340.dp).clip(RoundedCornerShape(24.dp))) {
                Image(painterResource(R.drawable.trending_olivia), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0xAA000000)))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) { Text("Olivia Kaira", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("@olivia", color = Color.LightGray, fontSize = 11.sp) }
                Column(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Favorite, null, tint = Color.White); Text("23.5k", color = Color.White, fontSize = 11.sp); Spacer(Modifier.height(12.dp)); Icon(Icons.Default.Share, null, tint = Color.White); Text("358", color = Color.White, fontSize = 11.sp) }
            }
        }
    }
}

@Composable private fun SearchTile(image: Int, tag: String, views: String, likes: String, height: Dp) {
    Box(Modifier.width(170.dp).height(height).clip(RoundedCornerShape(23.dp))) {
        Image(painterResource(image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x22000000), Color.Transparent, Color(0x99000000)))))
        Box(Modifier.padding(11.dp).clip(RoundedCornerShape(15.dp)).background(if (tag == "Live") Purple else Color.Black).padding(horizontal = 12.dp, vertical = 5.dp)) { Text(tag, color = Color.White, fontSize = 10.sp) }
        Row(Modifier.align(Alignment.TopEnd).padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Visibility, null, tint = Color.White, modifier = Modifier.size(14.dp)); Text(" $views", color = Color.White, fontSize = 10.sp) }
        Row(Modifier.align(Alignment.BottomStart).padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(17.dp)); Text(" $likes   ", color = Color.White, fontSize = 11.sp); Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.White, modifier = Modifier.size(15.dp)); Text(" 12", color = Color.White, fontSize = 11.sp) }
    }
}

@Composable private fun ProfilePage() {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
        item { PurpleHeader("Profile", Icons.Default.ArrowBack, Icons.Default.Edit) }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 17.dp).clip(RoundedCornerShape(29.dp)).background(Brush.verticalGradient(listOf(Color(0xFF28172F), Color(0xFF17131A)))).padding(horizontal = 16.dp, vertical = 0.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.profile_avatar), null, Modifier.size(94.dp).offset(y = (-28).dp).clip(CircleShape).border(2.dp, Color(0xFFB8A6C1), CircleShape), contentScale = ContentScale.Crop)
                Text("Eleanor Rosie", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.offset(y = (-20).dp))
                Text("Videomaker & photographer", color = Muted, fontSize = 11.sp, modifier = Modifier.offset(y = (-17).dp))
                Row(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) { ProfileStat("132k", "Followers"); ProfileStat("120", "Following"); ProfileStat("2.5M", "Likes") }
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFD000F0), Color(0xFF9B00D8)))), contentAlignment = Alignment.Center) { Text("Follow", color = Color.White, fontSize = 13.sp) }
                    Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF555258)), contentAlignment = Alignment.Center) { Text("Message", color = Color.White, fontSize = 13.sp) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 19.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text("Videos", color = Color.White, fontWeight = FontWeight.SemiBold); Text("Photos", color = Muted); Text("Reels", color = Muted) }
            Box(Modifier.padding(start = 17.dp, end = 17.dp, bottom = 10.dp).height(2.dp).width(104.dp).background(Color.White))
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ProfileMedia(R.drawable.profile_cat, "2.5k", Modifier.weight(1f))
                ProfileMedia(R.drawable.profile_flower, "1.8k", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ProfileMedia(R.drawable.profile_bottom1, "", Modifier.weight(1f))
                ProfileMedia(R.drawable.profile_bottom2, "", Modifier.weight(1f))
            }
        }
    }
}

@Composable private fun ProfileMedia(image: Int, views: String, modifier: Modifier) {
    Box(modifier.height(190.dp).clip(RoundedCornerShape(20.dp))) {
        Image(painterResource(image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (views.isNotEmpty()) Row(Modifier.align(Alignment.BottomStart).padding(10.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Visibility, null, tint = Color.White, modifier = Modifier.size(15.dp)); Text(" $views", color = Color.White, fontSize = 11.sp) }
    }
}

@Composable private fun ProfileStat(value: String, label: String) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold); Text(label, color = Muted, fontSize = 11.sp) } }

@Composable private fun PlaceholderPage(title: String, subtitle: String) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(HeaderPurple, Ink, Ink))), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold); Spacer(Modifier.height(8.dp)); Text(subtitle, color = Muted, fontSize = 13.sp) } }
}
