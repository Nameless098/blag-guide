package com.blagguide.app.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.blagguide.app.R;
import com.blagguide.app.data.local.PrefsManager;
import com.blagguide.app.data.remote.ApiService;
import com.blagguide.app.data.remote.RetrofitClient;
import com.blagguide.app.model.AuthRequest;
import com.blagguide.app.model.AuthResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthActivity extends AppCompatActivity {

    private TextView tabLogin;
    private TextView tabRegister;
    private TextView tvError;
    private TextView tvSwitchMode;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;

    private boolean isRegisterMode = false;
    private PrefsManager prefsManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.auth_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bars.top, 0, bars.bottom);
            return insets;
        });

        prefsManager = new PrefsManager(this);
        apiService = RetrofitClient.getApiService(this);

        ImageButton btnBack = findViewById(R.id.btn_auth_back);
        tabLogin = findViewById(R.id.tab_login);
        tabRegister = findViewById(R.id.tab_register);
        tvError = findViewById(R.id.tv_auth_error);
        tvSwitchMode = findViewById(R.id.tv_switch_mode);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnSubmit = findViewById(R.id.btn_auth_submit);
        progressBar = findViewById(R.id.progress_auth);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        tabLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRegisterMode = false;
                updateModeUi();
            }
        });

        tabRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRegisterMode = true;
                updateModeUi();
            }
        });

        tvSwitchMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRegisterMode = !isRegisterMode;
                updateModeUi();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitAuth();
            }
        });
    }

    private void updateModeUi() {
        tvError.setVisibility(View.GONE);
        int primaryColor = ContextCompat.getColor(this, R.color.color_primary);
        int secondaryColor = ContextCompat.getColor(this, R.color.color_text_secondary);

        if (isRegisterMode) {
            tabLogin.setBackground(null);
            tabLogin.setTextColor(secondaryColor);
            tabRegister.setBackgroundResource(R.drawable.bg_tab_active);
            tabRegister.setTextColor(primaryColor);
            btnSubmit.setText("Зарегистрироваться");
            tvSwitchMode.setText("Уже есть аккаунт? Войти");
        } else {
            tabLogin.setBackgroundResource(R.drawable.bg_tab_active);
            tabLogin.setTextColor(primaryColor);
            tabRegister.setBackground(null);
            tabRegister.setTextColor(secondaryColor);
            btnSubmit.setText("Войти");
            tvSwitchMode.setText("Нет аккаунта? Зарегистрироваться");
        }
    }

    private void submitAuth() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (username.isEmpty()) {
            showError("Введите логин");
            return;
        }
        if (isRegisterMode && username.length() < 3) {
            showError("Логин должен быть от 3 символов");
            return;
        }
        if (password.isEmpty()) {
            showError("Введите пароль");
            return;
        }
        if (isRegisterMode && password.length() < 6) {
            showError("Пароль должен быть от 6 символов");
            return;
        }

        setLoading(true);
        AuthRequest request = new AuthRequest(username, password);
        Call<AuthResponse> call = isRegisterMode
                ? apiService.register(request)
                : apiService.login(request);

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse body = response.body();
                    String savedName = body.getUser() != null ? body.getUser().getUsername() : username;
                    prefsManager.saveAuth(body.getToken(), savedName);
                    Toast.makeText(AuthActivity.this, "Добро пожаловать, " + savedName + "!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    showError(parseErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(false);
                showError("Нет связи с сервером: " + t.getMessage());
            }
        });
    }

    private String parseErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String json = response.errorBody().string();
                JSONObject obj = new JSONObject(json);
                if (obj.has("error")) {
                    return obj.getString("error");
                }
            }
        } catch (Exception ignored) {
        }
        return "Ошибка сервера (" + response.code() + ")";
    }

    private void showError(String text) {
        tvError.setText(text);
        tvError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!loading);
        if (loading) {
            tvError.setVisibility(View.GONE);
        }
    }
}