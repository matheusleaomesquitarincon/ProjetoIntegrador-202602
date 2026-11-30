package com.javastudio.app.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.ui.auth.LoginActivity;
import com.javastudio.app.ui.principal.PrincipalActivity;

public class RoteadorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        boolean logado = JavaStudioApp.de(this).sessao().estaLogado();
        startActivity(new Intent(this, logado ? PrincipalActivity.class : LoginActivity.class));
        finish();
    }
}
