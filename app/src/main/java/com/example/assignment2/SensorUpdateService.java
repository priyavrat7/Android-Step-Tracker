package com.example.assignment2;


import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SensorUpdateService extends Service implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor lin_accelerometer;
    private String reading;
    private CSVWriter csvWriter;
    private boolean writeToCsv = false;
    private static final String TAG = "SensorUpdateService";
    private boolean isRecording = false;
    private boolean accCheckLinAcc = false; // Check if magnetometer's accuracy is high = true, otherwise = false
    private String[] rowData = new String[3]; // Initialize as an empty array of size 4
    private double prevAcc, currentAcc, prevAccDiff, currentAccDiff, totalAccDiffPos, totalAccDiffNeg;
    private int countSteps;
    private static final double accSignificantThres = 0.1;
    private static final double accStepThres = 1.5;
    private boolean peakCheck = false;
    private int stepGoal;

    private boolean notifyCalled;
    private boolean notifyWarningStepsCalled;

    private int warningSteps;

    private NotificationCompat.Builder notifBuilder;

    private NotificationCompat.Builder warningBuilder;
    private final static String notificationID = "notificationID";

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Acceleration and Step variables
        prevAcc = 0;
        prevAccDiff = 1;
        countSteps = 0;
        totalAccDiffPos = 0;
        totalAccDiffNeg = 0;
        peakCheck = false;

        // Get goal from MainActivity
        if (intent != null && intent.hasExtra("GOAL")) {
            stepGoal = intent.getIntExtra("GOAL", 0);
            warningSteps = stepGoal*5;
            // Use the stepGoal in your service
        }

        // Notification
        notifyCalled = false;
        notifyWarningStepsCalled = false;

        // Notification Channel
        NotificationChannel channel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = new NotificationChannel(
                    notificationID,
                    "notification_channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(channel);
        }


        // Notification Build
        notifBuilder = new NotificationCompat.Builder(this, notificationID);
        notifBuilder.setSmallIcon(R.drawable.notification_icon);
        notifBuilder.setContentTitle("Great Job !!");
        notifBuilder.setContentText("You have reached your Step Goal: " + stepGoal +"!");

        // Notification Warning Build
        String message = "Have walked " + warningSteps +" steps, increase step goal!";
        warningBuilder = new NotificationCompat.Builder(this, notificationID);

        warningBuilder.setSmallIcon(R.drawable.notification_icon);
        warningBuilder.setContentTitle("Warning:");
        warningBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
        warningBuilder.setContentText(message).build();

        Intent notificationIntent = new Intent(this, MainActivity.class);
        Log.d(TAG, "Create contentIntent");
        PendingIntent contentIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        notifBuilder.setContentIntent(contentIntent);

        // Initialize NULL csvWriter
        csvWriter = null;

        Log.d(TAG, "onCreate: Initializing Sensor Services");
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Set up lin_accelerometer (measures the acceleration applied to the device, excluding the force of gravity)
        lin_accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
        if(lin_accelerometer != null){
            sensorManager.registerListener(this, lin_accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
            Log.d(TAG, "onCreate: Registered linear accelerometer listener");
        } else {
            Log.d(TAG, "Linear Accelerometer NOT Supported");
        }

        if (writeToCsv) {
            // Start recording to a new CSV file
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String csvFileName = "data_" + timeStamp + ".csv";
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), csvFileName);

            try {
                FileWriter fileWriter = new FileWriter(file);
                csvWriter = new CSVWriter(fileWriter);

                // Write header to CSV file
                String[] rowHeader = {"xLinAcc", "yLinAcc", "zLinAcc"};
                csvWriter.writeNext(rowHeader);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        sensorManager.unregisterListener(this);

        // Stop recording
        if (writeToCsv) {
            try {
                csvWriter.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);

        // This method is called when the app is removed from recent apps
        // Close the CSV file here
        if (writeToCsv) {
            try {
                if (csvWriter != null) {
                    csvWriter.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Stop the service
        stopSelf();
    }


    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if(sensor == lin_accelerometer){
            AccuracyData accuracyData = new AccuracyData(accuracy);

            Intent intent = new Intent("accuracy_data");
            intent.putExtra("accuracy_event", accuracyData);

            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);

            if (accuracy == 3) {
                accCheckLinAcc = true;
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        Sensor sensor = sensorEvent.sensor;

        if ((sensor == lin_accelerometer) && (accCheckLinAcc)){
            Log.d(TAG, "onSensorChanged: Linear Accelerometer: X " + sensorEvent.values[0] + ", Y: " + sensorEvent.values[1] + ", Z: " + sensorEvent.values[2]);

            rowData[0] = String.valueOf(sensorEvent.values[0]); // xLinAccValue
            rowData[1] = String.valueOf(sensorEvent.values[1]); // yLinAccValue
            rowData[2] = String.valueOf(sensorEvent.values[2]); // zLinAccValue

            if (writeToCsv) {
                csvWriter.writeNext(rowData);
            }

            float[] sensorValues = sensorEvent.values;
            SensorData sensorData = new SensorData(sensorValues);



            // Find magnitude of acceleration
            currentAcc = Math.sqrt(Math.pow(sensorEvent.values[0], 2) + Math.pow(sensorEvent.values[1], 2) + Math.pow(sensorEvent.values[2], 2));
            currentAccDiff = currentAcc - prevAcc;


            if((currentAccDiff * prevAccDiff < 0) && (currentAccDiff < -accSignificantThres)){ // At peak of acceleration, check if the drop is significant
                if(totalAccDiffPos > accStepThres){ // Check if the acceleration difference from baseline is larger than threshold
                    peakCheck = true;
                    totalAccDiffNeg = 0;
                }
                totalAccDiffPos = 0;
            }

            if(currentAccDiff > 0){
                totalAccDiffPos += currentAccDiff;
            } else if (currentAccDiff < 0){
                totalAccDiffNeg += currentAccDiff;
            }

            if(peakCheck && (totalAccDiffNeg < -accStepThres)){
                countSteps++;
                totalAccDiffPos = 0;
                totalAccDiffNeg = 0;
                peakCheck = false;
            }

            prevAcc = currentAcc;
            prevAccDiff = currentAccDiff;

            // Send data to MainActivity
            Intent intent = new Intent("sensor_data");
            intent.putExtra("sensor_event", sensorData);
            intent.putExtra("countSteps", countSteps);

            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);

            // Notify if reach stepGoal
            if(countSteps >= stepGoal){
                Log.d(TAG, "StepGoal "+ stepGoal + " is reached");
                //Toast.makeText(SensorUpdateService.this, "The Goal is reached, still you can continue", Toast.LENGTH_SHORT).show();

                // Check if notification has already been called
                if (!notifyCalled) {
                    // Build the notification
                    NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    notificationManager.notify(0, notifBuilder.build());

                    // Set notifyCalled to true to prevent repeated notifications
                    notifyCalled = true;
                }
            }

            // Notify user to change goal when they have walked too much
            if(countSteps >= warningSteps){
                Log.d(TAG, "WarningStep " + warningSteps + " is reached");

                // Check if notification has already been called
                if (!notifyWarningStepsCalled) {
                    // Build the notification
                    NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    notificationManager.notify(0, warningBuilder.build());

                    // Set notifyCalled to true to prevent repeated notifications
                    notifyWarningStepsCalled = true;
                }

            }
        }
    }

}

