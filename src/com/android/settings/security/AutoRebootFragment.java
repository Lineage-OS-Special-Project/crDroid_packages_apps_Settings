/*
 * SPDX-FileCopyrightText: Lineage OS Special Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.security;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.provider.Settings;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceScreen;

import com.android.internal.widget.LockPatternUtils;
import com.android.settings.R;
import com.android.settings.password.ChooseLockSettingsHelper;
import com.android.settings.widget.RadioButtonPickerFragment;
import com.android.settingslib.widget.CandidateInfo;
import com.android.settingslib.widget.FooterPreference;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Changing the timeout needs the screen lock credential, like GrapheneOS does. */
public class AutoRebootFragment extends RadioButtonPickerFragment {

    static final String SETTING = "losp_auto_reboot_timeout";
    static final int DEFAULT_TIMEOUT_MS = (int) TimeUnit.HOURS.toMillis(18);

    private boolean mCredentialConfirmed;
    @Nullable
    private String mPendingKey;

    private final ActivityResultLauncher<Intent> mConfirmCredential =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    this::onConfirmCredentialResult);

    static int getTimeout(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), SETTING, DEFAULT_TIMEOUT_MS);
    }

    @Nullable
    static CharSequence getLabel(Context context, int timeoutMs) {
        final String[] values = context.getResources().getStringArray(R.array.auto_reboot_values);
        final String[] entries = context.getResources().getStringArray(R.array.auto_reboot_entries);
        final String value = Integer.toString(timeoutMs);
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return entries[i];
            }
        }
        return null;
    }

    @Override
    public int getMetricsCategory() {
        return METRICS_CATEGORY_UNKNOWN;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.losp_auto_reboot_settings;
    }

    @Override
    protected List<? extends CandidateInfo> getCandidates() {
        final String[] values = getResources().getStringArray(R.array.auto_reboot_values);
        final String[] entries = getResources().getStringArray(R.array.auto_reboot_entries);
        final List<Candidate> candidates = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            candidates.add(new Candidate(entries[i], values[i]));
        }
        return candidates;
    }

    @Override
    protected String getDefaultKey() {
        return Integer.toString(getTimeout(requireContext()));
    }

    @Override
    protected boolean setDefaultKey(String key) {
        if (key.equals(getDefaultKey())) {
            return true;
        }
        final Context context = requireContext();
        if (!mCredentialConfirmed && new LockPatternUtils(context).isSecure(context.getUserId())) {
            mPendingKey = key;
            new ChooseLockSettingsHelper.Builder(requireActivity())
                    .setActivityResultLauncher(mConfirmCredential)
                    .setForegroundOnly(true)
                    .show();
            return false;
        }
        return Settings.Global.putInt(context.getContentResolver(), SETTING,
                Integer.parseInt(key));
    }

    private void onConfirmCredentialResult(@Nullable ActivityResult result) {
        final String key = mPendingKey;
        mPendingKey = null;
        if (result != null && result.getResultCode() == Activity.RESULT_OK) {
            mCredentialConfirmed = true;
            if (key != null && setDefaultKey(key)) {
                updateCheckedState(key);
            }
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (!requireActivity().isChangingConfigurations()) {
            mCredentialConfirmed = false;
        }
    }

    @Override
    protected void addStaticPreferences(PreferenceScreen screen) {
        final FooterPreference footer = new FooterPreference(screen.getContext());
        footer.setKey("auto_reboot_footer");
        footer.setTitle(R.string.auto_reboot_footer);
        screen.addPreference(footer);
    }

    private static final class Candidate extends CandidateInfo {
        private final CharSequence mLabel;
        private final String mKey;

        Candidate(CharSequence label, String key) {
            super(true);
            mLabel = label;
            mKey = key;
        }

        @Override
        public CharSequence loadLabel() {
            return mLabel;
        }

        @Override
        public Drawable loadIcon() {
            return null;
        }

        @Override
        public String getKey() {
            return mKey;
        }
    }
}
