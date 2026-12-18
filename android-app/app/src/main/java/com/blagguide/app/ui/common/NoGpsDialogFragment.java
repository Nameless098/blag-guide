package com.blagguide.app.ui.common;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.blagguide.app.R;
import com.google.android.material.button.MaterialButton;

public class NoGpsDialogFragment extends DialogFragment {

    private static final String ARG_PERMISSION_GRANTED = "arg_permission_granted";

    public interface OnManualStartListener {
        void onManualStartRequested();
    }

    private OnManualStartListener listener;

    public static NoGpsDialogFragment newInstance(boolean permissionGranted) {
        NoGpsDialogFragment fragment = new NoGpsDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_PERMISSION_GRANTED, permissionGranted);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnManualStartListener(@Nullable OnManualStartListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.Theme_BlagGuide);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_error_no_gps, container, false);

        ImageButton btnBack = view.findViewById(R.id.btn_error_back);
        MaterialButton btnManual = view.findViewById(R.id.btn_manual_start);
        MaterialButton btnSettings = view.findViewById(R.id.btn_open_settings);

        btnBack.setOnClickListener(v -> dismiss());

        btnManual.setOnClickListener(v -> {
            if (listener != null) {
                listener.onManualStartRequested();
            }
            dismiss();
        });

        boolean permGranted = getArguments() != null && getArguments().getBoolean(ARG_PERMISSION_GRANTED, false);
        btnSettings.setOnClickListener(v -> {
            Intent intent;
            if (permGranted) {
                intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            } else {
                intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", requireContext().getPackageName(), null));
            }
            startActivity(intent);
            dismiss();
        });

        return view;
    }
}