package com.cfks.goosedroid;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.cfks.goosedroid.GooseDesktop.TheGoose;

import java.util.*;
import jiesheng.*;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class MainActivity extends AppCompatActivity
{
	private MaterialToolbar DefToolBar;
	private Switch GooseDroid;
	private Switch EnableMods;
	private Switch SilenceSounds;
	private Switch Task_CanAttackMouse;
	private Switch AttackRandomly;
	private Switch UseCustomColors;
	private Switch ShowShadow;
	private EditText GooseDefaultWhite;
	private EditText GooseDefaultOrange;
	private EditText GooseDefaultOutline;
	private EditText MinWanderingTimeSeconds;
	private EditText MaxWanderingTimeSeconds;
	private EditText FirstWanderTimeSeconds;
	private EditText DrawSize;
	private MaterialButton SaveConfig;
	private MaterialButton Update;
	
	private String ConfigFilePath = "";
	private 权限申请 权限申请1;
	private WindowManager wm1;
	private WindowManager.LayoutParams wmlay1;
	private GooseView gooseView;
	@Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		DefToolBar = findViewById(R.id.DefToolBar);
		GooseDroid = findViewById(R.id.GooseDroid);
		EnableMods = findViewById(R.id.EnableMods);
		SilenceSounds = findViewById(R.id.SilenceSounds);
		Task_CanAttackMouse = findViewById(R.id.TaskCanAttackMouse);
		AttackRandomly = findViewById(R.id.AttackRandomly);
		UseCustomColors = findViewById(R.id.UseCustomColors);
		ShowShadow = findViewById(R.id.ShowShadow);
		GooseDefaultWhite = findViewById(R.id.GooseDefaultWhite);
		GooseDefaultOrange = findViewById(R.id.GooseDefaultOrange);
		GooseDefaultOutline = findViewById(R.id.GooseDefaultOutline);
		MinWanderingTimeSeconds = findViewById(R.id.MinWanderingTimeSeconds);
		MaxWanderingTimeSeconds = findViewById(R.id.MaxWanderingTimeSeconds);
		FirstWanderTimeSeconds = findViewById(R.id.FirstWanderTimeSeconds);
		DrawSize = findViewById(R.id.DrawSize);
		SaveConfig = findViewById(R.id.SaveConfig);
		Update = findViewById(R.id.Update);
		
		权限申请1 = new 权限申请(this);
		读入配置文件();



		//监听组件
		this.setSupportActionBar(DefToolBar);

		GooseDroid.setOnCheckedChangeListener(new Switch.OnCheckedChangeListener(){
			@SuppressLint("RtlHardcoded")
            @Override
			public void onCheckedChanged(CompoundButton cb,boolean 是否开启){
				try{
				if(是否开启){
					if(!权限申请1.是否有悬浮窗权限()){
						GooseDroid.setChecked(false);
						应用操作.弹出提示(MainActivity.this,getText(R.string.PleaseEnableFloatingWindowPermission));
						权限申请1.申请悬浮窗权限();
					}else{
						//KeepLive.INSTANCE.startIgnoreBattery(this,foregroundNotification);
						ConfigureActivity ca = new ConfigureActivity(MainActivity.this);
						ca.readFromSD(ConfigFilePath);
						gooseView = new GooseView(MainActivity.this,ca);
						wm1=(WindowManager)getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
						wmlay1 = new WindowManager.LayoutParams();
						//当前悬浮窗口位于phone层
						if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
							wmlay1.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
						} else {
							wmlay1.type = WindowManager.LayoutParams.TYPE_PHONE;
						}
						wmlay1.format=PixelFormat.RGBA_8888; //悬浮窗口背景设为透明
						wmlay1.gravity=Gravity.RIGHT | Gravity.TOP;
						wmlay1.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
							| WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
							| WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;//属性设置
						wmlay1.x = 0;
						wmlay1.y = 0;
						wmlay1.width = 系统操作.取屏幕宽度(MainActivity.this);
						wmlay1.height = 系统操作.取屏幕高度(MainActivity.this);
						wm1.addView(gooseView, wmlay1);
						应用操作.弹出提示(MainActivity.this,getText(R.string.GooseDroidEnable));
					}
				}else{
					wm1.removeView(gooseView);
					gooseView = null;
					应用操作.弹出提示(MainActivity.this,getText(R.string.GooseDroidDisable));
				}
			}catch(Exception e){
				e.printStackTrace();
				errorAlert(e);
			}
			}
		});

		ShowShadow.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				TheGoose.setShowShadow(ShowShadow.isChecked());
			}
		});

		DrawSize.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
				try{
					GooseView.DrawSize = Float.parseFloat(DrawSize.getText().toString());
				} catch (Exception e) {
					e.printStackTrace();
					errorAlert(e);
				}
				return false;
			}
		});

		SaveConfig.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				SaveConfigFile();
				应用操作.弹出提示(view.getContext(),getText(R.string.SaveSuccessfully));
			}
		});

		Update.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				UpdateConfigWithColor();
			}
		});

    }

    private void errorAlert(Exception e){
		//show message
    	应用操作.信息框(MainActivity.this,MainActivity.class.getName() + "-Error",e.toString());
    }
	private void 读入配置文件(){
		try{
			ConfigFilePath = 存储卡操作.取私有目录路径(this) +"/config.ini";

			if(!文件操作.文件是否存在(ConfigFilePath)){
				文件操作.写出资源文件(this,"config.ini", ConfigFilePath);
			}
			ConfigureActivity ca = new ConfigureActivity(MainActivity.this);
			ca.readFromSD(ConfigFilePath);
			EnableMods.setChecked(string2boolean(ca.getIniKey("EnableMods")));
			SilenceSounds.setChecked(string2boolean(ca.getIniKey("SilenceSounds")));
			Task_CanAttackMouse.setChecked(string2boolean(ca.getIniKey("Task_CanAttackMouse")));
			AttackRandomly.setChecked(string2boolean(ca.getIniKey("AttackRandomly")));
			UseCustomColors.setChecked(string2boolean(ca.getIniKey("UseCustomColors")));
			ShowShadow.setChecked(string2boolean(ca.getIniKey("ShowShadow")));
			TheGoose.setShowShadow(ShowShadow.isChecked());
			//set EditText text
			设置文本框内容(GooseDefaultWhite,ca.getIniKey("GooseDefaultWhite"));
			设置文本框内容(GooseDefaultOrange,ca.getIniKey("GooseDefaultOrange"));
			设置文本框内容(GooseDefaultOutline,ca.getIniKey("GooseDefaultOutline"));
			设置文本框内容(MinWanderingTimeSeconds,ca.getIniKey("MinWanderingTimeSeconds"));
			设置文本框内容(MaxWanderingTimeSeconds,ca.getIniKey("MaxWanderingTimeSeconds"));
			设置文本框内容(FirstWanderTimeSeconds,ca.getIniKey("FirstWanderTimeSeconds"));
			设置文本框内容(DrawSize,ca.getIniKey("DrawSize"));

			UpdateConfigWithColor();

			应用操作.弹出提示(MainActivity.this,"Reading the configuration file successfully.");
		}catch(Exception e){
			e.printStackTrace();
			errorAlert(e);
		}
	}

	public void UpdateConfigWithColor(){
		if(UseCustomColors.isChecked()) {
			TheGoose.BodyColor = 转换操作.转换颜色(GooseDefaultWhite.getText().toString());
			TheGoose.FootColor = 转换操作.转换颜色(GooseDefaultOrange.getText().toString());
			TheGoose.MouthColor = 转换操作.转换颜色(GooseDefaultOrange.getText().toString());
			TheGoose.OutLineColor = 转换操作.转换颜色(GooseDefaultOutline.getText().toString());
		}
	}
	
	public static boolean string2boolean(String str){
		return Boolean.parseBoolean(str.toLowerCase());
	}
	private void 设置文本框内容(EditText 文本框,String 内容){
		文本框.setText(内容.toCharArray(),0,内容.length());
	}
	@Override
    protected void onDestroy() {
        super.onDestroy();
		if(GooseDroid.isChecked()){
			wm1.removeView(gooseView);
			gooseView = null;
		}
    }
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		//add的参数（菜单项的组号，ID，排序号，标题）
		menu.clear();
		menu.add(1,1,1,getText(R.string.ConfigFilePath));
		menu.add(1,2,2,getText(R.string.ResetDefaultConfig));
		menu.add(1,3,3,getText(R.string.SaveConfig));
		menu.add(1,4,4,getText(R.string.About));
		return true;
	}

    private void reStartActivity() {
		Intent intent = getIntent();
		finish();
		startActivity(intent);
	}
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// TODO: Implement this method
		switch(item.getItemId()){
			case 1:
				ShowDialog("Config File Path", ConfigFilePath);
				break;
			case 2:
				if(文件操作.文件是否存在(ConfigFilePath)){
					文件操作.删除文件(ConfigFilePath);
				}
				文件操作.写出资源文件(this,"config.ini", ConfigFilePath);
				应用操作.弹出提示(this,getText(R.string.ResetSuccessfully));
				reStartActivity();
				break;
			case 3:
				SaveConfigFile();
				应用操作.弹出提示(this,getText(R.string.SaveSuccessfully));
				break;
			case 4:
				String about= "by:\n" +
                        "1.caofangkuai\n" +
                        " YouTube:@caofangkuai\n" +
                        " BiliBili:space.bilibili.com/3546724471671510\n" +
                        "2.CookieBox\n" +
                        " Youtube:@CookieBoxCHN\n" +
                        " BiliBili:space.bilibili.com/648318676\n\n" +
                        "Github:github.com/caofangkuai/GooseDroid\n"+
						"Thank you for liking this app!";
				MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
						.setTitle(getText(R.string.About))
						.setMessage(about)
						.setPositiveButton(getText(R.string.Confirm), (dialog, which) -> {
							// 确定按钮点击事件
						})
						.setNegativeButton(R.string.Copy, (dialog, which) -> {
							// 取消按钮点击事件
							系统操作.置剪切板文本(this,about);
						});
				builder.show();
				break;
		}
		return super.onOptionsItemSelected(item);
	}

	public void ShowDialog(String title,String message){
		MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
				.setTitle(title)
				.setMessage(message)
				.setPositiveButton(getText(R.string.Confirm), (dialog, which) -> {
					// 确定按钮点击事件
				})
				.setNegativeButton(R.string.Cancel, (dialog, which) -> {
					// 取消按钮点击事件
				});

// 显示对话框
		builder.show();
	}

	public void SaveConfigFile(){
		try{
			ConfigureActivity ca=new ConfigureActivity(this);
			Properties prop = new Properties();
			prop.put("EnableMods",captureName(String.valueOf(EnableMods.isChecked())));
			prop.put("SilenceSounds",captureName(String.valueOf(SilenceSounds.isChecked())));
			prop.put("Task_CanAttackMouse",captureName(String.valueOf(Task_CanAttackMouse.isChecked())));
			prop.put("AttackRandomly",captureName(String.valueOf(AttackRandomly.isChecked())));
			prop.put("UseCustomColors",captureName(String.valueOf(UseCustomColors.isChecked())));
			prop.put("ShowShadow",captureName(String.valueOf(ShowShadow.isChecked())));
			prop.put("GooseDefaultWhite",GooseDefaultWhite.getText().toString());
			prop.put("GooseDefaultOrange",GooseDefaultOrange.getText().toString());
			prop.put("GooseDefaultOutline",GooseDefaultOutline.getText().toString());
			prop.put("MinWanderingTimeSeconds",MinWanderingTimeSeconds.getText().toString());
			prop.put("MaxWanderingTimeSeconds",MaxWanderingTimeSeconds.getText().toString());
			prop.put("FirstWanderTimeSeconds",FirstWanderTimeSeconds.getText().toString());
			prop.put("DrawSize",DrawSize.getText().toString());
			ca.saveFiletoSD(ConfigFilePath,prop);
		}catch(Exception e){
			e.printStackTrace();
			errorAlert(e);
		}
	}
	private String captureName(String name) {
		name = name.substring(0, 1).toUpperCase() + name.substring(1);
		return  name;
	}
}
