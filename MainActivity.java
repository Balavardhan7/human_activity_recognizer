package com.example.harapp;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private static final int WINDOW_SIZE = 125;
    private Button btnRecord;
    private Button btnStop;
    private SimpleClassifier classifier;
    private KalmanFilter1D kalmanX;
    private KalmanFilter1D kalmanY;
    private KalmanFilter1D kalmanZ;
    private Sensor linearAccelSensor;
    private SensorManager sensorManager;
    private Spinner spinnerActivity;
    private TextView tvActivity;
    private TextView tvFileStatus;
    private TextView tvStatus;
    private final String[] ACTIVITY_FILES = {"sitting_standing", "walking", "upstairs", "downstairs"};
    private final String[] ACTIVITY_LABELS = {"Sitting/Standing", "Walking", "Going Upstairs", "Going Downstairs"};
    private final String[] ACTIVITY_EMOJIS = {"🪑", "🚶", "⬆️", "⬇️"};
    private final List<float[]> sensorBuffer = new ArrayList();
    private boolean isRecording = false;
    private BufferedWriter fileWriter = null;
    private int selectedActivityIndex = 0;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        this.tvActivity = (TextView) findViewById(R.id.tvActivity);
        this.tvStatus = (TextView) findViewById(R.id.tvStatus);
        this.tvFileStatus = (TextView) findViewById(R.id.tvFileStatus);
        this.btnRecord = (Button) findViewById(R.id.btnRecord);
        this.btnStop = (Button) findViewById(R.id.btnStop);
        this.spinnerActivity = (Spinner) findViewById(R.id.spinnerActivity);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, this.ACTIVITY_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.spinnerActivity.setAdapter((SpinnerAdapter) adapter);
        this.spinnerActivity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.example.harapp.MainActivity.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                MainActivity.this.selectedActivityIndex = pos;
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> p) {
            }
        });
        this.kalmanX = new KalmanFilter1D(0.001d, 0.1d, 0.0d);
        this.kalmanY = new KalmanFilter1D(0.001d, 0.1d, 0.0d);
        this.kalmanZ = new KalmanFilter1D(0.001d, 0.1d, 0.0d);
        this.sensorManager = (SensorManager) getSystemService("sensor");
        this.linearAccelSensor = this.sensorManager.getDefaultSensor(10);
        this.classifier = new SimpleClassifier();
        this.btnRecord.setOnClickListener(new View.OnClickListener() { // from class: com.example.harapp.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m46lambda$onCreate$0$comexampleharappMainActivity(view);
            }
        });
        this.btnStop.setOnClickListener(new View.OnClickListener() { // from class: com.example.harapp.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m47lambda$onCreate$1$comexampleharappMainActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-example-harapp-MainActivity, reason: not valid java name */
    /* synthetic */ void m46lambda$onCreate$0$comexampleharappMainActivity(View v) {
        startRecording();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-example-harapp-MainActivity, reason: not valid java name */
    /* synthetic */ void m47lambda$onCreate$1$comexampleharappMainActivity(View v) {
        stopRecording();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this.sensorManager.registerListener(this, this.linearAccelSensor, 1);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        this.sensorManager.unregisterListener(this);
        if (this.isRecording) {
            stopRecording();
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != 10) {
            return;
        }
        float rawX = event.values[0];
        float rawY = event.values[1];
        float rawZ = event.values[2];
        float filtX = (float) this.kalmanX.filter(rawX);
        float filtY = (float) this.kalmanY.filter(rawY);
        float filtZ = (float) this.kalmanZ.filter(rawZ);
        if (this.isRecording && this.fileWriter != null) {
            try {
                this.fileWriter.write(filtX + "," + filtY + "," + filtZ + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.sensorBuffer.add(new float[]{filtX, filtY, filtZ});
        runOnUiThread(new Runnable() { // from class: com.example.harapp.MainActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m48lambda$onSensorChanged$2$comexampleharappMainActivity();
            }
        });
        if (this.sensorBuffer.size() >= WINDOW_SIZE) {
            List<float[]> windowCopy = new ArrayList<>(this.sensorBuffer);
            this.sensorBuffer.clear();
            classifyActivity(windowCopy);
        }
    }

    /* JADX INFO: renamed from: lambda$onSensorChanged$2$com-example-harapp-MainActivity, reason: not valid java name */
    /* synthetic */ void m48lambda$onSensorChanged$2$comexampleharappMainActivity() {
        this.tvStatus.setText("Samples: " + this.sensorBuffer.size() + " / " + WINDOW_SIZE);
    }

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private float[] extractFeatures(List<float[]> window) {
        int n = window.size();
        float sumX = 0.0f;
        float sumY = 0.0f;
        float sumZ = 0.0f;
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;
        float maxX = -3.4028235E38f;
        float maxY = -3.4028235E38f;
        float maxZ = -3.4028235E38f;
        for (float[] s : window) {
            sumX += s[0];
            sumY += s[1];
            sumZ += s[2];
            minX = Math.min(minX, s[0]);
            minY = Math.min(minY, s[1]);
            minZ = Math.min(minZ, s[2]);
            maxX = Math.max(maxX, s[0]);
            maxY = Math.max(maxY, s[1]);
            maxZ = Math.max(maxZ, s[2]);
        }
        float meanX = sumX / n;
        float meanY = sumY / n;
        float meanZ = sumZ / n;
        float varX = 0.0f;
        float varY = 0.0f;
        float varZ = 0.0f;
        for (float[] s2 : window) {
            varX += (s2[0] - meanX) * (s2[0] - meanX);
            varY += (s2[1] - meanY) * (s2[1] - meanY);
            varZ += (s2[2] - meanZ) * (s2[2] - meanZ);
        }
        float stdX = (float) Math.sqrt(varX / n);
        float stdY = (float) Math.sqrt(varY / n);
        float stdZ = (float) Math.sqrt(varZ / n);
        return new float[]{meanX, stdX, minX, maxX, meanY, stdY, minY, maxY, meanZ, stdZ, minZ, maxZ};
    }

    private void classifyActivity(List<float[]> window) {
        float[] features = extractFeatures(window);
        final int result = this.classifier.classify(features);
        runOnUiThread(new Runnable() { // from class: com.example.harapp.MainActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m45lambda$classifyActivity$3$comexampleharappMainActivity(result);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$classifyActivity$3$com-example-harapp-MainActivity, reason: not valid java name */
    /* synthetic */ void m45lambda$classifyActivity$3$comexampleharappMainActivity(int result) {
        this.tvActivity.setText(this.ACTIVITY_EMOJIS[result] + " " + this.ACTIVITY_LABELS[result]);
    }

    private void startRecording() {
        try {
            String name = this.ACTIVITY_FILES[this.selectedActivityIndex];
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = name + "_" + time + ".txt";
            File dir = getExternalFilesDir(null);
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(dir, fileName);
            this.fileWriter = new BufferedWriter(new FileWriter(file));
            this.isRecording = true;
            this.btnRecord.setEnabled(false);
            this.btnStop.setEnabled(true);
            this.tvFileStatus.setText("Recording → " + fileName);
        } catch (IOException e) {
            Toast.makeText(this, "Error: " + e.getMessage(), 1).show();
        }
    }

    private void stopRecording() {
        this.isRecording = false;
        try {
            if (this.fileWriter != null) {
                this.fileWriter.flush();
                this.fileWriter.close();
                this.fileWriter = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.btnRecord.setEnabled(true);
        this.btnStop.setEnabled(false);
        this.tvFileStatus.setText("Saved! ✅");
    }
}
