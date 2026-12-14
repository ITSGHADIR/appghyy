package com.macrodeck.hider;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String KEY = "policy_control";
    private static final String CMD =
            "adb shell pm grant com.macrodeck.hider android.permission.WRITE_SECURE_SETTINGS";

    private Switch toggle;
    private CheckBox navBox;
    private TextView info;
    private boolean updating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("إخفاء شريط الحالة");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);

        toggle = new Switch(this);
        toggle.setText("تشغيل الإخفاء");
        toggle.setTextSize(20);
        toggle.setPadding(0, pad, 0, pad);

        navBox = new CheckBox(this);
        navBox.setText("إخفاء أزرار التنقل أيضاً");

        info = new TextView(this);
        info.setTextSize(15);
        info.setTextIsSelectable(true);
        info.setPadding(0, pad, 0, 0);

        root.addView(title);
        root.addView(toggle);
        root.addView(navBox);
        root.addView(info);
        setContentView(root);

        CompoundButton.OnCheckedChangeListener listener = (b, checked) -> {
            if (!updating) apply(toggle.isChecked());
        };
        toggle.setOnCheckedChangeListener(listener);
        navBox.setOnCheckedChangeListener(listener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private boolean hasPermission() {
        return checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void refresh() {
        updating = true;
        String v = Settings.Global.getString(getContentResolver(), KEY);
        boolean on = v != null && v.startsWith("immersive.");
        toggle.setChecked(on);
        navBox.setChecked(v != null && v.startsWith("immersive.full"));
        updating = false;

        if (hasPermission()) {
            info.setText(on ? "الحالة: شغّال. اسحب من أعلى الشاشة لإظهار الشريط مؤقتاً."
                            : "الحالة: متوقف.");
        } else {
            showPermissionHelp();
        }
    }

    private void showPermissionHelp() {
        info.setText("لازم تعطي التطبيق صلاحية مرة وحدة من الكمبيوتر.\n"
                + "فعّل وضع المطوّر ثم تصحيح USB، وصّل الموبايل بكابل، ونفّذ الأمر:\n\n"
                + CMD);
    }

    private void apply(boolean on) {
        if (!hasPermission()) {
            updating = true;
            toggle.setChecked(false);
            updating = false;
            showPermissionHelp();
            return;
        }
        try {
            String value = null;
            if (on) {
                value = navBox.isChecked() ? "immersive.full=*" : "immersive.status=*";
            }
            Settings.Global.putString(getContentResolver(), KEY, value);
            refresh();
        } catch (SecurityException e) {
            showPermissionHelp();
        }
    }
}
