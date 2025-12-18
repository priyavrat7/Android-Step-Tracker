package com.example.assignment2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class GoalActivity extends AppCompatActivity {
    private EditText goalInput;
    private Button setGoalButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);

        goalInput = findViewById(R.id.goalInput);
        setGoalButton = findViewById(R.id.setGoalButton);

        setGoalButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String goalText = goalInput.getText().toString();
                int goal = Integer.parseInt(goalText);

                Intent intent = new Intent(GoalActivity.this, MainActivity.class);
                intent.putExtra("GOAL", goal);
                startActivity(intent);
            }
        });

    }
}
