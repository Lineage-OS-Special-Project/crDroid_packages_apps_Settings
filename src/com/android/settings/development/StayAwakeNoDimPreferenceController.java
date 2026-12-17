/*
 * SPDX-FileCopyrightText: 2026 Lineage OS Special Project (LOSP)
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.development;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.TwoStatePreference;

import com.android.settings.core.PreferenceControllerMixin;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.core.lifecycle.LifecycleObserver;
import com.android.settingslib.core.lifecycle.events.OnPause;
import com.android.settingslib.core.lifecycle.events.OnResume;
import com.android.settingslib.development.DeveloperOptionsPreferenceController;

/** "Do not dim display": shown only while Stay awake is on. */
public class StayAwakeNoDimPreferenceController extends DeveloperOptionsPreferenceController
        implements Preference.OnPreferenceChangeListener, LifecycleObserver, OnResume, OnPause,
        PreferenceControllerMixin {

    private static final String PREFERENCE_KEY = "stay_awake_no_dim";

    private final ContentObserver mStayAwakeObserver =
            new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange) {
                    if (mPreference != null) {
                        updateState(mPreference);
                    }
                }
            };

    private TwoStatePreference mPreference;

    public StayAwakeNoDimPreferenceController(Context context, Lifecycle lifecycle) {
        super(context);
        if (lifecycle != null) {
            lifecycle.addObserver(this);
        }
    }

    @Override
    public String getPreferenceKey() {
        return PREFERENCE_KEY;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mPreference = screen.findPreference(getPreferenceKey());
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        Settings.Global.putInt(mContext.getContentResolver(),
                Settings.Global.STAY_ON_NO_DIM, (Boolean) newValue ? 1 : 0);
        return true;
    }

    @Override
    public void updateState(Preference preference) {
        final ContentResolver resolver = mContext.getContentResolver();
        final boolean stayAwake = Settings.Global.getInt(resolver,
                Settings.Global.STAY_ON_WHILE_PLUGGED_IN, 0) != 0;
        preference.setVisible(stayAwake);
        ((TwoStatePreference) preference).setChecked(
                Settings.Global.getInt(resolver, Settings.Global.STAY_ON_NO_DIM, 0) != 0);
    }

    @Override
    public void onResume() {
        mContext.getContentResolver().registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.STAY_ON_WHILE_PLUGGED_IN),
                false, mStayAwakeObserver);
    }

    @Override
    public void onPause() {
        mContext.getContentResolver().unregisterContentObserver(mStayAwakeObserver);
    }

    @Override
    protected void onDeveloperOptionsSwitchDisabled() {
        super.onDeveloperOptionsSwitchDisabled();
        Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.STAY_ON_NO_DIM, 0);
        if (mPreference != null) {
            mPreference.setChecked(false);
        }
    }
}
