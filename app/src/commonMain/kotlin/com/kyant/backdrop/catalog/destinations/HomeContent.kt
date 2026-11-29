
package com.kyant.backdrop.catalog.destinations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.catalog.BackdropDemoScaffold
import com.kyant.backdrop.catalog.CatalogDestination
import com.kyant.backdrop.catalog.components.LiquidButton

@Composable
fun HomeContent(onNavigate: (CatalogDestination) -> Unit) {
    BackdropDemoScaffold { backdrop ->
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(18.dp))

            BasicText(
                "XYF Glass",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            BasicText(
                "把好奇心变成创造力。",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp
                )
            )

            Spacer(Modifier.height(12.dp))

            LiquidButton(
                onClick = { onNavigate(CatalogDestination.GlassPlayground) },
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                tint = Color(0xFF536DFE)
            ) {
                BasicText(
                    "探索 Liquid Glass  →",
                    style = TextStyle(Color.White, 16.sp, FontWeight.SemiBold)
                )
            }

            BasicText(
                "EXPLORE COMPONENTS",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            LiquidButton(
                onClick = { onNavigate(CatalogDestination.Buttons) },
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                surfaceColor = Color.White.copy(alpha = 0.16f)
            ) {
                BasicText(
                    "液态玻璃按钮  ·  Buttons",
                    style = TextStyle(Color.White, 15.sp)
                )
            }

            LiquidButton(
                onClick = { onNavigate(CatalogDestination.BottomTabs) },
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                surfaceColor = Color.White.copy(alpha = 0.16f)
            ) {
                BasicText(
                    "液态玻璃导航  ·  Bottom Tabs",
                    style = TextStyle(Color.White, 15.sp)
                )
            }

            LiquidButton(
                onClick = { onNavigate(CatalogDestination.Toggle) },
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                surfaceColor = Color.White.copy(alpha = 0.16f)
            ) {
                BasicText(
                    "液态玻璃开关  ·  Toggle",
                    style = TextStyle(Color.White, 15.sp)
                )
            }

            LiquidButton(
                onClick = { onNavigate(CatalogDestination.Slider) },
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                surfaceColor = Color.White.copy(alpha = 0.16f)
            ) {
                BasicText(
                    "液态玻璃滑块  ·  Slider",
                    style = TextStyle(Color.White, 15.sp)
                )
            }

            Spacer(Modifier.height(32.dp))

            BasicText(
                "XYF Glass  ·  Powered by Kyant0 Backdrop",
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 11.sp
                )
            )
        }
    }
}
