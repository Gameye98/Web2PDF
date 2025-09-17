package com.gameye98.web2pdf;

import android.content.Context;
import android.content.pm.PackageManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.app.Activity;
import android.Manifest;
import java.util.Map;
import java.util.HashMap;
import android.os.Build;

public class PermissionUtils {
    Activity MainActivity;
    static Map<String,Integer> requestCode = new HashMap<String,Integer>();

    //checkInstallPermission();
    //checkPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE, STORAGE_PERMISSION_CODE);
    /*
     public void checkPermission(String permission, int requestCode) {
     if(ContextCompat.checkSelfPermission(MainActivity.this, permission) == PackageManager.PERMISSION_DENIED) {
     ActivityCompat.requestPermissions(MainActivity.this, new String[]{permission}, requestCode);
     }
     }
     */
    public PermissionUtils(Activity activity) {
        MainActivity = activity;
    }
    public void checkAllPermissions() {
        String[] allPermissions = {
            Manifest.permission.INTERNET,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE
        };
        int counter = 1;
        for(String permissionx : allPermissions) {
            requestCode.put(permissionx, counter);
            counter++;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            ActivityCompat.requestPermissions(MainActivity, allPermissions, 1001);
        }
    }
    /*
     private void checkInstallPermission() {
     try {
     Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
     intent.setData(Uri.parse("package:sec.blackhole.app"));
     startActivity(intent);
     } catch(Exception e) {
     e.printStackTrace();
     }
     }
     */
    /*
	 private void checkAudioPermission() {
	 if(ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
	 ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 10);
	 }
	 }
	 private boolean checkPermission() {
	 /*
	 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
	 return Environment.isExternalStorageManager();
	 } else {
	 int result = ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE);
	 int result1 = ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
	 return result == PackageManager.PERMISSION_GRANTED && result1 == PackageManager.PERMISSION_GRANTED;
	 //}
	 }
	 */
    /*
	 private void requestPermission() {
	 // Storage External Permission
	 /*
	 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
	 try {
	 Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
	 intent.addCategory("android.intent.category.DEFAULT");
	 intent.setData(Uri.parse(String.format("package:%s",getApplicationInfo().packageName)));
	 startActivityForResult(intent, STORAGE_PERMISSION_CODE); //2296);
	 } catch (Exception e) {
	 Intent intent = new Intent();
	 intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
	 startActivityForResult(intent, STORAGE_PERMISSION_CODE); //2296);
	 }
	 } else {
	 //below android 11
	 ActivityCompat.requestPermissions(MainActivity.this, new String[]{}, STORAGE_PERMISSION_CODE);
	 //}
	 }*/
    public static boolean isPermissionGranted(Context context, String permission) {
        return ActivityCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }
    public static void requestPermissionIfNeeded(Activity activity, String permission) {
        if (!isPermissionGranted(activity, permission)) {
            ActivityCompat.requestPermissions(activity, new String[]{permission}, requestCode.get(permission));
        }
	}
}
