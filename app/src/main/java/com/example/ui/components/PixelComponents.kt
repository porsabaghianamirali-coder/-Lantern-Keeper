package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OnPrimaryContainerGreen
import com.example.ui.theme.OnSecondaryContainerGold
import com.example.ui.theme.OnSecondaryGold
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.PrimaryContainerGreen
import com.example.ui.theme.SecondaryContainerGold
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow

enum class PixelButtonStyle {
    PRIMARY,
    SECONDARY,
    TERTIARY,
}

@Composable
fun PixelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PixelButtonStyle = PixelButtonStyle.PRIMARY,
    testTag: String = "",
    shadowDepth: Dp = 4.dp,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 2.dp else 0.dp,
        animationSpec = tween(durationMillis = 80),
        label = "pixel_btn_press",
    )

    val containerColor = when (style) {
        PixelButtonStyle.PRIMARY -> SecondaryContainerGold
        PixelButtonStyle.SECONDARY -> PrimaryContainerGreen
        PixelButtonStyle.TERTIARY -> SurfaceContainerHigh
    }
    val contentColor = when (style) {
        PixelButtonStyle.PRIMARY -> OnSecondaryContainerGold
        PixelButtonStyle.SECONDARY -> OnPrimaryContainerGreen
        PixelButtonStyle.TERTIARY -> OnSurfaceForest
    }
    val borderColor = when (style) {
        PixelButtonStyle.PRIMARY -> WarmGlow
        PixelButtonStyle.SECONDARY -> MossLeaf
        PixelButtonStyle.TERTIARY -> OutlineVariantForest
    }
    val shadowColor = when (style) {
        PixelButtonStyle.PRIMARY -> OnSecondaryGold
        else -> SurfaceContainerLowest
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(bottom = shadowDepth)
            .defaultMinSize(minHeight = 48.dp),
    ) {
        // Hard pixel bottom drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowDepth)
                .clip(shape)
                .background(shadowColor),
        )

        Surface(
            color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
            contentColor = contentColor,
            shape = shape,
            border = BorderStroke(2.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content,
            )
        }
    }
}

@Composable
fun PixelIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = SurfaceContainerHigh.copy(alpha = 0.92f),
    borderColor: Color = OutlineVariantForest,
    tint: Color = OnSurfaceForest,
    size: Dp = 48.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = tween(durationMillis = 80),
        label = "pixel_icon_press",
    )

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .size(size)
            .offset(y = pressOffset)
            .clip(CircleShape)
            .background(containerColor)
            .border(2.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
fun LightSourcesPill(
    restoredCount: Int,
    labelText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceContainer.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(2.dp, OutlineVariantForest),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Flare,
                contentDescription = null,
                tint = LanternGold,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge,
                color = OnSurfaceForest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceContainer.copy(alpha = 0.94f),
    borderColor: Color = MossLeaf,
    shape: Shape = RoundedCornerShape(16.dp),
    shadowDepth: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.padding(bottom = shadowDepth)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowDepth)
                .clip(shape)
                .background(SurfaceContainerLowest),
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(containerColor)
                .border(2.dp, borderColor, shape),
            content = content,
        )
    }
}
