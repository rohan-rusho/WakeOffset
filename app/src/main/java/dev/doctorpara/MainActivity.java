package dev.doctorpara;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAlarmTime, editTextWakeTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWakeOffsetResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAlarmTime = findViewById(R.id.editTextAlarmTime);
        editTextWakeTime = findViewById(R.id.editTextWakeTime);
        btnCalculate = findViewById(R.id.btnCalculateWakeOffset);
        btnCopy = findViewById(R.id.btnCopyWakeOffset);
        btnShare = findViewById(R.id.btnShareWakeOffset);
        btnReset = findViewById(R.id.btnResetWakeOffset);
        resultCard = findViewById(R.id.resultCardWakeOffset);
        textWakeOffsetResult = findViewById(R.id.textWakeOffsetResult);

        resultCard.setVisibility(View.VISIBLE);
        textWakeOffsetResult.setText("Wake offset minutes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWakeOffset());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWakeOffset() {
        String alarmStr = editTextAlarmTime.getText().toString().trim();
        String wakeStr = editTextWakeTime.getText().toString().trim();

        if (alarmStr.isEmpty() || wakeStr.isEmpty()) {
            Toast.makeText(this, "Enter both alarm and wake times.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String[] alarmParts = alarmStr.split(":");
            String[] wakeParts = wakeStr.split(":");
            if (alarmParts.length != 2 || wakeParts.length != 2)
                throw new Exception();

            int alarmHour = Integer.parseInt(alarmParts[0]);
            int alarmMin = Integer.parseInt(alarmParts[1]);
            int wakeHour = Integer.parseInt(wakeParts[0]);
            int wakeMin = Integer.parseInt(wakeParts[1]);

            if (alarmHour < 0 || alarmHour > 23 || alarmMin < 0 || alarmMin > 59 ||
                    wakeHour < 0 || wakeHour > 23 || wakeMin < 0 || wakeMin > 59) {
                resultText = "Use HH:mm 24h format.";
            } else {
                int alarmTotal = alarmHour * 60 + alarmMin;
                int wakeTotal = wakeHour * 60 + wakeMin;
                int offset = wakeTotal - alarmTotal;
                // If negative, handle wrap-around (woke after midnight)
                if (offset < 0) offset += 1440;
                resultText = "Wake Offset: " + offset + " min";
            }

            textWakeOffsetResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Wake Offset:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Wake Offset:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Enter times as HH:mm (e.g. 06:25)";
            textWakeOffsetResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Wake Offset:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WakeOffset Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Wake Offset:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAlarmTime.setText("");
        editTextWakeTime.setText("");
        resultText = "";
        textWakeOffsetResult.setText("Wake offset minutes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}