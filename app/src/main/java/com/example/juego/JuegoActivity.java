package com.example.juego;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

public class JuegoActivity extends AppCompatActivity {

    private EditText[] casillas = new EditText[4];
    private String[] listaPalabras = {"JAVA", "HOLA", "CASA", "AZUL", "ROJO", "PERO", "GATO", "SOLA", "MESA", "VIDA", "COSA", "LUNA"};
    private String palabraSecreta;
    private int vidas = 5;
    private int racha = 0;

    private TextView tvVidas, tvRecord;
    private Button btnVerificar, btnNuevoJuego;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego);

        // 1. Vincular Vistas
        tvVidas = findViewById(R.id.tvVidas);
        tvRecord = findViewById(R.id.tvRecord);
        btnVerificar = findViewById(R.id.btnVerificar);
        btnNuevoJuego = findViewById(R.id.btnNuevoJuego);

        casillas[0] = findViewById(R.id.letra1);
        casillas[1] = findViewById(R.id.letra2);
        casillas[2] = findViewById(R.id.letra3);
        casillas[3] = findViewById(R.id.letra4);

        // 2. Configurar comportamiento del teclado del teléfono
        configurarLogicaTeclado();

        // 3. Cargar datos iniciales
        cargarRachaDesdeBD();
        seleccionarPalabraAleatoria();
    }

    private void seleccionarPalabraAleatoria() {
        Random r = new Random();
        palabraSecreta = listaPalabras[r.nextInt(listaPalabras.length)];
    }

    private void configurarLogicaTeclado() {
        for (int i = 0; i < 4; i++) {
            final int indice = i;

            casillas[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && indice < 3) {
                        casillas[indice + 1].requestFocus();
                    }
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });

            casillas[i].setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                        if (casillas[indice].getText().toString().isEmpty() && indice > 0) {
                            casillas[indice - 1].requestFocus();
                        }
                    }
                    return false;
                }
            });
        }
    }

    public void comprobarPalabra(View v) {
        StringBuilder intento = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            intento.append(casillas[i].getText().toString().toUpperCase());
        }

        if (intento.length() < 4) {
            Toast.makeText(this, "Completa las 4 letras", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pintar colores
        for (int i = 0; i < 4; i++) {
            char letraIntento = intento.charAt(i);
            if (letraIntento == palabraSecreta.charAt(i)) {
                casillas[i].setBackgroundColor(Color.parseColor("#6AAA64"));
            } else if (palabraSecreta.contains(String.valueOf(letraIntento))) {
                casillas[i].setBackgroundColor(Color.parseColor("#C9B458"));
            } else {
                casillas[i].setBackgroundColor(Color.parseColor("#787C7E"));
            }
        }

        if (intento.toString().equals(palabraSecreta)) {
            finalizarPartida(true);
        } else {
            vidas--;
            tvVidas.setText("Intentos restantes: " + vidas);
            if (vidas == 0) {
                finalizarPartida(false);
            } else {
                casillas[0].requestFocus();
            }
        }
    }

    private void finalizarPartida(boolean gano) {
        btnVerificar.setEnabled(false);
        btnNuevoJuego.setVisibility(View.VISIBLE);

        if (gano) {
            Toast.makeText(this, "¡GANASTE!", Toast.LENGTH_SHORT).show();
            sonarVictoria();
            actualizarRacha(true);
        } else {
            Toast.makeText(this, "PERDISTE. Era: " + palabraSecreta, Toast.LENGTH_LONG).show();
            actualizarRacha(false);
        }
    }

    private void sonarVictoria() {
        try {
            MediaPlayer mp = MediaPlayer.create(this, R.raw.victoria);
            mp.start();
            mp.setOnCompletionListener(MediaPlayer::release);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarRachaDesdeBD() {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this, "juego", null, 1);
        SQLiteDatabase bd = admin.getReadableDatabase();
        Cursor fila = bd.rawQuery("select racha from puntaje where id=1", null);
        if (fila.moveToFirst()) {
            racha = fila.getInt(0);
            tvRecord.setText("Racha actual: " + racha);
        }
        bd.close();
    }

    private void actualizarRacha(boolean gano) {
        if (gano) racha++; else racha = 0;

        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this, "juego", null, 1);
        SQLiteDatabase bd = admin.getWritableDatabase();
        ContentValues registro = new ContentValues();
        registro.put("racha", racha);
        bd.update("puntaje", registro, "id=1", null);
        bd.close();
        tvRecord.setText("Racha actual: " + racha);
    }

    public void darPista(View v) {
        if (vidas > 2) {
            vidas -= 2;
            tvVidas.setText("Intentos restantes: " + vidas);
            for (int i = 0; i < 4; i++) {
                if (casillas[i].getText().toString().isEmpty()) {
                    casillas[i].setText(String.valueOf(palabraSecreta.charAt(i)));
                    casillas[i].setTextColor(Color.BLUE);
                    break;
                }
            }
        } else {
            Toast.makeText(this, "Necesitas al menos 3 vidas", Toast.LENGTH_SHORT).show();
        }
    }

    public void nuevoJuego(View v) {
        vidas = 5;
        tvVidas.setText("Intentos restantes: 5");
        seleccionarPalabraAleatoria();
        for (EditText et : casillas) {
            et.setText("");
            et.setBackgroundColor(Color.WHITE);
            et.setTextColor(Color.BLACK);
        }
        btnNuevoJuego.setVisibility(View.GONE);
        btnVerificar.setEnabled(true);
        casillas[0].requestFocus();
    }

    public void volverAlMenu(View v) {
        finish();
    }
}