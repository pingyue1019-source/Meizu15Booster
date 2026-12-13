package com.pingyue.meizubooster;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG=0xFFF3F5F9, INK=0xFF18243A, MUTED=0xFF718096, BLUE=0xFF2864E8, GREEN=0xFF159B72, ORANGE=0xFFE58A28, RED=0xFFD94B4B, WHITE=0xFFFFFFFF;
    private LinearLayout root, content, nav;
    private TextView ramValue, storageValue, tempValue, batteryValue, scoreValue, diagnosis;
    private ProgressBar ramBar, storageBar;
    private Handler handler=new Handler();
    private int page=0;
    private Runnable ticker=new Runnable(){ public void run(){ refreshMetrics(); handler.postDelayed(this,5000); }};

    @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().setStatusBarColor(0xFF172B4D); getWindow().setNavigationBarColor(0xFF172B4D); showPage(0); refreshMetrics(); }
    @Override protected void onResume(){ super.onResume(); refreshMetrics(); handler.removeCallbacks(ticker); handler.postDelayed(ticker,5000); }
    @Override protected void onPause(){ super.onPause(); handler.removeCallbacks(ticker); }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,lp(1,h));}
    private LinearLayout card(){LinearLayout c=column();c.setBackgroundColor(WHITE);pad(c,16,14,16,14);LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(12);c.setLayoutParams(p);return c;}
    private void heading(LinearLayout parent,String s){TextView t=text(s,17,INK,true);pad(t,2,10,0,10);parent.addView(t);}
    private void button(LinearLayout parent,String label,int color,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));b.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=lp(-1,48);p.topMargin=dp(7);parent.addView(b,p);}
    private void showPage(int p){
        page=p; LinearLayout shell=column();shell.setBackgroundColor(BG);setContentView(shell);
        LinearLayout header=column();header.setBackgroundColor(0xFF172B4D);pad(header,20,16,20,18);shell.addView(header,lp(-1,-2));
        header.addView(text("MEIZU 15  ·  BOOSTER",11,0xFF9FB8E9,true));
        header.addView(text(p==0?"手机健康中心":p==1?"应用管理":"维护工具箱",23,WHITE,true));
        header.addView(text("Flyme 7 / Android 7 · 无需 Root",12,0xFFD2DCEE,false));
        ScrollView sc=new ScrollView(this);content=column();pad(content,16,14,16,24);sc.addView(content);shell.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        nav=row();nav.setBackgroundColor(WHITE);shell.addView(nav,lp(-1,58));
        String[] labels={"首页","应用","工具"};for(int i=0;i<3;i++){final int idx=i;TextView n=text(labels[i],14,page==i?BLUE:MUTED,page==i);n.setGravity(Gravity.CENTER);nav.addView(n,new LinearLayout.LayoutParams(0,-1,1));n.setOnClickListener(v->showPage(idx));}
        if(p==0) buildHome(); else if(p==1) buildApps(); else buildTools();
    }
    private void buildHome(){
        LinearLayout hero=card();hero.setBackgroundColor(0xFF203B68);
        hero.addView(text("设备综合状态",14,0xFFD2DCEE,true));
        scoreValue=text("--",36,WHITE,true);hero.addView(scoreValue);
        hero.addView(text("健康评分为诊断参考，不代表真实跑分",11,0xFFB8C9E4,false));content.addView(hero);
        LinearLayout actions=row();content.addView(actions);
        Button scan=new Button(this);scan.setText("立即体检");scan.setAllCaps(false);scan.setTextColor(WHITE);scan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(BLUE));actions.addView(scan,new LinearLayout.LayoutParams(0,dp(48),1));scan.setOnClickListener(v->{refreshMetrics();runSmartCheck();});
        Button opt=new Button(this);opt.setText("一键安全优化");opt.setAllCaps(false);opt.setTextColor(WHITE);opt.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,dp(48),1);op.leftMargin=dp(8);actions.addView(opt,op);opt.setOnClickListener(v->safeOptimize());
        gap(content,14);
        LinearLayout stats=card();heading(stats,"实时设备监控");
        ramValue=text("读取中…",15,INK,true);stats.addView(ramValue);ramBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);stats.addView(ramBar,lp(-1,8));
        gap(stats,10);storageValue=text("读取中…",15,INK,true);stats.addView(storageValue);storageBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);stats.addView(storageBar,lp(-1,8));
        gap(stats,10);LinearLayout rr=row();tempValue=text("电池温度：--",14,INK,true);batteryValue=text("电量：--",14,INK,true);rr.addView(tempValue,new LinearLayout.LayoutParams(0,-2,1));rr.addView(batteryValue);stats.addView(rr);content.addView(stats);
        LinearLayout diag=card();heading(diag,"智能诊断");diagnosis=text("正在分析设备状态…",14,INK,false);diag.addView(diagnosis);button(diag,"查看系统存储管理",BLUE,()->openSettings(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));content.addView(diag);
        LinearLayout wx=card();heading(wx,"常用应用快捷入口");button(wx,"微信专项检查",GREEN,()->appInfo("com.tencent.mm"));button(wx,"打开微信",BLUE,()->launch("com.tencent.mm"));button(wx,"打开抖音",BLUE,()->{if(!launch("com.ss.android.ugc.aweme"))launch("com.ss.android.ugc.aweme.lite");});content.addView(wx);
    }
    private void refreshMetrics(){
        if(page!=0||ramValue==null)return;
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        long used=mi.totalMem-mi.availMem;int rp=(int)(100*used/Math.max(1,mi.totalMem));ramValue.setText("运行内存  "+fmt(used)+" / "+fmt(mi.totalMem)+"   可用 "+fmt(mi.availMem));ramBar.setMax(100);ramBar.setProgress(rp);
        StatFs fs=new StatFs(Environment.getDataDirectory().getPath());long total=fs.getTotalBytes(),free=fs.getAvailableBytes();int sp=(int)(100*(total-free)/Math.max(1,total));storageValue.setText("内部存储  已用 "+fmt(total-free)+" / "+fmt(total)+"   剩余 "+fmt(free));storageBar.setMax(100);storageBar.setProgress(sp);
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));int level=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);int temp=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
        batteryValue.setText("电量 "+(level<0?"--":level+"%"));tempValue.setText("电池温度 "+(temp<0?"--":String.format(Locale.getDefault(),"%.1f℃",temp/10f)));
        int score=100;if(mi.availMem<350L*1024*1024)score-=25;else if(mi.availMem<600L*1024*1024)score-=12;if(free<3L*1024*1024*1024)score-=25;else if(free<6L*1024*1024*1024)score-=10;if(temp>420)score-=25;else if(temp>380)score-=10;if(level>=0&&level<10)score-=5;
        scoreValue.setText(score+"/100");
        StringBuilder d=new StringBuilder();
        if(mi.availMem<500L*1024*1024)d.append("• 可用内存偏低：建议减少不常用后台应用。\n");else d.append("• 可用内存目前尚可。\n");
        if(free<5L*1024*1024*1024)d.append("• 存储空间不足：先检查大文件和应用缓存。\n");else d.append("• 存储空间暂时充足。\n");
        if(temp>420)d.append("• 电池温度偏高：暂停游戏/短视频并自然降温。\n");else if(temp>380)d.append("• 温度略高，建议减少持续高负载。\n");else d.append("• 电池温度在常见范围内。\n");
        d.append("• 微信卡顿优先检查微信自身缓存、版本和网络；不要清除聊天数据。");
        diagnosis.setText(d.toString());
    }
    private void runSmartCheck(){new AlertDialog.Builder(this).setTitle("体检完成").setMessage(diagnosis.getText()+"\n\n已读取内存、存储、电池电量与温度。").setPositiveButton("知道了",null).show();}
    private void safeOptimize(){
        long before=folderSize(getCacheDir());deleteChildren(getCacheDir());System.runFinalization();System.gc();refreshMetrics();
        new AlertDialog.Builder(this).setTitle("安全优化已执行")
          .setMessage("已清理本工具自身的临时缓存（约 "+fmt(before)+"），并请求回收本工具可释放内存。\n\nAndroid 不允许普通应用擅自清理微信等其他应用的私有缓存或强制关闭系统进程。你可以继续进入应用管理，逐个检查不常用应用。")
          .setPositiveButton("应用管理", (d,w)->showPage(1)).setNegativeButton("完成",null).show();
    }
    private long folderSize(File f){if(f==null||!f.exists())return 0;if(f.isFile())return f.length();long n=0;File[] a=f.listFiles();if(a!=null)for(File x:a)n+=folderSize(x);return n;}
    private void deleteChildren(File f){File[] a=f.listFiles();if(a!=null)for(File x:a)deleteRec(x);}
    private void deleteRec(File f){if(f.isDirectory()){File[] a=f.listFiles();if(a!=null)for(File x:a)deleteRec(x);}f.delete();}
    private void buildApps(){
        LinearLayout intro=card();intro.addView(text("已安装应用",18,INK,true));intro.addView(text("点应用名称可启动；点“管理”进入系统应用详情，可查看权限、耗电和缓存。",13,MUTED,false));content.addView(intro);
        PackageManager pm=getPackageManager();List<ApplicationInfo> apps=pm.getInstalledApplications(0);Collections.sort(apps,(a,b)->pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
        int count=0;for(ApplicationInfo ai:apps){if((ai.flags&ApplicationInfo.FLAG_SYSTEM)!=0)continue;count++;LinearLayout c=card();LinearLayout r=row();android.graphics.drawable.Drawable icon=pm.getApplicationIcon(ai);ImageView iv=new ImageView(this);iv.setImageDrawable(icon);r.addView(iv,lp(40,40));LinearLayout names=column();pad(names,10,0,0,0);names.addView(text(pm.getApplicationLabel(ai).toString(),15,INK,true));names.addView(text(ai.packageName,10,MUTED,false));r.addView(names,new LinearLayout.LayoutParams(0,-2,1));c.addView(r);LinearLayout btns=row();Button open=new Button(this);open.setText("打开");open.setAllCaps(false);btns.addView(open,new LinearLayout.LayoutParams(0,dp(42),1));open.setOnClickListener(v->launch(ai.packageName));Button manage=new Button(this);manage.setText("管理");manage.setAllCaps(false);btns.addView(manage,new LinearLayout.LayoutParams(0,dp(42),1));manage.setOnClickListener(v->appInfo(ai.packageName));c.addView(btns);content.addView(c);}
        if(count==0)content.addView(text("没有读取到第三方应用。",14,MUTED,false));
    }
    private void buildTools(){
        LinearLayout c=card();heading(c,"系统维护");button(c,"打开电池与耗电管理",BLUE,()->openSettings(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)));button(c,"打开应用管理",BLUE,()->openSettings(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)));button(c,"打开存储空间",BLUE,()->openSettings(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));button(c,"开发者选项（动画缩放）",BLUE,()->openSettings(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)));button(c,"无障碍/权限设置",BLUE,()->openSettings(new Intent(Settings.ACTION_SETTINGS)));content.addView(c);
        LinearLayout wx=card();heading(wx,"微信专项");button(wx,"进入微信应用详情",GREEN,()->appInfo("com.tencent.mm"));button(wx,"启动微信",GREEN,()->launch("com.tencent.mm"));wx.addView(text("建议：微信内“我 → 设置 → 通用 → 存储空间”检查缓存。不要点清理聊天记录或删除聊天文件。",13,MUTED,false));content.addView(wx);
        LinearLayout note=card();heading(note,"功能边界说明");note.addView(text("本工具可实时监测本机内存、存储和电池信息，清理自身临时文件，并提供应用管理入口。Android 7 无 Root 环境下，第三方应用不能直接修改 CPU/GPU 频率、删除其他应用私有缓存或关闭系统服务。任何显示为“已优化”的项目都必须确实执行，不会伪造释放内存数字。",13,MUTED,false));content.addView(note);
    }
    private boolean launch(String pkg){try{Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i==null){Toast.makeText(this,"未安装该应用",Toast.LENGTH_SHORT).show();return false;}startActivity(i);return true;}catch(Exception e){return false;}}
    private void appInfo(String pkg){try{Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+pkg));startActivity(i);}catch(Exception e){openSettings(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));}}
    private void openSettings(Intent i){try{startActivity(i);}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception ignored){Toast.makeText(this,"系统设置无法打开",Toast.LENGTH_SHORT).show();}}}
    private String fmt(long n){return String.format(Locale.getDefault(),"%.2f GB",n/1073741824.0);}
}
