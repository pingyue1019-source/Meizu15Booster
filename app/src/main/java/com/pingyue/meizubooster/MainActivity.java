package com.pingyue.meizubooster;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ActivityNotFoundException;
import android.provider.Settings;
import android.app.ActivityManager;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status;
    private TextView diagnosis;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        buildUi();
        refresh();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(0xFFF3F6FA);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("魅族15性能优化助手");
        title.setTextSize(24);
        title.setTextColor(0xFF172B4D);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(0, dp(8), 0, dp(5));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("适配 Android 7.1.1 · 无需 Root · 安全诊断");
        subtitle.setTextColor(0xFF65758B);
        subtitle.setTextSize(13);
        root.addView(subtitle);

        status = card("设备状态正在读取…");
        diagnosis = card("点击“开始检测”，分析当前卡顿原因。");

        addButton("开始检测 / 刷新状态", new View.OnClickListener() {
            @Override public void onClick(View v) { refresh(); }
        });
        addButton("卡顿原因分析", new View.OnClickListener() {
            @Override public void onClick(View v) { diagnose(); }
        });

        heading("常用应用");
        addButton("打开微信", new View.OnClickListener() {
            @Override public void onClick(View v) { launchPackage("com.tencent.mm"); }
        });
        addButton("微信应用管理 / 清理缓存入口", new View.OnClickListener() {
            @Override public void onClick(View v) { appDetails("com.tencent.mm"); }
        });
        addButton("打开抖音", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!launchPackage("com.ss.android.ugc.aweme")) launchPackage("com.ss.android.ugc.aweme.lite");
            }
        });

        heading("系统维护入口");
        addButton("电池与耗电管理", new View.OnClickListener() {
            @Override public void onClick(View v) { openSettings(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)); }
        });
        addButton("存储空间管理", new View.OnClickListener() {
            @Override public void onClick(View v) { openSettings(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)); }
        });
        addButton("应用管理", new View.OnClickListener() {
            @Override public void onClick(View v) { openSettings(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)); }
        });
        addButton("开发者选项（动画缩放）", new View.OnClickListener() {
            @Override public void onClick(View v) { openSettings(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); }
        });

        heading("安全说明");
        TextView note = new TextView(this);
        note.setText("本工具不需要 Root，不会删除微信聊天记录、照片或个人文件。普通应用无法强制结束其他应用、清理其私有缓存、修改 CPU/GPU 频率或关闭系统核心服务。相关操作会带你进入 Android 系统设置，由你确认。");
        note.setTextColor(0xFF526176);
        note.setTextSize(13);
        note.setPadding(dp(14), dp(12), dp(14), dp(12));
        note.setBackgroundColor(0xFFFFFFFF);
        root.addView(note);
    }

    private TextView card(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFF26364A);
        t.setTextSize(15);
        t.setPadding(dp(14), dp(14), dp(14), dp(14));
        t.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(14);
        root.addView(t, lp);
        return t;
    }

    private void heading(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFF172B4D);
        t.setTextSize(17);
        t.setPadding(0, dp(20), 0, dp(6));
        root.addView(t);
    }

    private void addButton(String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(7);
        root.addView(b, lp);
    }

    private void refresh() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
        long totalRam = mi.totalMem;
        long availRam = mi.availMem;
        long usedRam = Math.max(0, totalRam - availRam);

        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        long total = fs.getTotalBytes();
        long free = fs.getAvailableBytes();
        long used = total - free;

        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        String batteryText = "未知";
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            batteryText = (level >= 0 ? (level * 100 / Math.max(1, scale)) + "%" : "未知")
                + (plugged != 0 ? "（充电中）" : "（未充电）")
                + (temp >= 0 ? "，电池温度 " + String.format(Locale.getDefault(), "%.1f℃", temp / 10.0) : "");
        }

        String cpu = readCpu();
        String text = "设备：" + Build.MANUFACTURER + " " + Build.MODEL
            + "\nAndroid：" + Build.VERSION.RELEASE + "（API " + Build.VERSION.SDK_INT + "）"
            + "\n运行内存：" + fmt(usedRam) + " / " + fmt(totalRam) + "（可用 " + fmt(availRam) + "）"
            + "\n内部存储：" + fmt(used) + " / " + fmt(total) + "（剩余 " + fmt(free) + "）"
            + "\n电池：" + batteryText
            + "\nCPU 采样：" + cpu;
        status.setText(text);
        diagnose();
    }

    private void diagnose() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
        long freeRam = mi.availMem;
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        long freeStorage = fs.getAvailableBytes();
        StringBuilder s = new StringBuilder("检测建议：\n");
        if (freeRam < 500L * 1024 * 1024) s.append("• 可用内存偏低，建议减少不必要的后台应用。\n");
        else s.append("• 当前可用内存尚可，避免频繁安装清理类软件。\n");
        if (freeStorage < 5L * 1024 * 1024 * 1024) s.append("• 存储空间偏紧，先检查大文件和应用缓存。\n");
        else s.append("• 存储剩余空间暂时充足。\n");
        s.append("• 若微信卡顿，可在微信自身设置中清理缓存；不要清除聊天数据。\n");
        s.append("• 短视频卡顿还可能来自网络、应用版本或机身温度。\n");
        s.append("• 温度持续偏高时，暂停高负载应用并让手机自然降温。");
        diagnosis.setText(s.toString());
    }

    private String readCpu() {
        try {
            BufferedReader r = new BufferedReader(new FileReader("/proc/loadavg"));
            String line = r.readLine();
            r.close();
            return line == null ? "不可读取" : line.split(" ")[0] + "（1分钟负载）";
        } catch (Exception e) { return "系统未开放读取"; }
    }

    private String fmt(long bytes) {
        return String.format(Locale.getDefault(), "%.2f GB", bytes / 1073741824.0);
    }

    private boolean launchPackage(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(this, "未找到该应用，请确认已安装", Toast.LENGTH_SHORT).show();
            return false;
        }
        startActivity(i);
        return true;
    }

    private void appDetails(String pkg) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(android.net.Uri.parse("package:" + pkg));
            startActivity(i);
        } catch (Exception e) { openSettings(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)); }
    }

    private void openSettings(Intent i) {
        try { startActivity(i); }
        catch (ActivityNotFoundException e) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (Exception ignored) { Toast.makeText(this, "无法打开系统设置", Toast.LENGTH_SHORT).show(); }
        }
    }
}
