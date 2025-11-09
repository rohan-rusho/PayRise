package com.example.payrise;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText inputCurrentSalary, inputRaisePercent, inputYears;
    private CardView resultCardPayRise;
    private TextView textResultSummaryPayRise, textResultDetailsPayRise;
    private AppCompatButton btnCalculatePayRise, btnResetPayRise, btnCopyPayRise, btnSharePayRise;
    private LinearLayout bottomBarPayRise;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputCurrentSalary = findViewById(R.id.inputCurrentSalary);
        inputRaisePercent = findViewById(R.id.inputRaisePercent);
        inputYears = findViewById(R.id.inputYears);

        resultCardPayRise = findViewById(R.id.resultCardPayRise);
        textResultSummaryPayRise = findViewById(R.id.textResultSummaryPayRise);
        textResultDetailsPayRise = findViewById(R.id.textResultDetailsPayRise);

        btnCalculatePayRise = findViewById(R.id.btnCalculatePayRise);
        btnResetPayRise = findViewById(R.id.btnResetPayRise);
        btnCopyPayRise = findViewById(R.id.btnCopyPayRise);
        btnSharePayRise = findViewById(R.id.btnSharePayRise);
        bottomBarPayRise = findViewById(R.id.bottomBarPayRise);

        setupInitialBar();

        btnCalculatePayRise.setOnClickListener(v -> {
            calculate();
            showBottomBarButtons();
        });

        btnResetPayRise.setOnClickListener(v -> {
            resetAll();
            setupInitialBar();
        });

        btnCopyPayRise.setOnClickListener(v -> {
            copyResultToClipboard();
        });

        btnSharePayRise.setOnClickListener(v -> {
            shareResult();
        });
    }

    private void setupInitialBar() {
        btnCopyPayRise.setVisibility(View.GONE);
        btnSharePayRise.setVisibility(View.GONE);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) btnResetPayRise.getLayoutParams();
        params.weight = 3;
        btnResetPayRise.setLayoutParams(params);
    }

    private void showBottomBarButtons() {
        btnCopyPayRise.setVisibility(View.VISIBLE);
        btnSharePayRise.setVisibility(View.VISIBLE);

        LinearLayout.LayoutParams copyParams = (LinearLayout.LayoutParams) btnCopyPayRise.getLayoutParams();
        copyParams.weight = 1;
        btnCopyPayRise.setLayoutParams(copyParams);

        LinearLayout.LayoutParams shareParams = (LinearLayout.LayoutParams) btnSharePayRise.getLayoutParams();
        shareParams.weight = 1;
        btnSharePayRise.setLayoutParams(shareParams);

        LinearLayout.LayoutParams resetParams = (LinearLayout.LayoutParams) btnResetPayRise.getLayoutParams();
        resetParams.weight = 1;
        btnResetPayRise.setLayoutParams(resetParams);
    }

    private void calculate() {
        String salaryStr = inputCurrentSalary.getText().toString().trim();
        String raiseStr = inputRaisePercent.getText().toString().trim();
        String yearsStr = inputYears.getText().toString().trim();

        if (!salaryStr.isEmpty() && !raiseStr.isEmpty() && !yearsStr.isEmpty()) {
            try {
                double salary = Double.parseDouble(salaryStr);
                double raisePercent = Double.parseDouble(raiseStr);
                int years = Integer.parseInt(yearsStr);

                StringBuilder chart = new StringBuilder();
                double currentSalary = salary;
                chart.append("Year 0: ").append(String.format("%.2f", currentSalary)).append(" (Starting)\n");

                for (int i = 1; i <= years; i++) {
                    currentSalary *= (1.0 + raisePercent / 100.0);
                    chart.append("Year ").append(i).append(": ")
                            .append(String.format("%.2f", currentSalary)).append("\n");
                }

                resultCardPayRise.setVisibility(View.VISIBLE);
                textResultSummaryPayRise.setText("Salary Growth Projection");

                String details = "Current salary: " + salaryStr
                        + "\nYearly raise: " + raiseStr + "%\nYears: " + yearsStr + "\n\n"
                        + chart.toString();
                textResultDetailsPayRise.setText(details);

            } catch (Exception e) {
                resultCardPayRise.setVisibility(View.VISIBLE);
                textResultSummaryPayRise.setText("Error: Invalid input");
                textResultDetailsPayRise.setText("Please enter valid salary, raise percent, and year values.");
            }
        }
    }

    private void resetAll() {
        inputCurrentSalary.setText("");
        inputRaisePercent.setText("");
        inputYears.setText("");
        resultCardPayRise.setVisibility(View.GONE);

        textResultSummaryPayRise.setText("Result will appear here");
        textResultDetailsPayRise.setText("Details...");
    }

    private void copyResultToClipboard() {
        String result = textResultSummaryPayRise.getText().toString() + "\n" +
                textResultDetailsPayRise.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PayRise Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textResultSummaryPayRise.getText().toString() + "\n" +
                textResultDetailsPayRise.getText().toString();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, result);
        startActivity(Intent.createChooser(shareIntent, "Share result via"));
        Toast.makeText(this, "Share result", Toast.LENGTH_SHORT).show();
    }
}