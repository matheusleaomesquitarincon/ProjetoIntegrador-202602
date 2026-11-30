package com.javastudio.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.javastudio.app.databinding.ActivityCadastroConcluidoBinding;
import com.javastudio.app.ui.BarrasDoSistema;

public class CadastroConcluidoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        ActivityCadastroConcluidoBinding visao = ActivityCadastroConcluidoBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        String email = getIntent().getStringExtra(LoginActivity.EXTRA_EMAIL);
        visao.botaoIrLogin.setOnClickListener(clique -> {
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .putExtra(LoginActivity.EXTRA_EMAIL, email));
            finish();
        });
    }
}
