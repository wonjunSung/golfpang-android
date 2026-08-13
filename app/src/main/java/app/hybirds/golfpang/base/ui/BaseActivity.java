package app.hybirds.golfpang.base.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import app.hybirds.golfpang.base.BaseApplication;


/**
 * BaseActivity.java
 * 
 * - 클래스 설명 코멘트
 *
 * @author exception
 *
 * @기능설명 - 기능설명 코멘트...
 *
 * @history 2016. 1. 13. Create : exception
 */
public class BaseActivity extends AppCompatActivity {

	protected BaseApplication app;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		app = (BaseApplication)getApplication();
	}

    protected void onNewIntent(Intent intent) {
		super.onNewIntent(intent);
	}
}
