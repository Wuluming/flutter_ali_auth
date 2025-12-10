package com.fluttercandies.flutter_ali_auth.mask;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.fluttercandies.flutter_ali_auth.AuthClient;
import com.fluttercandies.flutter_ali_auth.utils.Constant;
import com.fluttercandies.flutter_ali_auth.R;
import com.mobile.auth.gatewayauth.PhoneNumberAuthHelper;

public class DecoyMaskActivity extends Activity {

    public static final String TAG = DecoyMaskActivity.class.getSimpleName();

    private boolean isFinishing = false;
    public boolean isPause = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        Log.i(TAG, "onCreate");
        AuthClient authClient = AuthClient.getInstance();
        AuthClient.decoyMaskActivity = this;
        // override the auth path open enter animation
        if (authClient.getAuthModel().getAuthUIStyle() == Constant.DIALOG_PORT) {
            overridePendingTransition(R.anim.zoom_in, R.anim.stay_animation);
        } else {
            overridePendingTransition(R.anim.slide_up, R.anim.stay_animation);
        }

        PhoneNumberAuthHelper authHelper = authClient.mAuthHelper;

        // 重新设置 listener，确保回调能正确触发
        authHelper.setAuthListener(authClient.getTokenResultListener());

        authHelper.getLoginToken(this.getBaseContext(), authClient.getLoginTimeout());
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onPause() {
        Log.i(TAG, "onPause");
        isPause = true;
        super.onPause();
    }

    @Override
    protected void onResume() {
        Log.i(TAG, "onResume");
        if (isPause) {
            finish();
        }
        super.onResume();
    }

    @Override
    public void finish() {
        if (isFinishing) {
            return;
        }
        isFinishing = true;
        super.finish();
        Log.i(TAG, "finish");
        AuthClient.decoyMaskActivity = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
