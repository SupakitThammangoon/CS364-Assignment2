package com.example.assignment2;

import android.content.DialogInterface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final int POLL_INTERVAL_MS = 500; // เช็คทุก 0.5 วิ
    private static final int SHAKE_THRESHOLD = 15; // ค่าความเเรงในการเขย่า

    private SensorManager sensorManager;

    // เก็บค่าเซ็นเซอร์
    static class SensorInfo {
        float accX, accY, accZ;
        float laccX, laccY, laccZ;
    }
    private final SensorInfo sensorInfo = new SensorInfo();

    private final Handler handler = new Handler();
    private boolean shownDialog = false;
    private final Random rng = new Random();

    // list รายการคำทำนาย
    private final String[] fortunes = new String[]{
            "สิ่งที่คุณรอคอย จะมาช้ากว่าที่คิด แต่จะมาถูกเวลาที่สุดในชีวิต",
            "การอยู่กับความจริงที่ไม่ใช่ความฝันจะนำมาซึ่งความสุข",
            "ต่อให้ทำเเล้วผลไม่ออกมาอย่างที่คาดหวัง ก็ยังดีกว่าต้องมาเสียใจทีหลังเป็นร้อยเท่า",
            "บางครั้งทางที่เงียบที่สุด คือทางที่พาคุณถึงเป้าหมายได้เร็วที่สุด",
            "คนที่คิดได้เเต่คิดผิด ยังดีกว่าคนที่ไม่รู้อะไรเลยเเต่คิดว่าตัวเองถูก",
            "หยุดพยายามทำให้ทุกคนชอบคุณได้เเล้ว คุณเองก็ไม่ได้ชอบทุกคนสักหน่อย",
            "คนที่ย้ายภูเขาได้ เริ่มต้นจากการขนก้อนหินเล็กๆออกไปก่อน",
            "ทางเดียวที่จะทำสิ่งที่ยิ่งใหญ่ได้ คือรักในสิ่งที่ทำ",
            "คุณไม่สามารถย้อนกลับไปเปลี่ยนจุดเริ่มต้นได้ เเต่คุณสามารถเริ่มใหม่ตอนนี้เเละเปลี่ยนตอนจบได้",
            "สิ่งที่หายไปจะได้คืนแต่ไม่เหมือนเดิม มันจะกลับมาดีกว่าเดิม"
    };

    // ตรวจหา threshold
    private final Runnable pollTask = new Runnable() {
        @Override public void run() {
            checkShakeAndMaybeShowDialog(); // ฟังก์ชันตรวจจับการเขย่า
            handler.postDelayed(this, POLL_INTERVAL_MS); // รอทุก 0.5 วิเเล้วเรียกใช้ทำงานอีก
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
    }

    // ห้ามเเก้ไขค่าในส่วนนี้
    @Override
    public void onSensorChanged(SensorEvent event) {
        int type = event.sensor.getType();

        if (type == Sensor.TYPE_ACCELEROMETER) {
            sensorInfo.accX = event.values[0];
            sensorInfo.accY = event.values[1];
            sensorInfo.accZ = event.values[2];
        }

        if (type == Sensor.TYPE_LINEAR_ACCELERATION) {
            sensorInfo.laccX = event.values[0];
            sensorInfo.laccY = event.values[1];
            sensorInfo.laccZ = event.values[2];
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // method นี้ไม่ได้ใช้ก็ต้องใส่ไว้
    }

    // เช็คแรงสั่น + สุ่ม + แสดง Dialog
    private void checkShakeAndMaybeShowDialog() {
        // ใช้ Linear Acceleration (ไม่นับแรงโน้มถ่วง)
        double magLAcc = Math.sqrt(
                sensorInfo.laccX * sensorInfo.laccX +
                        sensorInfo.laccY * sensorInfo.laccY +
                        sensorInfo.laccZ * sensorInfo.laccZ
        );

        // fallback: ใช้ Accelerometer (รวมแรง g) แล้วคำนวณเบื้องต้นแบบรวมๆ
        double magAcc = Math.sqrt(
                sensorInfo.accX * sensorInfo.accX +
                        sensorInfo.accY * sensorInfo.accY +
                        sensorInfo.accZ * sensorInfo.accZ
        );

        double magnitude = (magLAcc > 0.1) ? magLAcc : Math.abs(magAcc - SensorManager.GRAVITY_EARTH);

        if (magnitude > SHAKE_THRESHOLD && !shownDialog) {
            shownDialog = true;
            // สุ่มเบอร์
            int number = rng.nextInt(fortunes.length) + 1;
            String text = fortunes[number - 1];
            // เเสดง Dialog
            AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                    .setIcon(R.drawable.orb)
                    .setTitle("\n\nผลคำทำนาย")
                    .setMessage("เซียมซีใบที่ " + number + "\n\n" + text)
                    .setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int which) {
                            d.dismiss();
                            shownDialog = false;
                        }
                    })
                    .setOnDismissListener(d -> shownDialog = false);

            dialog.show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null) {
            Sensor acc = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            Sensor lacc = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
            if (acc != null)  sensorManager.registerListener(this, acc,  SensorManager.SENSOR_DELAY_UI);
            if (lacc != null) sensorManager.registerListener(this, lacc, SensorManager.SENSOR_DELAY_UI);
        }
        handler.postDelayed(pollTask, POLL_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) sensorManager.unregisterListener(this);
        handler.removeCallbacks(pollTask);
    }
}
