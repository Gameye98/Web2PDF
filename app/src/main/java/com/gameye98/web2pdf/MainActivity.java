package com.gameye98.web2pdf;
 
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.view.View;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import android.widget.Toast;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import android.view.ViewGroup;
import android.graphics.Color;
import android.content.Intent;
import android.graphics.Typeface;
import android.widget.AdapterView;
import android.os.Build;
import android.widget.AdapterView.OnItemClickListener;
import android.content.Context;

public class MainActivity extends Activity {
	TextView banner;
	EditText inputUrl;
	Button openBtn,clearBtn;
	ScrollView tscroll;
	ListView lview;
	ArrayAdapter<String> adapter;
	List<String> data = new ArrayList<String>();
	String historyFile = "/sdcard/Download/.web2pdf_history";
	String outDir = "/sdcard/Download";
	Typeface tf;
	PermissionUtils permutils;
    
	public void deleteRecursively(File file) {
        try {
            if(file.isDirectory()) {
                for(File f : file.listFiles()) {
                    deleteRecursively(f);
                }
            }
            file.delete();
        } catch(Exception e) {
            toast(e.toString());
        }
	}
	public void toast(String text) {
		Toast.makeText(getApplicationContext(), text, Toast.LENGTH_SHORT).show();
	}
	private void setup() {
		File dirout = new File(outDir);
		if(dirout.exists()) {
			if(dirout.isFile()) {
				dirout.delete();
				dirout.mkdir();
			}
		} else {
			dirout.mkdir();
		}
		File histout = new File(historyFile);
		if(histout.exists()) {
			if(histout.isDirectory()) {
				deleteRecursively(histout);
			}
		} else {
			try {
				new FileOutputStream(histout);
			} catch(Exception e) {
				toast(e.toString());
			}
		}
		banner.setTextSize(16);
		openBtn.setTextSize(16);
		inputUrl.setTextSize(16);
	}
	private void loadData() {
		File histfile = new File(historyFile);
		try {
			InputStream stream = new FileInputStream(histfile);
			int size = stream.available();
			byte[] buffer = new byte[size];
			stream.read(buffer);
			stream.close();
			String content = new String(buffer);
			adapter.clear();
			String[] contents = content.split("\012");
			for(String line : contents) {
				if(line.trim().equals("")) {
					continue;
				}
				adapter.add(line);
			}
			adapter.notifyDataSetChanged();
		} catch(Exception e) {
			toast(e.toString());
			adapter.clear();
			adapter.notifyDataSetChanged();
		}
	}
	private void storeData() {
		try {
			String[] items = data.toArray(new String[0]);
			FileOutputStream out = new FileOutputStream(historyFile);
			out.write(String.join("\012", items).getBytes());
			out.close();
		} catch(Exception e) {
			toast(e.toString());
		}
	}
	private void print(String text) {
		banner.append(text+"\012");
	}
	private void logo() {
		print(" _ _ _     _   ___ _____ ____  _____ ");
		print("| | | |___| |_|_  |  _  |    \\|   __|");
		print("| | | | -_| . |  _|   __|  |  |   __|");
		print("|_____|___|___|___|__|  |____/|__|   ");
		print("                                     ");
		print("");
		print("Date: Wed Sep 17 21:32:42 2025");
		print("Developer: Gameye98");
		print("[[ BlackHole Security & Schadenfreude ]]");
	}
	public void copyToClipboard(String content) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
			final android.content.ClipboardManager clipboardManager = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
			final android.content.ClipData clipData = android.content.ClipData.newPlainText(null, content);
			clipboardManager.setPrimaryClip(clipData);
		} else {
			final android.text.ClipboardManager clipboardManager = (android.text.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
			clipboardManager.setText(content);
		}
		toast("Copied to clipboard!");
	}
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		setTitle("Web2PDF");
        banner = findViewById(R.id.banner);
		inputUrl = findViewById(R.id.inputUrl);
		openBtn = findViewById(R.id.openBtn);
		clearBtn = findViewById(R.id.clearBtn);
		lview = findViewById(R.id.lview);
		tf = Typeface.createFromAsset(getAssets(), "fonts/FSEX300.ttf");
		banner.setTypeface(tf);
		inputUrl.setTypeface(tf);
		openBtn.setTypeface(tf);
		permutils = new PermissionUtils(this);
		permutils.checkAllPermissions();
		setup();
		adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, data) {
			@Override
			public View getView(int position, View convertView, ViewGroup parent) {
				TextView view = (TextView) super.getView(position,convertView,parent);
				if(convertView == null) {
					view.setTextColor(Color.parseColor("#00FF00"));
					view.setTypeface(tf);
					view.setTextSize(16);
					view.setBackgroundColor(Color.parseColor("#2C2C2C"));
				}
				return view;
			}
		};
		adapter.notifyDataSetChanged();
		lview.setAdapter(adapter);
		loadData();
		logo();
		openBtn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				String urlAddress = inputUrl.getText().toString();
				boolean isexists = false;
				for(int x = 0;x < adapter.getCount();x++) {
					if(adapter.getItem(x).contains(urlAddress)) {
						isexists = true;
						break;
					}
				}
				if(!isexists) {
					adapter.insert(urlAddress,0);
				}
				storeData();
				Intent intent = new Intent(MainActivity.this, Web2PDF.class);
				intent.putExtra("url", urlAddress);
				startActivity(intent);
			}
		});
		clearBtn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				inputUrl.setText("");
			}
		});
		lview.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int whichButton, long longNum) {
				try {
					copyToClipboard(adapter.getItem(whichButton));
					inputUrl.setText(adapter.getItem(whichButton));
				} catch(Exception e) {
					toast(e.toString());
				}
			}
		});
    }
	
} 
