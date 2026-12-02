package com.termux.x11;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import android.view.Surface;

/**
 * JNI compatibility entry point for the upstream Termux:X11 libXlorie.
 *
 * Keep native method names, static/instance modifiers and descriptors in sync with
 * termux/termux-x11. The native server resolves these methods by JNI at runtime.
 */
public final class CmdEntryPoint {
    private static final String TAG = "CmdEntryPoint";
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static volatile Context context;

    public CmdEntryPoint() {}

    public static void initialize(Context appContext) {
        context = appContext.getApplicationContext();
    }

    /** Native server entry point. This is an INSTANCE native method upstream. */
    public native boolean start(String[] args);

    public native void windowChanged(Surface surface);
    public native void cursorWindowChanged(Surface surface);
    public native ParcelFileDescriptor getXConnection();
    public native ParcelFileDescriptor getLogcatOutput();
    public native void reportFatalError(String message);

    @SuppressWarnings("unused")
    private static native boolean connected();

    /**
     * Required JNI callback: libXlorie calls this when an X11 client connects.
     * The DroidDesk UI receives its socket through IX11Service Binder instead
     * of the original Termux broadcast protocol, so this callback only wakes
     * the service-side event loop and must always exist to avoid JNI aborts.
     */
    @SuppressWarnings("unused")
    private void sendBroadcast() {
        handler.post(() -> {
            Context app = context;
            if (app == null) Log.w(TAG, "X11 client connected before service context initialization");
        });
    }

    static {
        System.loadLibrary("Xlorie");
        Log.i(TAG, "Loaded upstream Termux:X11 libXlorie JNI bridge");
    }
}
