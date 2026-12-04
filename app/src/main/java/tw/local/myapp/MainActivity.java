package tw.local.myapp;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 範本首頁：證明「GitHub 自動打包 → 手機安裝」這條路是通的。
 * 開始做自己的 App 時，請 Claude 依照 CLAUDE.md 的規則改寫這裡。
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText(R.string.hello_title);
        title.setTextSize(26);
        title.setTextColor(Color.parseColor("#14213D"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView body = new TextView(this);
        body.setText(getString(R.string.hello_body, versionName()));
        body.setTextSize(16);
        body.setTextColor(Color.parseColor("#5A6688"));
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, dp(12), 0, dp(24));
        root.addView(body);

        Button btn = new Button(this);
        btn.setText(R.string.hello_button);
        btn.setOnClickListener(v ->
                Toast.makeText(this, R.string.hello_toast, Toast.LENGTH_SHORT).show());
        root.addView(btn);

        setContentView(root);
    }

    private String versionName() {
        try {
            PackageInfo p = getPackageManager().getPackageInfo(getPackageName(), 0);
            return p.versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
