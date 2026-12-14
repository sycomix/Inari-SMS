package com.inari.sms.detection;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.util.crypto.EncryptedPrefs;
import java.util.Set;

public class DrivingHelper {
    private final Context ctx;
    private final EncryptedPrefs prefs;

    public DrivingHelper(Context ctx) {
        this.ctx = ctx;
        this.prefs = SmsAutoResponderApp.get().getPrefs();
    }

    /**
     * Determines whether driving mode auto-responder is active.
     * Returns true ONLY if vehicle state is detected AND user role is "driver".
     */
    public boolean isActive() {
        boolean autoDetect = prefs.getBoolean("driving_auto_detect", true);
        if (!autoDetect && !prefs.getBoolean("driving_mode", false)) {
            return false;
        }

        boolean drivingDetected = isDrivingDetected();
        if (!drivingDetected) {
            // Reset role when motion/dock/bluetooth stops
            prefs.putString("driving_role", "unspecified");
            return false;
        }

        String role = prefs.getString("driving_role", "unspecified");
        return "driver".equals(role);
    }

    public boolean isDrivingDetected() {
        if (prefs.getBoolean("is_in_vehicle", false)) {
            return true;
        }
        if (isCarDocked()) {
            return true;
        }
        if (isBluetoothCarConnected()) {
            return true;
        }
        return false;
    }

    public boolean isCarDocked() {
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_DOCK_EVENT);
            Intent dockIntent = ctx.registerReceiver(null, filter);
            if (dockIntent != null) {
                int state = dockIntent.getIntExtra(Intent.EXTRA_DOCK_STATE, Intent.EXTRA_DOCK_STATE_UNDOCKED);
                return state == Intent.EXTRA_DOCK_STATE_CAR;
            }
        } catch (Exception e) {
            // Ignore
        }
        return false;
    }

    @SuppressLint("MissingPermission")
    public boolean isBluetoothCarConnected() {
        try {
            BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
            if (btAdapter != null && btAdapter.isEnabled()) {
                Set<BluetoothDevice> pairedDevices = btAdapter.getBondedDevices();
                if (pairedDevices != null) {
                    for (BluetoothDevice device : pairedDevices) {
                        BluetoothClass btClass = device.getBluetoothClass();
                        if (btClass != null) {
                            int deviceClass = btClass.getDeviceClass();
                            int majorClass = btClass.getMajorDeviceClass();
                            if (deviceClass == BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO
                                    || deviceClass == BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE
                                    || majorClass == BluetoothClass.Device.Major.AUDIO_VIDEO) {
                                int state = btAdapter.getProfileConnectionState(BluetoothProfile.A2DP);
                                if (state == BluetoothProfile.STATE_CONNECTED) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return false;
    }

    public void setDriving(boolean inVehicle) {
        boolean wasVehicle = prefs.getBoolean("is_in_vehicle", false);
        prefs.putBoolean("is_in_vehicle", inVehicle);

        if (inVehicle && !wasVehicle) {
            // Prompt user when vehicle state is newly detected
            DrivingNotificationHelper.showDrivingPromptNotification(ctx);
        }
    }
}
