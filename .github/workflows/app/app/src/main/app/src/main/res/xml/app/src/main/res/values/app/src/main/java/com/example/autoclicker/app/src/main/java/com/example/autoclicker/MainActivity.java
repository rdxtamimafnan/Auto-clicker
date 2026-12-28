package com.example.autoclicker;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    EditText box;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        Button access = new Button(this);
        access.setText("1. Turn on accessibility");
        access.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        box = new EditText(this);
        box.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        box.setGravity(Gravity.TOP);
        box.setHint("One click per line: x,y,delayMs\nExample: 500,1200,1000");
        box.setMinLines(8);

        Button start = new Button(this);
        start.setText("2. Start");
        start.setOnClickListener(v -> {
            if (ClickService.instance == null) {
                Toast.makeText(this, "Turn on accessibility first", Toast.LENGTH_LONG).show();
                return;
            }
            List<int[]> list = new ArrayList<>();
            for (String line : box.getText().toString().split("\n")) {
                String[] p = line.trim().split(",");
                if (p.length == 3) {
                    try {
                        list.add(new int[]{
                            Integer.parseInt(p[0].trim()),
                            Integer.parseInt(p[1].trim()),
                            Math.max(100, Integer.parseInt(p[2].trim()))});
                    } catch (Exception e) {}
                }
            }
            if (list.isEmpty()) {
                Toast.makeText(this, "No valid lines", Toast.LENGTH_LONG).show();
                return;
            }
            ClickService.instance.start(list);
            Toast.makeText(this, "Started. Open the other app now.", Toast.LENGTH_LONG).show();
        });

        Button stop = new Button(this);
        stop.setText("Stop");
        stop.setOnClickListener(v -> {
            if (ClickService.instance != null) ClickService.instance.stop();
        });

        root.addView(access);
        root.addView(box);
        root.addView(start);
        root.addView(stop);
        setContentView(root);
    }
}
