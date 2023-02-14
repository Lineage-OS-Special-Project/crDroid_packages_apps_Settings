/*
 * SPDX-FileCopyrightText: Lineage OS Special Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.security;

import android.content.Context;

import com.android.settings.core.BasePreferenceController;

public class AutoRebootPreferenceController extends BasePreferenceController {

    public AutoRebootPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getPackageManager().hasSystemFeature("com.losp.privacy")
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public CharSequence getSummary() {
        return AutoRebootFragment.getLabel(mContext, AutoRebootFragment.getTimeout(mContext));
    }
}
