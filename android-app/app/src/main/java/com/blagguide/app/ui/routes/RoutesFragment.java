package com.blagguide.app.ui.routes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.blagguide.app.R;
import com.blagguide.app.ui.common.NoNetworkDialogFragment;
import com.blagguide.app.util.NetworkUtils;

public class RoutesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stub, container, false);
        TextView tv = view.findViewById(R.id.tv_stub_title);
        tv.setText("Маршруты по городу");

        if (!NetworkUtils.isNetworkAvailable(requireContext())) {
            NoNetworkDialogFragment dialog = new NoNetworkDialogFragment();
            dialog.setOnRetryListener(() ->
                    Toast.makeText(requireContext(), "Соединение восстановлено", Toast.LENGTH_SHORT).show()
            );
            dialog.show(getParentFragmentManager(), "routes_no_network");
        }
        return view;
    }
}