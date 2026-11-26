package com.vf5regenlauncher.canbus;

import com.syu.ipc.IRemoteToolkit;
import com.syu.module.ConnectionObserver;

/* JADX INFO: loaded from: classes.dex */
public class ConnectionCanbus implements ConnectionObserver {
    private static final ConnectionCanbus INSTANCE = null;

    static {
        INSTANCE = new ConnectionCanbus();
    }

    public static ConnectionCanbus getInstance() {
        return INSTANCE;
    }

    private ConnectionCanbus() {
    }

    @Override // com.syu.module.ConnectionObserver
    public void onConnected(IRemoteToolkit toolkit) {
        DataCanbus.PROXY.setRemoteModule(toolkit.getRemoteModule(7));     // Catch: RemoteException -> L6
        ModuleCallbackCanbusProxy callback = ModuleCallbackCanbusProxy.getInstance();
        DataCanbus.PROXY.register(callback, 1000, 1);
        DataCanbus.PROXY.register(callback, FinalCanbus.U_AIR_WINDOW_ENABLE, 1);
        DataCanbus.PROXY.register(callback, FinalCanbus.U_DOOR_WINDOW_ENABLE, 1);
        DataCanbus.PROXY.register(callback, FinalCanbus.U_CAR_BT_ON, 1);
        DataCanbus.PROXY.register(callback, FinalCanbus.U_SHOW_AIR_WINDOW, 1);
        return;
    L6:
        e = move-exception;
        e.printStackTrace();
    }

    @Override // com.syu.module.ConnectionObserver
    public void onDisconnected() {
        DataCanbus.PROXY.setRemoteModule(null);
        DataCanbus.DATA[1000(0x3e8, float:1.401E-42)] = 0;
        ModuleCallbackCanbusProxy.getInstance().setCallbackCanbus(null);
    }
}