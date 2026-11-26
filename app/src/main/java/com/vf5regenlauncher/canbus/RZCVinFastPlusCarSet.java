package com.vf5regenlauncher.canbus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import com.syu.canbus.BaseActivity;
import com.syu.canbus.R;
import com.syu.module.IUiNotify;
import com.syu.module.canbus.DataCanbus;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class RZCVinFastPlusCarSet extends BaseActivity implements View.OnClickListener {
    int language_set;
    private PopupWindow mLauStyle;
    public ArrayList<String> mLauStylelist;
    public ListView mLauStylelv;
    IUiNotify mNotifyCanbus;
    private View mPopShowView;
    int[] send_lang;

    public RZCVinFastPlusCarSet() {
        this.language_set = 255;
        this.mNotifyCanbus = new AnonymousClass1(this);
    }

    static /* synthetic */ View access$2(RZCVinFastPlusCarSet r1) {
        return r1.mPopShowView;
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_0453_rzc_vinfast_settings);
        init();
    }

    static /* synthetic */ PopupWindow access$0(RZCVinFastPlusCarSet r1) {
        return r1.mLauStyle;
    }

    static /* synthetic */ void access$1(RZCVinFastPlusCarSet r0) {
        r0.initLauStyle();
    }

    private void initLauStyle() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.layout_lauguage, null);
        this.mLauStyle = new PopupWindow(layout, 548, 408);
        this.mLauStyle.setBackgroundDrawable(getResources().getDrawable(R.drawable.bk_models_pop));
        this.mLauStyle.setFocusable(true);
        this.mLauStyle.setTouchable(true);
        this.mLauStyle.setOutsideTouchable(true);
        this.mLauStylelv = (ListView) layout.findViewById(R.id.lauguageListview);
        this.mLauStylelv.setAdapter(new ArrayAdapter(this, R.layout.sound_effect_item, this.mLauStylelist));
        this.mLauStylelv.setItemsCanFocus(false);
        this.mLauStylelv.setChoiceMode(1);
        this.mLauStylelv.setOnItemClickListener(new AnonymousClass2(this));
    }

    public void updateLauguageSet() {
        int value = DataCanbus.DATA[111(0x6f, float:1.56E-43)];
        int i = 0;
    L4:
        if (i >= this.mLauStylelist.size()) goto L6;
        if (value == this.send_lang[i]) goto L6;
        i = i + 1;
    L6:
        if (i < this.mLauStylelist.size()) goto L8;
        return;
    L8:
        if (((TextView) findViewById(R.id.lauguage_set_curr)) == null) goto L11;
        ((TextView) findViewById(R.id.lauguage_set_curr)).setText(this.mLauStylelist.get(i));
    L11:
        if (this.mLauStylelv == null) goto L20;
        this.mLauStylelv.setItemChecked(i, true);
        return;
    }

    @Override // com.syu.canbus.BaseActivity
    public void init() {
        this.mPopShowView = getWindow().getDecorView();
        this.mLauStylelist = new ArrayList();
        this.mLauStylelist.add("Viet Nam");
        this.mLauStylelist.add(getResources().getString(R.string.wc_psa_all_lauguage_set_value_1));
        this.send_lang = new int[]{0, 1};
        if (this.send_lang.length != this.mLauStylelist.size()) goto L5;
        setSelfClick((CheckedTextView) findViewById(R.id.all_func_btn_lauguage_set), new AnonymousClass3(this));
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext1), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext2), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext3), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext4), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext5), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext6), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext7), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext8), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext9), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext10), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext11), this);
        setSelfClick((CheckedTextView) findViewById(R.id.ctv_checkedtext12), this);
        setSelfClick((Button) findViewById(R.id.btn_minus1), this);
        setSelfClick((Button) findViewById(R.id.btn_plus1), this);
        setSelfClick((Button) findViewById(R.id.btn_minus2), this);
        setSelfClick((Button) findViewById(R.id.btn_plus2), this);
        setSelfClick((Button) findViewById(R.id.btn_minus3), this);
        setSelfClick((Button) findViewById(R.id.btn_plus3), this);
        setSelfClick((Button) findViewById(R.id.btn_minus4), this);
        setSelfClick((Button) findViewById(R.id.btn_plus4), this);
        setSelfClick((Button) findViewById(R.id.btn_minus5), this);
        setSelfClick((Button) findViewById(R.id.btn_plus5), this);
        setSelfClick((Button) findViewById(R.id.btn_minus6), this);
        setSelfClick((Button) findViewById(R.id.btn_plus6), this);
        setSelfClick((Button) findViewById(R.id.btn_minus7), this);
        setSelfClick((Button) findViewById(R.id.btn_plus7), this);
        setSelfClick((Button) findViewById(R.id.btn_minus8), this);
        setSelfClick((Button) findViewById(R.id.btn_plus8), this);
        return;
    L5:
        throw new IllegalArgumentException("Language list length is not equal to lang cmd length");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch(v.getId()) {
            case 2131427455: goto L77;
            case 2131427457: goto L81;
            case 2131427458: goto L85;
            case 2131427460: goto L89;
            case 2131427461: goto L93;
            case 2131427463: goto L97;
            case 2131427464: goto L101;
            case 2131427466: goto L105;
            case 2131427467: goto L109;
            case 2131427469: goto L113;
            case 2131427470: goto L117;
            case 2131427472: goto L121;
            case 2131427473: goto L125;
            case 2131427475: goto L129;
            case 2131427476: goto L133;
            case 2131427478: goto L137;
            case 2131427530: goto L5;
            case 2131427546: goto L11;
            case 2131427547: goto L17;
            case 2131427549: goto L23;
            case 2131427552: goto L29;
            case 2131427553: goto L35;
            case 2131427554: goto L41;
            case 2131427555: goto L47;
            case 2131427556: goto L53;
            case 2131427557: goto L59;
            case 2131427558: goto L65;
            case 2131427559: goto L71;
            default: goto L4;
        };
    L4:
        return;
    L5:
        int value = DataCanbus.DATA[96];
        if (value != 1) goto L9;
        value = 0;
    L8:
        setCarInfo(2, value);
        return;
    L9:
        if (value != 0) goto L8;
        value = 1;
        goto L8
    L11:
        int value2 = DataCanbus.DATA[98];
        if (value2 != 1) goto L15;
        value2 = 0;
    L14:
        setCarInfo(5, value2);
        return;
    L15:
        if (value2 != 0) goto L14;
        value2 = 1;
        goto L14
    L17:
        int value3 = DataCanbus.DATA[99];
        if (value3 != 1) goto L21;
        value3 = 0;
    L20:
        setCarInfo(6, value3);
        return;
    L21:
        if (value3 != 0) goto L20;
        value3 = 1;
        goto L20
    L23:
        int value4 = DataCanbus.DATA[100];
        if (value4 != 1) goto L27;
        value4 = 0;
    L26:
        setCarInfo(7, value4);
        return;
    L27:
        if (value4 != 0) goto L26;
        value4 = 1;
        goto L26
    L29:
        int value5 = DataCanbus.DATA[102(0x66, float:1.43E-43)];
        if (value5 != 1) goto L33;
        value5 = 0;
    L32:
        setCarInfo(16, value5);
        return;
    L33:
        if (value5 != 0) goto L32;
        value5 = 1;
        goto L32
    L35:
        int value6 = DataCanbus.DATA[103(0x67, float:1.44E-43)];
        if (value6 != 1) goto L39;
        value6 = 0;
    L38:
        setCarInfo(17, value6);
        return;
    L39:
        if (value6 != 0) goto L38;
        value6 = 1;
        goto L38
    L41:
        int value7 = DataCanbus.DATA[104(0x68, float:1.46E-43)];
        if (value7 != 1) goto L45;
        value7 = 0;
    L44:
        setCarInfo(18, value7);
        return;
    L45:
        if (value7 != 0) goto L44;
        value7 = 1;
        goto L44
    L47:
        int value8 = DataCanbus.DATA[105(0x69, float:1.47E-43)];
        if (value8 != 1) goto L51;
        value8 = 0;
    L50:
        setCarInfo(19, value8);
        return;
    L51:
        if (value8 != 0) goto L50;
        value8 = 1;
        goto L50
    L53:
        int value9 = DataCanbus.DATA[106(0x6a, float:1.49E-43)];
        if (value9 != 1) goto L57;
        value9 = 0;
    L56:
        setCarInfo(20, value9);
        return;
    L57:
        if (value9 != 0) goto L56;
        value9 = 1;
        goto L56
    L59:
        int value10 = DataCanbus.DATA[107(0x6b, float:1.5E-43)];
        if (value10 != 1) goto L63;
        value10 = 0;
    L62:
        setCarInfo(21, value10);
        return;
    L63:
        if (value10 != 0) goto L62;
        value10 = 1;
        goto L62
    L65:
        int value11 = DataCanbus.DATA[108(0x6c, float:1.51E-43)];
        if (value11 != 1) goto L69;
        value11 = 0;
    L68:
        setCarInfo(32, value11);
        return;
    L69:
        if (value11 != 0) goto L68;
        value11 = 1;
        goto L68
    L71:
        int value12 = DataCanbus.DATA[117(0x75, float:1.64E-43)];
        if (value12 != 1) goto L75;
        value12 = 0;
    L74:
        setCarInfo(35, value12);
        return;
    L75:
        if (value12 != 0) goto L74;
        value12 = 1;
        goto L74
    L77:
        int value13 = DataCanbus.DATA[94] - 1;
        if (value13 >= 0) goto L80;
        value13 = 3;
    L80:
        setCarInfo(1, value13);
        return;
    L81:
        int value14 = DataCanbus.DATA[94] + 1;
        if (value14 <= 3) goto L84;
        value14 = 0;
    L84:
        setCarInfo(1, value14);
        return;
    L85:
        int value15 = DataCanbus.DATA[95] - 1;
        if (value15 >= 0) goto L88;
        value15 = 5;
    L88:
        setCarInfo(3, value15);
        return;
    L89:
        int value16 = DataCanbus.DATA[95] + 1;
        if (value16 <= 5) goto L92;
        value16 = 0;
    L92:
        setCarInfo(3, value16);
        return;
    L93:
        int value17 = DataCanbus.DATA[97] - 1;
        if (value17 >= 0) goto L96;
        value17 = 4;
    L96:
        setCarInfo(4, value17);
        return;
    L97:
        int value18 = DataCanbus.DATA[97] + 1;
        if (value18 <= 4) goto L100;
        value18 = 0;
    L100:
        setCarInfo(4, value18);
        return;
    L101:
        int value19 = DataCanbus.DATA[101(0x65, float:1.42E-43)];
        if (value19 <= 0) goto L104;
        value19 = value19 - 1;
    L104:
        setCarInfo(8, value19);
        return;
    L105:
        int value20 = DataCanbus.DATA[101(0x65, float:1.42E-43)];
        if (value20 >= 80) goto L108;
        value20 = value20 + 1;
    L108:
        setCarInfo(8, value20);
        return;
    L109:
        int value21 = DataCanbus.DATA[109(0x6d, float:1.53E-43)] - 1;
        if (value21 >= 0) goto L112;
        value21 = 1;
    L112:
        setCarInfo(33, value21);
        return;
    L113:
        int value22 = DataCanbus.DATA[109(0x6d, float:1.53E-43)] + 1;
        if (value22 <= 1) goto L116;
        value22 = 0;
    L116:
        setCarInfo(33, value22);
        return;
    L117:
        int value23 = DataCanbus.DATA[110(0x6e, float:1.54E-43)] - 1;
        if (value23 >= 0) goto L120;
        value23 = 2;
    L120:
        setCarInfo(34, value23);
        return;
    L121:
        int value24 = DataCanbus.DATA[110(0x6e, float:1.54E-43)] + 1;
        if (value24 <= 2) goto L124;
        value24 = 0;
    L124:
        setCarInfo(34, value24);
        return;
    L125:
        int value25 = DataCanbus.DATA[112(0x70, float:1.57E-43)];
        if (value25 <= 0) goto L128;
        value25 = value25 - 1;
    L128:
        setCarInfo(49, value25);
        return;
    L129:
        int value26 = DataCanbus.DATA[112(0x70, float:1.57E-43)];
        if (value26 >= 14) goto L132;
        value26 = value26 + 1;
    L132:
        setCarInfo(49, value26);
        return;
    L133:
        int value27 = DataCanbus.DATA[118(0x76, float:1.65E-43)];
        if (value27 <= 0) goto L136;
        value27 = value27 - 1;
    L136:
        setCarInfo(52, value27);
        return;
    L137:
        int value28 = DataCanbus.DATA[118(0x76, float:1.65E-43)];
        if (value28 >= 5) goto L140;
        value28 = value28 + 1;
    L140:
        setCarInfo(52, value28);
    }

    public void setCarInfo(int value0, int value1) {
        DataCanbus.PROXY.cmd(1, new int[]{value0, value1}, null, null);
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        DataCanbus.PROXY.cmd(0, new int[]{38, 0}, null, null);
        addNotify();
    }

    @Override // com.syu.canbus.BaseActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        removeNotify();
    }

    @Override // com.syu.canbus.BaseActivity
    public void addNotify() {
        DataCanbus.NOTIFY_EVENTS[94].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[95].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[96].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[97].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[98].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[99].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[100].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[101(0x65, float:1.42E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[102(0x66, float:1.43E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[103(0x67, float:1.44E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[104(0x68, float:1.46E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[105(0x69, float:1.47E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[106(0x6a, float:1.49E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[107(0x6b, float:1.5E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[108(0x6c, float:1.51E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[109(0x6d, float:1.53E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[110(0x6e, float:1.54E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[111(0x6f, float:1.56E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[112(0x70, float:1.57E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[113(0x71, float:1.58E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[114(0x72, float:1.6E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[115(0x73, float:1.61E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[116(0x74, float:1.63E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[117(0x75, float:1.64E-43)].addNotify(this.mNotifyCanbus, 1);
        DataCanbus.NOTIFY_EVENTS[118(0x76, float:1.65E-43)].addNotify(this.mNotifyCanbus, 1);
    }

    @Override // com.syu.canbus.BaseActivity
    public void removeNotify() {
        DataCanbus.NOTIFY_EVENTS[94].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[95].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[96].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[97].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[98].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[99].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[100].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[101(0x65, float:1.42E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[102(0x66, float:1.43E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[103(0x67, float:1.44E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[104(0x68, float:1.46E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[105(0x69, float:1.47E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[106(0x6a, float:1.49E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[107(0x6b, float:1.5E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[108(0x6c, float:1.51E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[109(0x6d, float:1.53E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[110(0x6e, float:1.54E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[111(0x6f, float:1.56E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[112(0x70, float:1.57E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[113(0x71, float:1.58E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[114(0x72, float:1.6E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[115(0x73, float:1.61E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[116(0x74, float:1.63E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[117(0x75, float:1.64E-43)].removeNotify(this.mNotifyCanbus);
        DataCanbus.NOTIFY_EVENTS[118(0x76, float:1.65E-43)].removeNotify(this.mNotifyCanbus);
    }
}