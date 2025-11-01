📦 PermissionLib — Android 权限请求库

PermissionLib 是一个适用于 Android 6–15 的权限请求库，支持：

✅ Compose

✅ Activity（XML）

✅ Fragment

✅ 多权限一次请求

✅ 永久拒绝（Don't ask again）检测

✅ 跳转系统设置

✅ 生命周期安全（registerForActivityResult）

✅ 可打包为 AAR 的独立库



🚀 安装
AAR 方式

将生成的 AAR 文件复制到：

    app/libs/permissionlib-release.aar


在 app/build.gradle 中添加：

    repositories {
        flatDir { dirs 'libs' }
    }
    
    dependencies {
        implementation(name: "permissionlib-release", ext = "aar")
    }

✅ 使用方法
✅ 1）Activity 示例（XML 项目）

    class MainActivity : AppCompatActivity() {
    
        private lateinit var requester: PermissionRequesterActivity
    
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
    
            requester = PermissionRequester.with(
                this,
                PermissionRequester.Config(
                    permissions = arrayOf(
                        Manifest.permission.CAMERA,
                        Manifest.permission.RECORD_AUDIO
                    ),
                    onGranted = {
                        Toast.makeText(this, "权限全部通过", Toast.LENGTH_SHORT).show()
                    },
                    onDenied = { map ->
                        Toast.makeText(this, "部分权限被拒绝：$map", Toast.LENGTH_SHORT).show()
                    },
                    onPermanentlyDenied = { list ->
                        Toast.makeText(this, "永久拒绝：$list", Toast.LENGTH_SHORT).show()
                    }
                )
            )
    
            requester.request()
        }
    }

✅ 2）Fragment 示例

    class CameraFragment : Fragment(R.layout.fragment_camera) {
    
        private lateinit var requester: PermissionRequesterFragment
    
        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            requester = PermissionRequester.with(
                this,
                PermissionRequester.Config(
                    permissions = arrayOf(Manifest.permission.CAMERA),
                    onGranted = { Toast.makeText(requireContext(), "Fragment OK", Toast.LENGTH_SHORT).show() }
                )
            )
    
            requester.request()
        }
    }

✅ 3）Compose 示例

    @Composable
    fun PermissionScreen() {
        PermissionHandler(
            permissions = listOf(Manifest.permission.CAMERA),
            onAllGranted = { Text("权限已授权") },
            onDenied = { Text("权限被拒绝") }
        )
    }

✅ 工具类（PermissionUtils）

    PermissionUtils.isGranted(context, Manifest.permission.CAMERA)
    PermissionUtils.allGranted(context, listOf(...))
    PermissionUtils.isPermanentlyDenied(activity, context, Manifest.permission.CAMERA)

🏗 模块结构说明

    permissionlib/
    ├── PermissionUtils.kt          # 工具类（通用）
    ├── PermissionHandler.kt        # Compose 权限 UI
    └── PermissionRequester.kt      # Activity / Fragment 权限处理器

🔧 编译 & 生成 AAR


运行：

    ./gradlew :permissionlib:assembleRelease


输出位置：

    permissionlib/build/outputs/aar/permissionlib-release.aar

📄 License

MIT License
（可换成 Apache-2.0、GPL 等）

📝 作者备注

欢迎使用本库。你可将其作为公司内部、个人项目或开源项目的基础权限解决方案。

如果你在使用过程中遇到问题，可以提交 issue 或 PR（如果你准备放到 GitHub 上）。