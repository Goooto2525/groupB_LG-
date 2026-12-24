package jp.ac.meijou.android.groupb_lg_;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private Switch switch1, switch2, switch3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_restrict);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sharedPreferences = getSharedPreferences("AppLockPrefs", MODE_PRIVATE);

        switch1 = findViewById(R.id.switch_button_1);
        switch2 = findViewById(R.id.switch_button_2);
        switch3 = findViewById(R.id.switch_button_3);

        // 保存された状態をロード
        switch1.setChecked(sharedPreferences.getBoolean("lock_1", false));
        switch2.setChecked(sharedPreferences.getBoolean("lock_2", false));
        switch3.setChecked(sharedPreferences.getBoolean("lock_3", false));

        switch1.setOnCheckedChangeListener((buttonView, isChecked) ->
                sharedPreferences.edit().putBoolean("lock_1", isChecked).apply());
        switch2.setOnCheckedChangeListener((buttonView, isChecked) ->
                sharedPreferences.edit().putBoolean("lock_2", isChecked).apply());
        switch3.setOnCheckedChangeListener((buttonView, isChecked) ->
                sharedPreferences.edit().putBoolean("lock_3", isChecked).apply());

        findViewById(R.id.button_back).setOnClickListener(v -> finish());
        findViewById(R.id.button_home).setOnClickListener(v -> finish());
    }
}
