package com.inari.sms.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.ai.AiClient;
import com.inari.sms.detection.ActivityRecognitionHelper;
import com.inari.sms.detection.DndHelper;
import com.inari.sms.detection.DrivingHelper;
import com.inari.sms.detection.DrivingNotificationHelper;
import com.inari.sms.util.crypto.EncryptedPrefs;
import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private EditText apiUrl, apiKey;
    private Spinner modelSpinner;
    private Button fetchModelsBtn, validateBtn, grantDndBtn, setDriverBtn, setPassengerBtn;
    private Switch autoThemeSw, drivingSw, dndSw, coreSw;
    private TextView dndStatusTv, drivingStatusTv;
    private EncryptedPrefs prefs;
    private final List<String> availableModels = new ArrayList<>();
    private ArrayAdapter<String> modelAdapter;
    private AlertDialog drivingDialog;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        prefs = SmsAutoResponderApp.get().getPrefs();

        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(padding, padding, padding, padding);

        // API Configuration Section
        apiUrl = new EditText(this); apiUrl.setHint("API URL");
        apiKey = new EditText(this); apiKey.setHint("API Key");

        TextView modelLabel = new TextView(this);
        modelLabel.setText("Detected API Model:");

        modelSpinner = new Spinner(this);
        modelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableModels);
        modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modelSpinner.setAdapter(modelAdapter);

        fetchModelsBtn = new Button(this);
        fetchModelsBtn.setText("Detect Models");

        // Theme Switch
        autoThemeSw = new Switch(this);
        autoThemeSw.setText("Follow system theme");

        // DND Automatic Detection Section
        dndSw = new Switch(this);
        dndSw.setText("Auto-detect system DND mode");
        dndStatusTv = new TextView(this);

        grantDndBtn = new Button(this);
        grantDndBtn.setText("Grant DND Permission");

        // Driving Automatic Detection Section
        drivingSw = new Switch(this);
        drivingSw.setText("Auto-detect driving mode");
        drivingStatusTv = new TextView(this);

        LinearLayout roleContainer = new LinearLayout(this);
        roleContainer.setOrientation(LinearLayout.HORIZONTAL);
        setDriverBtn = new Button(this); setDriverBtn.setText("I am Driver");
        setPassengerBtn = new Button(this); setPassengerBtn.setText("I am Passenger");
        roleContainer.addView(setDriverBtn);
        roleContainer.addView(setPassengerBtn);

        coreSw = new Switch(this);
        coreSw.setText("Core deferred mode");

        validateBtn = new Button(this);
        validateBtn.setText("Validate API");

        root.addView(apiUrl);
        root.addView(apiKey);
        root.addView(modelLabel);
        root.addView(modelSpinner);
        root.addView(fetchModelsBtn);
        root.addView(autoThemeSw);
        root.addView(dndSw);
        root.addView(dndStatusTv);
        root.addView(grantDndBtn);
        root.addView(drivingSw);
        root.addView(drivingStatusTv);
        root.addView(roleContainer);
        root.addView(coreSw);
        root.addView(validateBtn);

        scrollView.addView(root);
        setContentView(scrollView);

        // Populate saved values
        String savedUrl = prefs.getString("api_url", "");
        String savedKey = prefs.getString("api_key", "");
        String savedModel = prefs.getString("model", "");

        apiUrl.setText(savedUrl);
        apiKey.setText(savedKey);

        if (!savedModel.isEmpty()) {
            availableModels.add(savedModel);
            modelAdapter.notifyDataSetChanged();
            modelSpinner.setSelection(0);
        }

        boolean followSystemTheme = prefs.getBoolean("follow_system_theme", true);
        autoThemeSw.setChecked(followSystemTheme);

        boolean dndAuto = prefs.getBoolean("dnd_auto_detect", true);
        dndSw.setChecked(dndAuto);

        boolean drivingAuto = prefs.getBoolean("driving_auto_detect", true);
        drivingSw.setChecked(drivingAuto);

        coreSw.setChecked(prefs.getBoolean("core_deferred_mode", true));

        updateDndStatus();
        updateDrivingStatus();

        // Model selection listener
        modelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < availableModels.size()) {
                    String selected = availableModels.get(position);
                    prefs.putString("model", selected);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        fetchModelsBtn.setOnClickListener(v -> performModelDetection(true));

        autoThemeSw.setOnCheckedChangeListener((b, checked) -> {
            prefs.putBoolean("follow_system_theme", checked);
            int targetMode = checked ? AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM : AppCompatDelegate.MODE_NIGHT_NO;
            if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
                AppCompatDelegate.setDefaultNightMode(targetMode);
            }
        });

        dndSw.setOnCheckedChangeListener((b, checked) -> {
            prefs.putBoolean("dnd_auto_detect", checked);
            updateDndStatus();
        });

        drivingSw.setOnCheckedChangeListener((b, checked) -> {
            prefs.putBoolean("driving_auto_detect", checked);
            if (checked) {
                new ActivityRecognitionHelper(this).startAutoDetection();
            } else {
                new ActivityRecognitionHelper(this).stopAutoDetection();
            }
            updateDrivingStatus();
        });

        setDriverBtn.setOnClickListener(v -> {
            prefs.putString("driving_role", "driver");
            DrivingNotificationHelper.cancelNotification(this);
            Toast.makeText(this, "Set to Driver (Auto-Reply Active)", Toast.LENGTH_SHORT).show();
            updateDrivingStatus();
        });

        setPassengerBtn.setOnClickListener(v -> {
            prefs.putString("driving_role", "passenger");
            DrivingNotificationHelper.cancelNotification(this);
            Toast.makeText(this, "Set to Passenger (Auto-Reply Disabled)", Toast.LENGTH_SHORT).show();
            updateDrivingStatus();
        });

        grantDndBtn.setOnClickListener(v -> {
            Intent intent = DndHelper.getNotificationPolicyAccessIntent();
            if (intent != null) {
                startActivity(intent);
            }
        });

        coreSw.setOnCheckedChangeListener((b, checked) -> prefs.putBoolean("core_deferred_mode", checked));

        validateBtn.setOnClickListener(v -> {
            prefs.putString("api_url", apiUrl.getText().toString());
            prefs.putString("api_key", apiKey.getText().toString());
            performModelDetection(false);
            new Thread(() -> {
                AiClient c = new AiClient(this);
                boolean ok = c.validate();
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, ok ? "API OK" : "API Error", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });

        // Auto-fetch models on start if URL is configured
        if (!savedUrl.isEmpty()) {
            performModelDetection(false);
        }
    }

    private void performModelDetection(boolean showToast) {
        String url = apiUrl.getText().toString().trim();
        String key = apiKey.getText().toString().trim();
        if (url.isEmpty()) {
            if (showToast) Toast.makeText(this, "Please enter API URL first", Toast.LENGTH_SHORT).show();
            return;
        }

        prefs.putString("api_url", url);
        prefs.putString("api_key", key);

        new Thread(() -> {
            AiClient client = new AiClient(this);
            try {
                List<String> models = client.fetchModels(url, key);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    availableModels.clear();
                    availableModels.addAll(models);
                    modelAdapter.notifyDataSetChanged();

                    String savedModel = prefs.getString("model", "");
                    int index = models.indexOf(savedModel);
                    if (index >= 0) {
                        modelSpinner.setSelection(index);
                    } else if (!models.isEmpty()) {
                        modelSpinner.setSelection(0);
                        prefs.putString("model", models.get(0));
                    }

                    if (showToast) {
                        Toast.makeText(this, "Detected " + models.size() + " models", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                if (showToast) {
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(this, "Model detection failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDndStatus();
        updateDrivingStatus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (drivingDialog != null && drivingDialog.isShowing()) {
            drivingDialog.dismiss();
        }
    }

    private void updateDndStatus() {
        DndHelper helper = new DndHelper(this);
        boolean active = helper.isActive();
        boolean granted = helper.isNotificationPolicyAccessGranted();
        dndStatusTv.setText("System DND Status: " + (active ? "ACTIVE" : "INACTIVE")
                + (granted ? "" : " (Permission needed)"));
        grantDndBtn.setVisibility(granted ? View.GONE : View.VISIBLE);
    }

    private void updateDrivingStatus() {
        DrivingHelper helper = new DrivingHelper(this);
        boolean detected = helper.isDrivingDetected();
        String role = prefs.getString("driving_role", "unspecified");

        if (detected) {
            if ("driver".equals(role)) {
                drivingStatusTv.setText("Driving Status: ACTIVE (Driver)");
            } else if ("passenger".equals(role)) {
                drivingStatusTv.setText("Driving Status: INACTIVE (Passenger)");
            } else {
                drivingStatusTv.setText("Driving Status: Detected (Awaiting Role)");
                promptDriverOrPassengerDialog();
            }
        } else {
            drivingStatusTv.setText("Driving Status: INACTIVE (No vehicle detected)");
        }
    }

    private void promptDriverOrPassengerDialog() {
        if (isFinishing() || isDestroyed()) return;
        if (drivingDialog != null && drivingDialog.isShowing()) return;

        drivingDialog = new AlertDialog.Builder(this)
                .setTitle("Driving State Detected")
                .setMessage("Are you currently the driver or a passenger?")
                .setPositiveButton("Driver", (dialog, which) -> {
                    prefs.putString("driving_role", "driver");
                    DrivingNotificationHelper.cancelNotification(this);
                    updateDrivingStatus();
                })
                .setNegativeButton("Passenger", (dialog, which) -> {
                    prefs.putString("driving_role", "passenger");
                    DrivingNotificationHelper.cancelNotification(this);
                    updateDrivingStatus();
                })
                .setCancelable(true)
                .show();
    }
}
