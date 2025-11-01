package com.example.permissionlib

import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat

/**
 * 权限工具类：可用于任意 Android 项目（Compose / 非 Compose 都可）
 */
object PermissionUtils {

    /**
     * 检查单个权限是否已授权
     */
    fun isGranted(
        context: Context,
        permission: String
    ): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 检查多个权限是否全部已授权
     */
    fun allGranted(
        context: Context,
        permissions: List<String>
    ): Boolean {
        return permissions.all { perm ->
            ContextCompat.checkSelfPermission(
                context,
                perm
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * 是否永久拒绝权限（用户勾选了“Don't ask again”）
     *
     * 只有 Activity 才能判断 shouldShowRequestPermissionRationale
     */
    fun isPermanentlyDenied(
        activity: ComponentActivity?,
        context: Context,
        permission: String
    ): Boolean {
        if (activity == null) return false

        // 未授权 AND shouldShowRequestPermissionRationale() = false → 永久拒绝
        val notGranted = ContextCompat.checkSelfPermission(
            context,
            permission
        ) != PackageManager.PERMISSION_GRANTED

        val noRationale = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            activity.shouldShowRequestPermissionRationale(permission) == false
        } else false

        return notGranted && noRationale
    }
}
