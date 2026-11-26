package com.vf5regenlauncher.canbus;

import com.syu.ipc.RemoteModuleProxy;
import com.syu.module.UiNotifyEvent;
import com.syu.ui.air.AirHelper;
import com.syu.ui.door.DoorHelper;

/* JADX INFO: loaded from: classes.dex */
public class DataCanbus {
    public static final int[] DATA = null;
    public static final boolean DEBUG_AIR = true;
    public static final boolean DEBUG_DOOR = true;
    public static final UiNotifyEvent[] NOTIFY_EVENTS = null;
    public static final RemoteModuleProxy PROXY = null;
    public static int carId;
    public static int sCanbusId;

    public DataCanbus() {
    }

    static {
        PROXY = new RemoteModuleProxy();
        DATA = new int[FinalCanbus.U_CNT_MAX];
        NOTIFY_EVENTS = new UiNotifyEvent[FinalCanbus.U_CNT_MAX];
        int i = 0;
    L3:
        if (i >= 1200) goto L4;
        NOTIFY_EVENTS[i] = new UiNotifyEvent(i);
        i = i + 1;
        goto L3
    L4:
        DATA[1001(0x3e9, float:1.403E-42)] = 1;
        DATA[1002(0x3ea, float:1.404E-42)] = 1;
        DoorHelper.doorWindowEnable(1);
        AirHelper.airWindowEnable(1);
    }
}