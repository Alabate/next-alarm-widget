package com.nextalarmwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.widget.Button;

/** Minimal screen: explains how to add the widget and offers to pin it. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppWidgetManager manager = getSystemService(AppWidgetManager.class);
        Button pin = findViewById(R.id.pin_widget);
        if (manager != null && manager.isRequestPinAppWidgetSupported()) {
            pin.setOnClickListener(v -> manager.requestPinAppWidget(
                    new ComponentName(this, NextAlarmWidget.class), null, null));
        } else {
            pin.setEnabled(false);
        }

        NextAlarmWidget.refreshAll(this);
    }
}
