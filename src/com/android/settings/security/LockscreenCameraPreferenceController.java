/*
 * SPDX-FileCopyrightText: Lineage OS Special Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.security;

import android.content.Context;
import android.os.UserHandle;
import android.provider.Settings;

import com.android.internal.widget.LockPatternUtils;
import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

public class LockscreenCameraPreferenceController extends TogglePreferenceController {

    private static final String SETTING = "losp_lockscreen_camera";

    public LockscreenCameraPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        if (!mContext.getPackageManager().hasSystemFeature("com.losp.privacy")) {
            return UNSUPPORTED_ON_DEVICE;
        }
        return new LockPatternUtils(mContext).isSecure(UserHandle.myUserId())
                ? AVAILABLE : CONDITIONALLY_UNAVAILABLE;
    }

    @Override
    public boolean isChecked() {
        return Settings.Secure.getInt(mContext.getContentResolver(), SETTING, 1) != 0;
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        return Settings.Secure.putInt(mContext.getContentResolver(), SETTING, isChecked ? 1 : 0);
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_security;
    }
}
