package com.blagguide.app.ui.places;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.blagguide.app.R;
import com.blagguide.app.data.PlaceRepository;
import com.blagguide.app.data.local.PlaceEntity;

import java.util.List;

public class PlacesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stub, container, false);
        final TextView tv = view.findViewById(R.id.tv_stub_title);
        tv.setText("Загрузка мест с сервера...");

        PlaceRepository repository = new PlaceRepository(requireContext());
        repository.loadPlaces(new PlaceRepository.PlacesCallback() {
            @Override
            public void onLoaded(List<PlaceEntity> places, boolean fromCache) {
                if (!isAdded()) return;
                String text;
                if (fromCache) {
                    text = "Из кэша (офлайн): " + places.size() + " мест";
                } else {
                    text = "С сервера: " + places.size() + " мест";
                }
                if (!places.isEmpty()) {
                    text = text + "\nПервое место: " + places.get(0).getName();
                }
                tv.setText(text);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                tv.setText("Ошибка: " + message);
            }
        });

        return view;
    }
}