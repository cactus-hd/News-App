package com.amir.lrpr.ui.screen

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.amir.lrpr.R
import com.kwabenaberko.newsapilib.models.Article


val GoldplayFontFamily = FontFamily(
    Font(R.font.goldplay_reg, FontWeight.Normal),
    Font(R.font.goldplay_bold, FontWeight.Bold)
)

private val DarkBackground = Color(0xFF16171C)
private val CardBackground = Color(0xFF24252C)
private val ChipUnselectedBackground = Color(0xFF292A32)
private val AccentPink = Color(0xFFF7CEE4)
private val TextWhite = Color(0xFFFFFFFF)
private val TextMuted = Color(0xFFA0A2B0)
private val BottomBarBackground = Color(0xFF18191F)

@Composable
fun MainScreen(
    navController: NavHostController,
    newsViewModel: NewsViewModel = viewModel()
) {
    val articles by newsViewModel.articles.collectAsState()
    var selectedCategory by remember { mutableStateOf("Music") }
    var selectedBottomTab by remember { mutableStateOf("home") }

    val categoriesList = listOf(
        "Music",
        "Pets",
        "Healthy",
        "Religion",
        "Nature",
        "Business",
        "Sports",
        "Technology"
    )

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            CustomBottomNavigationBar(
                selectedTab = selectedBottomTab,
                onTabSelected = { selectedBottomTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Menu Button at top left
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ChipUnselectedBackground),
                contentAlignment = Alignment.Center
            ) {
                MenuIcon(modifier = Modifier.size(20.dp), tint = TextWhite)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Greeting Header
            Text(
                text = "Hi, tommy what do\nyou want to read",
                fontFamily = GoldplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Horizontal Categories Bar
            CategoriesBar(
                categories = categoriesList,
                selectedCategory = selectedCategory,
                onCategorySelected = { category ->
                    selectedCategory = category
                    newsViewModel.fetchNewsTopHeadlines(category.uppercase())
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Articles Feed
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(articles) { index, article ->
                    ArticleFeedCard(
                        article = article,
                        categoryName = selectedCategory,
                        defaultAuthorName = if (index % 2 == 0) "Tommy Shelby" else "How Music Helps Us Be More Creative",
                        onCardClick = {
                            val encodedUrl = Uri.encode(article.url ?: "")
                            if (encodedUrl.isNotEmpty()) {
                                navController.navigate("articleDetail?url=$encodedUrl")
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CategoriesBar(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEach { category ->
            val isSelected = category.equals(selectedCategory, ignoreCase = true)
            val backgroundColor = if (isSelected) AccentPink else ChipUnselectedBackground
            val textColor = if (isSelected) DarkBackground else TextWhite
            val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(backgroundColor)
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    fontFamily = GoldplayFontFamily,
                    fontWeight = fontWeight,
                    fontSize = 14.sp,
                    color = textColor
                )
            }
        }
    }
}

@Composable
fun ArticleFeedCard(
    article: Article,
    categoryName: String,
    defaultAuthorName: String,
    onCardClick: () -> Unit
) {
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableIntStateOf(300) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(24.dp),
        color = CardBackground
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Header: Author Avatar & Name
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                val authorName = article.author?.takeIf { it.isNotBlank() }
                    ?: article.source?.name?.takeIf { it.isNotBlank() }
                    ?: defaultAuthorName

                AsyncImage(
                    model = article.urlToImage
                        ?: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSUrgu4a7W_OM8LmAuN7Prk8dzWXm7PVB_FmA&s",
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = authorName,
                        fontFamily = GoldplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "15 min ago",
                        fontFamily = GoldplayFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Article Snippet/Title Text
            val contentText = article.title ?: article.description ?: ""
            if (contentText.isNotBlank()) {
                Text(
                    text = contentText,
                    fontFamily = GoldplayFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFFE2E3E8),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Article Image with Overlay Badge
            val imageUrl = article.urlToImage
            if (!imageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Article Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Category Pill Badge overlay at bottom-left of image
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$categoryName 🎧",
                            fontFamily = GoldplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DarkBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Card Footer: Overlapping Avatars + Comments count & Likes count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Overlapping avatars + comments text
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OverlappingAvatars()

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "24 comments",
                        fontFamily = GoldplayFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }

                // Likes count & Heart button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        isLiked = !isLiked
                        if (isLiked) likeCount += 1 else likeCount -= 1
                    }
                ) {
                    HeartIcon(
                        isLiked = isLiked,
                        modifier = Modifier.size(18.dp),
                        tint = if (isLiked) AccentPink else TextMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${likeCount}k likes",
                        fontFamily = GoldplayFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun OverlappingAvatars() {
    Box(
        modifier = Modifier.height(24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val sampleImages = listOf(
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSUrgu4a7W_OM8LmAuN7Prk8dzWXm7PVB_FmA&s",
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSUrgu4a7W_OM8LmAuN7Prk8dzWXm7PVB_FmA&s",
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSUrgu4a7W_OM8LmAuN7Prk8dzWXm7PVB_FmA&s"
        )

        sampleImages.forEachIndexed { index, imgUrl ->
            AsyncImage(
                model = imgUrl,
                contentDescription = null,
                modifier = Modifier
                    .offset(x = (index * 14).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(ChipUnselectedBackground),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        color = BottomBarBackground
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            val isHomeSelected = selectedTab == "home"
            val homeColor = if (isHomeSelected) AccentPink else TextMuted

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onTabSelected("home") }
                    .padding(8.dp)
            ) {
                HomeIcon(modifier = Modifier.size(22.dp), tint = homeColor)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Home",
                    fontFamily = GoldplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = homeColor
                )
            }

            // Profile Tab
            val isProfileSelected = selectedTab == "profile"
            val profileColor = if (isProfileSelected) AccentPink else TextMuted

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onTabSelected("profile") }
                    .padding(8.dp)
            ) {
                PersonIcon(modifier = Modifier.size(22.dp), tint = profileColor)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Profile",
                    fontFamily = GoldplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = profileColor
                )
            }
        }
    }
}

// Canvas Icons
@Composable
fun MenuIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val lineY1 = size.height * 0.28f
        val lineY2 = size.height * 0.50f
        val lineY3 = size.height * 0.72f
        val startX = size.width * 0.15f
        val endX = size.width * 0.85f

        drawLine(color = tint, start = Offset(startX, lineY1), end = Offset(endX, lineY1), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(startX, lineY2), end = Offset(endX, lineY2), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(startX, lineY3), end = Offset(endX, lineY3), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}

@Composable
fun HomeIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.15f)
            lineTo(size.width * 0.85f, size.height * 0.45f)
            lineTo(size.width * 0.75f, size.height * 0.45f)
            lineTo(size.width * 0.75f, size.height * 0.85f)
            lineTo(size.width * 0.25f, size.height * 0.85f)
            lineTo(size.width * 0.25f, size.height * 0.45f)
            lineTo(size.width * 0.15f, size.height * 0.45f)
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@Composable
fun PersonIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = tint,
            radius = size.width * 0.22f,
            center = Offset(size.width * 0.5f, size.height * 0.32f)
        )
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(size.width * 0.18f, size.height * 0.52f),
            size = Size(size.width * 0.64f, size.height * 0.48f)
        )
    }
}

@Composable
fun HeartIcon(isLiked: Boolean, modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            moveTo(width * 0.5f, height * 0.82f)
            cubicTo(
                width * 0.1f, height * 0.52f,
                width * 0.02f, height * 0.22f,
                width * 0.28f, height * 0.14f
            )
            cubicTo(
                width * 0.44f, height * 0.11f,
                width * 0.5f, height * 0.28f,
                width * 0.5f, height * 0.28f
            )
            cubicTo(
                width * 0.5f, height * 0.28f,
                width * 0.56f, height * 0.11f,
                width * 0.72f, height * 0.14f
            )
            cubicTo(
                width * 0.98f, height * 0.22f,
                width * 0.9f, height * 0.52f,
                width * 0.5f, height * 0.82f
            )
            close()
        }
        if (isLiked) {
            drawPath(path = path, color = tint)
        } else {
            drawPath(path = path, color = tint, style = Stroke(width = 1.6.dp.toPx()))
        }
    }
}
