package com.inari.sms.detection;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.google.android.gms.location.ActivityRecognitionResult;
import com.google.android.gms.location.DetectedActivity;

public class DrivingStateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();

        DrivingHelper helper = new DrivingHelper(ctx);

        if (ActivityRecognitionResult.hasResult(intent)) {
            ActivityRecognitionResult result = ActivityRecognitionResult.extractResult(intent);
            if (result != null) {
                DetectedActivity activity = result.getMostProbableActivity();
                if (activity != null) {
                    boolean inVehicle = (activity.getType() == DetectedActivity.IN_VEHICLE)
                            && (activity.getConfidence() >= 50);
                    helper.setDriving(inVehicle);
                }
            }
        } else if (Intent.ACTION_DOCK_EVENT.equals(action)) {
            int state = intent.getIntExtra(Intent.EXTRA_DOCK_STATE, Intent.EXTRA_DOCK_STATE_UNDOCKED);
            helper.setDriving(state == Intent.EXTRA_DOCK_STATE_CAR);
        } else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action) || BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action)) {
            helper.setDriving(helper.isBluetoothCarConnected());
        } else if (intent.hasExtra("state")) {
            boolean inCar = intent.getBooleanExtra("state", false) || intent.getIntExtra("state", 0) == 1;
            helper.setDriving(inCar);
        }
    }
}
