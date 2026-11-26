package com.vf5regenlauncher.canbus;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import com.syu.canbus.BaseActivity;
import com.syu.canbus.R;
import com.syu.module.IUiNotify;
import com.syu.module.canbus.DataCanbus;

/* JADX INFO: loaded from: classes.dex */
public class RZCVinFastPlusCarInfo extends BaseActivity implements View.OnClickListener {
    Runnable mCalTime;
    private IUiNotify mNotifyCanbus;

    public RZCVinFastPlusCarInfo() {
        this.mCalTime = new AnonymousClass1(this);
        this.mNotifyCanbus = new AnonymousClass2(this);
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_0453_rzc_vinfast_ev_carinfo);
        setSelfClick((Button) findViewById(R.id.btn_plus1), this);
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        DataCanbus.PROXY.cmd(0, new int[]{64, 0}, null, null);
        addNotify();
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        removeNotify();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch(v.getId()) {
            case 2131427457: goto L5;
            default: goto L4;
        };
    L4:
        return;
    L5:
        dialog(R.string.str_stop_charging, 51);
    }

    protected void dialog(int stringId, final int cmd) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(String.valueOf(getResources().getString(R.string.confirm)) + " " + getResources().getString(stringId));
        builder.setTitle(getResources().getString(R.string.tips));
        builder.setPositiveButton(getResources().getString(R.string.confirm), new AnonymousClass3(this, cmd));
        builder.setNegativeButton(getResources().getString(R.string.cancel), new AnonymousClass4(this));
        builder.create().show();
    }

    @Override // com.syu.canbus.BaseActivity
    public void addNotify() {
        DataCanbus.NOTIFY_EVENTS[113(0x71, float:1.58E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[114(0x72, float:1.6E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[115(0x73, float:1.61E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[116(0x74, float:1.63E-43)].addNotify(this.mNotifyCanbus, 1);
    }

    @Override // com.syu.canbus.BaseActivity
    public void removeNotify() {
        DataCanbus.NOTIFY_EVENTS[113(0x71, float:1.58E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[114(0x72, float:1.6E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[115(0x73, float:1.61E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[116(0x74, float:1.63E-43)].removeNotify(this.mNotifyCanbus);
    }
}