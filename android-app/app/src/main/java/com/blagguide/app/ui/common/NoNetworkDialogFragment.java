package com.blagguide.app.ui.common;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.blagguide.app.MainActivity;
import com.blagguide.app.R;
import com.blagguide.app.util.NetworkUtils;
import com.google.android.material.button.MaterialButton;

public class NoNetworkDialogFragment extends DialogFragment {

    public interface OnRetryListener {
        void onRetry();
    }

    private OnRetryListener retryListener;

    public void setOnRetryListener(@Nullable OnRetryListener retryListener) {
        this.retryListener = retryListener;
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
        View view = inflater.inflate(R.layout.dialog_error_no_network, container, false);

        ImageButton btnBack = view.findViewById(R.id.btn_error_back);
        MaterialButton btnRetry = view.findViewById(R.id.btn_retry_network);
        MaterialButton btnCatalog = view.findViewById(R.id.btn_open_catalog);

        btnBack.setOnClickListener(v -> dismiss());

        btnRetry.setOnClickListener(v -> {
            if (NetworkUtils.isNetworkAvailable(requireContext())) {
                dismiss();
                if (retryListener != null) {
                    retryListener.onRetry();
                }
            } else {
                Toast.makeText(requireContext(), "Интернет всё ещё недоступен", Toast.LENGTH_SHORT).show();
            }
        });

        btnCatalog.setOnClickListener(v -> {
            dismiss();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openPlacesCatalog();
            }
        });

        return view;
    }
}
