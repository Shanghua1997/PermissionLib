package com.example.permissionlib

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * 通用权限处理组件（Compose版）
 * 可直接集成到任何项目中
 *
 * @param permissions 需要申请的权限列表
 * @param onAllGranted 所有权限已授权时执行的Composable内容
 * @param onDenied 拒绝权限时的自定义界面（可为空）
 * @param onPermanentlyDenied 永久拒绝后的回调（非UI）
 * @param showDialogWhenDenied 是否自动显示默认“前往设置”对话框
 */
@Composable
fun PermissionHandler(
    permissions: List<String>,
    onAllGranted: @Composable () -> Unit,
    onDenied: @Composable (() -> Unit)? = null,
    onPermanentlyDenied: (() -> Unit)? = null,
    showDialogWhenDenied: Boolean = true
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    var allGranted by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.all { it.value }
        allGranted = granted

        if (!granted) {
            permanentlyDenied = permissions.any { perm ->
                PermissionUtils.isPermanentlyDenied(activity, context, perm)

            }

            if (permanentlyDenied && showDialogWhenDenied) {
                showDialog = true
            }
        }
    }

    // 首次进入时检测权限
    LaunchedEffect(Unit) {
        val alreadyGranted = permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (!alreadyGranted) {
            launcher.launch(permissions.toTypedArray())
        } else {
            allGranted = true
        }
    }

    // 🚫 永久拒绝弹窗
    if (showDialog && permanentlyDenied) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("权限被永久拒绝") },
            text = { Text("您已选择“不再询问”，请前往系统设置中手动开启权限。") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    openAppSettings(context)
                    onPermanentlyDenied?.invoke()
                }) {
                    Text("前往设置")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    when {
        allGranted -> onAllGranted()
        permanentlyDenied -> onDenied?.invoke() ?: DefaultDeniedScreen { launcher.launch(permissions.toTypedArray()) }
        else -> onDenied?.invoke() ?: DefaultDeniedScreen { launcher.launch(permissions.toTypedArray()) }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

/**
 * 默认拒绝时提示界面
 */
@Composable
private fun DefaultDeniedScreen(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEEEEEE)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "请授予应用必要的权限",
                color = Color.Red,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { onRetry() }) {
                Text("重新申请权限")
            }
        }
    }
}
