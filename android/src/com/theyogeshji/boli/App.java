package com.theyogeshji.boli;

import android.app.Application;

public class App extends Application {
    @Override public void onCreate() {
        super.onCreate();
        final Thread.UncaughtExceptionHandler next = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                Stats.crash(App.this, e);
                if (next != null) next.uncaughtException(t, e);
            }
        });
    }
}
