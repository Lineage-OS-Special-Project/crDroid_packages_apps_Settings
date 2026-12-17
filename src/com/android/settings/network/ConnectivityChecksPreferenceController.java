/*
 * SPDX-FileCopyrightText: Lineage OS Special Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.network;

import android.content.Context;
import android.provider.Settings;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

public class ConnectivityChecksPreferenceController extends TogglePreferenceController {

    private static final int CAPTIVE_PORTAL_MODE_IGNORE = 0;
    private static final int CAPTIVE_PORTAL_MODE_PROMPT = 1;

    public ConnectivityChecksPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getPackageManager().hasSystemFeature("com.losp.privacy")
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public boolean isChecked() {
        return Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.CAPTIVE_PORTAL_MODE, CAPTIVE_PORTAL_MODE_PROMPT)
                != CAPTIVE_PORTAL_MODE_IGNORE;
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        return Settings.Global.putInt(mContext.getContentResolver(),
                Settings.Global.CAPTIVE_PORTAL_MODE,
                isChecked ? CAPTIVE_PORTAL_MODE_PROMPT : CAPTIVE_PORTAL_MODE_IGNORE);
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_network;
    }
}
