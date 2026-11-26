package com.vf5regenlauncher.canbus;

import android.content.Intent;
import android.os.RemoteException;
import com.syu.canbus.TheApp;
import com.syu.ipc.IModuleCallback;
import com.syu.ui.air.AirHelper;
import com.syu.ui.door.DoorHelper;

/* JADX INFO: loaded from: classes.dex */
public class ModuleCallbackCanbusProxy extends IModuleCallback.Stub {
    private static final ModuleCallbackCanbusProxy INSTANCE = null;
    private CallbackCanbusBase mCallback;

    static {
        INSTANCE = new ModuleCallbackCanbusProxy();
    }

    public static ModuleCallbackCanbusProxy getInstance() {
        return INSTANCE;
    }

    public void setCallbackCanbus(CallbackCanbusBase callback) {
        if (this.mCallback != callback) goto L6;
        return;
    L6:
        if (this.mCallback == null) goto L8;
        this.mCallback.out();
        DoorHelper.clearDoorUpdateCode();
    L8:
        this.mCallback = callback;
        if (this.mCallback == null) goto L11;
        this.mCallback.in();
        return;
    }

    public CallbackCanbusBase getCallbackCanbus() {
        return this.mCallback;
    }

    private ModuleCallbackCanbusProxy() {
    }

    private boolean intsOk(int[] ints, int min) {
        if (ints != null) goto L4;
    L7:
        return false;
    L4:
        if (ints.length < min) goto L7;
        return true;
    }

    @Override // com.syu.ipc.IModuleCallback
    public void update(int updateCode, int[] ints, float[] flts, String[] strs) throws RemoteException {
        if (updateCode >= 0) goto L6;
        return;
    L6:
        if (updateCode >= 1000) goto L10;
        IModuleCallback callback = this.mCallback;
        if (callback == null) goto L32;
        callback.update(updateCode, ints, flts, strs);
        return;
    L32:
        return;
    L10:
        switch(updateCode) {
            case 1000: goto L13;
            case 1001: goto L22;
            case 1002: goto L16;
            case 1003: goto L24;
            case 1008: goto L30;
            case 1015: goto L25;
            case 1021: goto L18;
            default: goto L44;
        };
    L18:
        IModuleCallback callback2 = this.mCallback;
        if (callback2 == null) goto L38;
        callback2.update(updateCode, ints, flts, strs);
        return;
    L38:
        return;
    L24:
        HandlerCanbus.update(updateCode, ints);
        return;
    L25:
        HandlerCanbus.updateCarBt(ints[0]);
        return;
    L30:
        Intent intent = new Intent("com.syu.canbus.enter.air");     // Catch: Exception -> L28
        intent.setPackage(TheApp.getInstance().getPackageName());     // Catch: Exception -> L28
        TheApp.getInstance().sendBroadcast(intent);     // Catch: Exception -> L28
        return;
    L46:
        return;
    L44:
        return;
    L13:
        if (intsOk(ints, 1) == false) goto L34;
        HandlerCanbus.canbusId(updateCode, ints[0]);
        return;
    L34:
        return;
    L16:
        if (intsOk(ints, 1) == false) goto L36;
        DoorHelper.doorWindowEnable(ints[0]);
        return;
    L36:
        return;
    L22:
        if (intsOk(ints, 1) == false) goto L40;
        AirHelper.airWindowEnable(ints[0]);
        return;
    }
}