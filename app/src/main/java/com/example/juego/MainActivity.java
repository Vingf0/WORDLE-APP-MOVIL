package com.example.juego;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void lanzarJuego(View v) {
        Intent i = new Intent(this, JuegoActivity.class);
        startActivity(i);
    }

    public void lanzarCreditos(View v) {
        Intent i = new Intent(this, CreditosActivity.class);
        startActivity(i);
    }
}