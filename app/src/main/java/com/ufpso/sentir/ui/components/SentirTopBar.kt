package com.ufpso.sentir.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufpso.sentir.R
import com.ufpso.sentir.ui.theme.SENTIRTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentirTopBar(
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.surface,
                titleContentColor = colors.onBackground,
                actionIconContentColor = colors.onBackground
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_sentir),
                            contentDescription = null,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            actions = {
                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Notificaciones",
                        tint = colors.primary
                    )
                }
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = "Perfil",
                        tint = colors.onBackground
                    )
                }
            }
        )
        HorizontalDivider(color = colors.onBackground.copy(alpha = 0.08f))
    }
}

@Preview(showBackground = true)
@Composable
private fun SentirTopBarLightPreview() {
    SENTIRTheme(darkTheme = false) {
        SentirTopBar(
            onNotificationsClick = {},
            onProfileClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SentirTopBarDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        SentirTopBar(
            onNotificationsClick = {},
            onProfileClick = {}
        )
    }
}
