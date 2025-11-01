package com.example.permissionlib

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

/**
 * 非-Compose 通用权限请求器（支持 Activity / Fragment）
 *
 * 使用约定：
 * - 请在 Activity.onCreate 或 Fragment.onCreate/onViewCreated 时创建实例（即在 lifecycle 注册之前创建）
 * - 不要把实例跨进程持久化（保持短生命周期）
 */
class PermissionRequester private constructor() {

    data class Config(
        val permissions: Array<String>,
        val onGranted: () -> Unit = {},
        val onDenied: (granted: Map<String, Boolean>) -> Unit = {},
        val onPermanentlyDenied: (permanentlyDeniedPermissions: List<String>) -> Unit = {},
        val onShowRationale: ((permission: String) -> Unit)? = null // 如果需要可以展示理由 UI
    )

    // 工厂：Activity 版
    companion object {
        fun with(activity: FragmentActivity, config: Config): PermissionRequesterActivity {
            return PermissionRequesterActivity(activity, config)
        }

        fun with(fragment: Fragment, config: Config): PermissionRequesterFragment {
            return PermissionRequesterFragment(fragment, config)
        }

        /**
         * 简单的帮助方法：检查是否 API < M（自动认为已授权）
         */
        fun isRuntimePermissionRequired(): Boolean {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
        }
    }
}

/**
 * Activity 版本实现（内部包装 registerForActivityResult）
 * 使用方法：在 Activity.onCreate 中创建并调用 request()
 */
class PermissionRequesterActivity(
    private val activity: FragmentActivity,
    private val config: PermissionRequester.Config
) {
    private val launcher: ActivityResultLauncher<Array<String>>

    init {
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            handleResult(results)
        }
    }

    private fun handleResult(results: Map<String, Boolean>) {
        val allGranted = results.values.all { it }
        if (allGranted) {
            config.onGranted()
            return
        }

        // 哪些没被授予
        val notGranted = results.filterValues { !it }.keys.toList()

        // 哪些被永久拒绝（Don't ask again）
        val permanentlyDenied = notGranted.filter { perm ->
            PermissionUtils.isPermanentlyDenied(activity as? FragmentActivity, activity, perm)
        }

        if (permanentlyDenied.isNotEmpty()) {
            config.onPermanentlyDenied(permanentlyDenied)
        } else {
            config.onDenied(results)
        }
    }

    /**
     * 发起请求（调用前可先检查）
     */
    fun request() {
        if (!PermissionRequester.isRuntimePermissionRequired()) {
            config.onGranted()
            return
        }

        val alreadyGranted = PermissionUtils.allGranted(activity, config.permissions.toList())
        if (alreadyGranted) {
            config.onGranted()
            return
        }

        // 如果你想在请求前展示 rationale，可以在调用者中自行判断并调用 config.onShowRationale
        launcher.launch(config.permissions)
    }

    /**
     * 辅助：如果部分权限永久拒绝，引导到设置页
     */
    fun openAppSettings() {
        val intent = Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", activity.packageName, null)
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.startActivity(intent)
    }
}

/**
 * Fragment 版本实现（类似 Activity）
 * 在 Fragment 的 onCreate/onViewCreated 创建本对象并调用 request()
 */
class PermissionRequesterFragment(
    private val fragment: Fragment,
    private val config: PermissionRequester.Config
) {
    private val launcher: ActivityResultLauncher<Array<String>>

    init {
        launcher = fragment.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            handleResult(results)
        }
    }

    private fun handleResult(results: Map<String, Boolean>) {
        val allGranted = results.values.all { it }
        if (allGranted) {
            config.onGranted()
            return
        }

        val notGranted = results.filterValues { !it }.keys.toList()

        val permanentlyDenied = notGranted.filter { perm ->
            PermissionUtils.isPermanentlyDenied(fragment.activity as? FragmentActivity, fragment.requireContext(), perm)
        }

        if (permanentlyDenied.isNotEmpty()) {
            config.onPermanentlyDenied(permanentlyDenied)
        } else {
            config.onDenied(results)
        }
    }

    fun request() {
        val activity = fragment.activity
        if (activity == null) {
            // 无宿主（极少见），直接回调拒绝
            config.onDenied(emptyMap())
            return
        }

        if (!PermissionRequester.isRuntimePermissionRequired()) {
            config.onGranted()
            return
        }

        val alreadyGranted = PermissionUtils.allGranted(fragment.requireContext(), config.permissions.toList())
        if (alreadyGranted) {
            config.onGranted()
            return
        }

        launcher.launch(config.permissions)
    }

    fun openAppSettings() {
        val intent = Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", fragment.requireContext().packageName, null)
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        fragment.requireContext().startActivity(intent)
    }
}
