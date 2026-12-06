package com.blagguide.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.blagguide.app.R;
import com.blagguide.app.data.local.AppDatabase;
import com.blagguide.app.data.local.PrefsManager;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private TextView tvUsername;
    private TextView tvSubtitle;
    private TextView tvProgress;
    private TextView tvCacheStatus;
    private ProgressBar progressVisited;
    private MaterialButton btnOpenAuth;
    private ImageButton btnLogout;
    private PrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        prefsManager = new PrefsManager(requireContext());

        tvUsername = view.findViewById(R.id.tv_profile_username);
        tvSubtitle = view.findViewById(R.id.tv_profile_subtitle);
        tvProgress = view.findViewById(R.id.tv_profile_progress);
        tvCacheStatus = view.findViewById(R.id.tv_cache_status);
        progressVisited = view.findViewById(R.id.progress_visited);
        btnOpenAuth = view.findViewById(R.id.btn_open_auth);
        btnLogout = view.findViewById(R.id.btn_logout);
        ImageButton btnSettings = view.findViewById(R.id.btn_profile_settings);

        btnOpenAuth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), AuthActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefsManager.logout();
                updateUi();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(requireContext(), "Экран настроек сделаем в следующей задаче", Toast.LENGTH_SHORT).show();
            }
        });

        updateUi();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUi();
    }

    private void updateUi() {
        if (prefsManager.isLoggedIn()) {
            String name = prefsManager.getUsername();
            tvUsername.setText(name != null ? name : "Исследователь");
            tvSubtitle.setText("Исследователь");
            btnOpenAuth.setVisibility(View.GONE);
            btnLogout.setVisibility(View.VISIBLE);
        } else {
            tvUsername.setText("Гость");
            tvSubtitle.setText("Войдите, чтобы оставлять отзывы");
            btnOpenAuth.setVisibility(View.VISIBLE);
            btnLogout.setVisibility(View.GONE);
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                int total = AppDatabase.getInstance(requireContext()).placeDao().getAllPlaces().size();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isAdded()) return;
                            tvProgress.setText("0 из " + total);
                            progressVisited.setProgress(0);
                            tvCacheStatus.setText("Офлайн-кэш: загружено " + total + " мест");
                        }
                    });
                }
            }
        }).start();
    }
}