package com.example.proyectofinaldi_steven.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectofinaldi_steven.data.model.Car

@Composable
fun CarPoster(
    car: Car,
    modifier: Modifier = Modifier,
) {
    val palette = brandPalette(car.brand)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(palette.first, palette.second, palette.third),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = car.brand.uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = car.segment,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    text = car.name,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PosterMetric(value = car.modelId.toString(), label = "ID modelo")
                    PosterMetric(value = car.year.toString(), label = "Ano")
                    PosterMetric(value = "NHTSA", label = "Fuente")
                }
            }
        }
    }
}

@Composable
fun CompactCarPoster(
    car: Car,
    modifier: Modifier = Modifier,
) {
    val palette = brandPalette(car.brand)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(palette.first, palette.second),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = car.brand.uppercase(),
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = car.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${car.segment} | ${car.fuelType}",
                    color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun PosterMetric(
    value: String,
    label: String,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.78f),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private data class BrandPalette(
    val first: Color,
    val second: Color,
    val third: Color,
)

private fun brandPalette(brand: String): BrandPalette {
    return when (brand) {
        "Tesla" -> BrandPalette(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFF87171))
        "BMW" -> BrandPalette(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF60A5FA))
        "Audi" -> BrandPalette(Color(0xFF111827), Color(0xFF4B5563), Color(0xFF9CA3AF))
        "Mercedes", "Mercedes-Benz" -> BrandPalette(Color(0xFF111827), Color(0xFF334155), Color(0xFF94A3B8))
        "Porsche" -> BrandPalette(Color(0xFF7C2D12), Color(0xFFD97706), Color(0xFFFBBF24))
        "Ferrari" -> BrandPalette(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFFF59E0B))
        else -> BrandPalette(Color(0xFF1E293B), Color(0xFF475569), Color(0xFF94A3B8))
    }
}
