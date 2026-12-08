package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppRoutes
import com.example.model.AppLanguage

private data class RailDestination(
    val route: String,
    val labelTh: String,
    val labelEn: String,
    val icon: ImageVector,
    val testTag: String,
    val alsoMatchesRoute: String? = null
)

@Composable
fun ColorMateNavigationRail(
    currentRoute: String?,
    appLanguage: AppLanguage,
    historyCount: Int,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val destinations = listOf(
        RailDestination(
            route = AppRoutes.HOME,
            labelTh = "หน้าหลัก",
            labelEn = "Home",
            icon = Icons.Rounded.Home,
            testTag = "nav_rail_home"
        ),
        RailDestination(
            route = AppRoutes.SCAN,
            labelTh = "สแกนสี",
            labelEn = "Scan",
            icon = Icons.Rounded.CameraAlt,
            testTag = "nav_rail_scan",
            alsoMatchesRoute = AppRoutes.RESULT
        ),
        RailDestination(
            route = AppRoutes.HISTORY,
            labelTh = "ประวัติ",
            labelEn = "History",
            icon = Icons.Rounded.History,
            testTag = "nav_rail_history"
        ),
        RailDestination(
            route = AppRoutes.LEARNING,
            labelTh = "เรียนรู้",
            labelEn = "Learn",
            icon = Icons.Rounded.School,
            testTag = "nav_rail_learning"
        ),
        RailDestination(
            route = AppRoutes.COLOR_ALERT,
            labelTh = "เตือนสี",
            labelEn = "Alerts",
            icon = Icons.Rounded.NotificationsActive,
            testTag = "nav_rail_alert"
        ),
        RailDestination(
            route = AppRoutes.SETTINGS,
            labelTh = "ตั้งค่า",
            labelEn = "Settings",
            icon = Icons.Rounded.Settings,
            testTag = "nav_rail_settings"
        )
    )

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
        header = {
            FloatingActionButton(
                onClick = { onNavigate(AppRoutes.SCAN) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .size(52.dp)
                    .testTag("nav_rail_quick_scan_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = appLanguage.pick("สแกนสีด่วน", "Quick Scan")
                )
            }
        },
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .testTag("adaptive_navigation_rail")
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        destinations.forEach { dest ->
            val selected = currentRoute == dest.route ||
                (dest.alsoMatchesRoute != null && currentRoute == dest.alsoMatchesRoute)
            val label = appLanguage.pickPrimary(dest.labelTh, dest.labelEn)
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = {
                    if (dest.route == AppRoutes.HISTORY && historyCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ) {
                                    Text(
                                        text = if (historyCount > 99) "99+" else "$historyCount",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        ) {
                            Icon(imageVector = dest.icon, contentDescription = label)
                        }
                    } else {
                        Icon(imageVector = dest.icon, contentDescription = label)
                    }
                },
                label = {
                    FitSingleLineText(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        minFontSize = 9.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(dest.testTag)
            )
        }
    }
}
