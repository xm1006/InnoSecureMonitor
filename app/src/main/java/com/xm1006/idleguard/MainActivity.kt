package com.xm1006.idleguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiuixTheme {
                Scaffold { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "IdleGuard",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "DeviceIdle 白名单保护 · Modern API 102",
                            fontSize = 14.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        SmallTitle(text = "保护策略")
                        InfoCard(
                            "持久白名单",
                            "拦截普通应用通过 DeviceIdle Binder 接口新增或移除用户持久白名单。不会启动定时任务、前台服务或后台轮询。"
                        )
                        InfoCard(
                            "系统白名单",
                            "不 Hook system / system-excidle 内部维护方法，不主动修改系统白名单。"
                        )
                        InfoCard(
                            "系统稳定性",
                            "仅限制调用 UID 属于普通应用的持久白名单变更；系统 UID 与 shell/root 管理操作放行。"
                        )
                        InfoCard(
                            "推送与温控",
                            "不修改临时白名单、WakeLock、微信/QQ推送、PowerKeeper、Thermal、IPA、Modem 或 RIL。"
                        )
                        InfoCard(
                            "启用与验证",
                            "在 LSPosed 中启用 IdleGuard，并确认作用域包含 android（system_server）。重启后检查 LSPosed 日志中的 IdleGuard 标签，确认目标 Binder 方法已成功 Hook。"
                        )
                        InfoCard(
                            "停用与恢复",
                            "在 LSPosed 中停用模块并重启即可恢复系统原始行为；本模块不修改 deviceidle.xml 或系统数据文件。"
                        )
                        Text(
                            text = "HyperOS 可能定制 DeviceIdleController。只有日志确认目标方法已 Hook 后，才能认为保护生效；若未匹配，请提供 LSPosed 日志以适配 ROM。",
                            fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun InfoCard(title: String, detail: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}
