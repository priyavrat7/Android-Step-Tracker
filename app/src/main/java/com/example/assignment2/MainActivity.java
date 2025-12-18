package com.example.assignment2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity{
    private static final String TAG = "MainActivity";
    private TextView xLinAccValue, yLinAccValue, zLinAccValue, accLinAcc, countStepsText, xAxis;
    private boolean accuracyReceived = false;
    private List<String[]> sensorData;
    private Button buttonResetGoal;
    private boolean buttonStepClicked = false;
    private Button buttonRecord;
    private boolean isRecording = false;
    private int color_green, color_red;
    private int prevCountSteps, countSteps;
    private ArrayList barArrList;
    private double startTime, currentTime, elapsedTime;
    private int barXval, flooredElapsedTime;
    private int numStepsPerMin;
    private static final int num_ms_per_min = 60000;
    private BarData barData;
    private BarDataSet barDataSet;
    private BarChart barChart;
    private int maxSteps;
    private int stepGoal;

    // Add a constant for saving instance state
    private static final String COUNT_STEPS_KEY = "countSteps";
    private static final String IS_RECORDING_KEY = "isRecording";
    private boolean startTimeSet = false;

    private ProgressBar progressBar;
    private int CurrTotalSteps = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        barXval = 0;
        numStepsPerMin = 0;

        // Check if there's a saved instance state
        if (savedInstanceState != null) {
            // Restore countSteps and isRecording from saved state
            countSteps = savedInstanceState.getInt(COUNT_STEPS_KEY);
            isRecording = savedInstanceState.getBoolean(IS_RECORDING_KEY);
            barArrList = (ArrayList) savedInstanceState.getSerializable("barEntriesList");
            startTime = savedInstanceState.getDouble("startTime");
            prevCountSteps = savedInstanceState.getInt("prevCountSteps");
            maxSteps = savedInstanceState.getInt("maxSteps");
            numStepsPerMin = savedInstanceState.getInt("numStepsPerMin");
            barXval = savedInstanceState.getInt("barXval");
        } else {
            barArrList = new ArrayList();
            barArrList.add(new BarEntry(barXval, numStepsPerMin));
            prevCountSteps = 0;
            maxSteps = 0;
            numStepsPerMin = 0;
        }


        // Get goal from GoalActivity
        Intent intent = getIntent();
        if (intent.hasExtra("GOAL")) {
            stepGoal = intent.getIntExtra("GOAL", 0);
        }

        // Initialize bar chart to store step data over time
        barChart = (BarChart) findViewById(R.id.barChart);
        barDataSet = new BarDataSet(barArrList, "Step Count");
        barData = new BarData(barDataSet);
        barChart.setData(barData);
        barDataSet.setValueTextColor(Color.BLACK);
        barDataSet.setValueTextSize(16f);
        barDataSet.setBarBorderWidth(1f);

        // Disable description label
        barChart.getDescription().setEnabled(false);

        xAxis = (TextView) findViewById(R.id.xAxis);
        xAxis.setText("Time [min]");

        YAxis leftYAxis = barChart.getAxisLeft();
        YAxis rightYAxis = barChart.getAxisRight();
        leftYAxis.setAxisMinimum(0);
        rightYAxis.setAxisMinimum(0);



        // Initialize color for buttons
        color_green = Color.parseColor("#8DC63F");;
        color_red = Color.parseColor("#E11C24");

        // Initialize buttons
        buttonResetGoal = findViewById(R.id.buttonResetGoal);
        buttonRecord = findViewById(R.id.buttonRecord);

        // Initialize TextViews to store data
        xLinAccValue = (TextView) findViewById(R.id.xLinAccValue);
        yLinAccValue = (TextView) findViewById(R.id.yLinAccValue);
        zLinAccValue = (TextView) findViewById(R.id.zLinAccValue);
        countStepsText = (TextView) findViewById(R.id.countSteps);

        countStepsText.setText("Number of Steps: " + countSteps + "/"+stepGoal);

        progressBar = (ProgressBar) findViewById(R.id.progressBar);
        progressBar.setMax(stepGoal);
        progressBar.setProgress(countSteps);

        // Update UI elements based on isRecording
        if (isRecording) {
            // Update UI for recording mode
            buttonRecord.setBackgroundColor(color_red);
            buttonRecord.setText("Stop Recording");
        } else {
            // Update UI for non-recording mode
            buttonRecord.setBackgroundColor(color_green);
            buttonRecord.setText("Start Recording");
        }
    }


    // Method called when the button is clicked
    public void onUpdateButtonResetGoalClick(View view) {
        if (isRecording) {
            isRecording = false;

            // Stop SensorUpdateService
            stopService(new Intent( this, SensorUpdateService.class ) );

            // Change button color and text to "Start Recording"
            buttonRecord.setBackgroundColor(color_green);
            buttonRecord.setText("Start Recording");

        }

        Intent intent = new Intent(this, GoalActivity.class);
        startActivity(intent);
    }

    public void onUpdateButtonRecordClick(View view){
        if (isRecording) {
            isRecording = false;

            // Stop SensorUpdateService
            stopService(new Intent( this, SensorUpdateService.class ) );

            // Change button color and text to "Start Recording"
            buttonRecord.setBackgroundColor(color_green);
            buttonRecord.setText("Start Recording");

        } else {
            Intent serviceIntent = new Intent(this, SensorUpdateService.class);
            serviceIntent.putExtra("GOAL", stepGoal);
            startService(serviceIntent);


            // Change button color and text to "Stop Recording"
            buttonRecord.setBackgroundColor(color_red);
            buttonRecord.setText("Stop Recording");

            // Reset bar chart
            resetBarChart();
            maxSteps = 0;
            prevCountSteps = 0;
            barXval = 0;
            isRecording = true;
        }
    }

    private void resetBarChart() {
        // Start SensorUpdateService
        startTime =  SystemClock.elapsedRealtime();

        // Clear existing data
        barArrList.clear();
        barArrList.add(new BarEntry(0, 0));

        YAxis leftYAxis = barChart.getAxisLeft();
        YAxis rightYAxis = barChart.getAxisRight();
        leftYAxis.setAxisMinimum(0);
        rightYAxis.setAxisMinimum(0);
        leftYAxis.setAxisMaximum(maxSteps + 1);
        rightYAxis.setAxisMaximum(maxSteps + 1);

        // Update the chart
//        barDataSet.notifyDataSetChanged();
        barData.notifyDataChanged();
        barChart.notifyDataSetChanged();
        barChart.invalidate(); // redraw bar chart
    }


    private BroadcastReceiver sensorReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("accuracy_data")) {
                AccuracyData accuracyData = intent.getParcelableExtra("accuracy_event");
                int accuracy = accuracyData.getAccuracy();

//                if (accuracy == 0) {
//                    accLinAcc.setText("LinAcc Accuracy: Unreliable");
//                } else if (accuracy == 1) {
//                    accLinAcc.setText("LinAcc Accuracy: Low Accuracy");
//                } else if (accuracy == 2) {
//                    accLinAcc.setText("LinAcc Accuracy: Medium Accuracy");
//                } else if (accuracy == 3) {
//                    accLinAcc.setText("LinAcc Accuracy: High Accuracy");
//                }
            } else if (intent.getAction().equals("sensor_data")) {
                SensorData sensorData = intent.getParcelableExtra("sensor_event");
                float[] values = sensorData.getValues();

                xLinAccValue.setText("xLinAcc: " + values[0]);
                yLinAccValue.setText("yLinAcc: " + values[1]);
                zLinAccValue.setText("zLinAcc: " + values[2]);

                // Get number of steps
                countSteps = intent.getIntExtra("countSteps", 0);
                countStepsText.setText("Number of Steps: " + countSteps + "/"+stepGoal);

                progressBar.setMax(stepGoal);
                progressBar.setProgress(countSteps);

                currentTime = SystemClock.elapsedRealtime();
                elapsedTime = (currentTime - startTime)/num_ms_per_min; // Convert to minutes
                flooredElapsedTime = (int) Math.floor(elapsedTime);
                if(flooredElapsedTime > barXval){
//                    Log.d(TAG, "flooredElapsedTime: "+ flooredElapsedTime + ", numSteps: " + numStepsPerMin);

                    barArrList.add(new BarEntry(barXval, numStepsPerMin));
                    Log.d(TAG, "Update bar chart: ("+barXval +", "+numStepsPerMin+"), flooredElapsedTime: " +flooredElapsedTime+
                            ", countSteps: "+countSteps+", prevCountSteps: "+prevCountSteps);

                    // Update the maximum value of the x-axis
                    XAxis xAxis = barChart.getXAxis();
                    xAxis.setAxisMaximum(barArrList.size() - 1);

                    // Update the maximum value of the y-axis
                    if(numStepsPerMin > maxSteps){
                        maxSteps = numStepsPerMin;
                    }

                    YAxis leftYAxis = barChart.getAxisLeft();
                    YAxis rightYAxis = barChart.getAxisRight();
                    leftYAxis.setAxisMinimum(0);
                    rightYAxis.setAxisMinimum(0);
                    leftYAxis.setAxisMaximum(maxSteps + 1);
                    rightYAxis.setAxisMaximum(maxSteps + 1);

                    barData.notifyDataChanged();
                    barChart.notifyDataSetChanged();
                    barChart.invalidate(); // redraw bar chart

                    barXval = flooredElapsedTime;
                    numStepsPerMin = countSteps - prevCountSteps;
                } else {
//                    Log.d(TAG, "elapsedTime: "+ elapsedTime);
                    numStepsPerMin += countSteps - prevCountSteps;
                }

                prevCountSteps = countSteps;
            }
        }
    };


    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter();
        filter.addAction("accuracy_data");
        filter.addAction("sensor_data");
        LocalBroadcastManager.getInstance(this).registerReceiver(sensorReceiver, filter);

    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(sensorReceiver);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        // Save countSteps and isRecording to the instance state
        outState.putInt(COUNT_STEPS_KEY, countSteps);
        outState.putBoolean(IS_RECORDING_KEY, isRecording);

        // Save the bar entries list
        outState.putSerializable("barEntriesList", barArrList);

        // Save startTime
        outState.putDouble("startTime", startTime);
        outState.putInt("prevCountSteps", prevCountSteps);
        outState.putInt("maxSteps", maxSteps);
        outState.putInt("numStepsPerMin", numStepsPerMin);
        outState.putInt("barXval", barXval);
    }
}