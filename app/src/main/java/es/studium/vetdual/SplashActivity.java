package es.studium.vetdual;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private FrameLayout layoutBarraSplash;
    private ProgressBar progressSplash;
    private TextView tvPorcentajeSplash;
    private ImageView imgIconoCargaSplash;

    private static final int TIEMPO_SPLASH = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        layoutBarraSplash = findViewById(R.id.layoutBarraSplash);
        progressSplash = findViewById(R.id.progressSplash);
        tvPorcentajeSplash = findViewById(R.id.tvPorcentajeSplash);
        imgIconoCargaSplash = findViewById(R.id.imgIconoCargaSplash);

        layoutBarraSplash.post(new Runnable() {
            @Override
            public void run() {
                iniciarCarga();
            }
        });
    }

    private void iniciarCarga() {

        CountDownTimer temporizador = new CountDownTimer(TIEMPO_SPLASH, 25) {
            @Override
            public void onTick(long millisUntilFinished) {

                long tiempoPasado = TIEMPO_SPLASH - millisUntilFinished;
                int progreso = (int) ((tiempoPasado * 100) / TIEMPO_SPLASH);

                if (progreso < 0) {
                    progreso = 0;
                }

                if (progreso > 100) {
                    progreso = 100;
                }

                progressSplash.setProgress(progreso);
                tvPorcentajeSplash.setText(progreso + "%");

                moverIcono(progreso);
            }

            @Override
            public void onFinish() {

                progressSplash.setProgress(100);
                tvPorcentajeSplash.setText("100%");
                moverIcono(100);

                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        };

        temporizador.start();
    }

    private void moverIcono(int progreso) {

        int anchoContenedor = layoutBarraSplash.getWidth();
        int anchoIcono = imgIconoCargaSplash.getWidth();

        int recorridoMaximo = anchoContenedor - anchoIcono;

        if (recorridoMaximo < 0) {
            recorridoMaximo = 0;
        }

        float posicionX = (recorridoMaximo * progreso) / 100f;

        imgIconoCargaSplash.setTranslationX(posicionX);

        if (progreso % 10 < 5) {
            imgIconoCargaSplash.setTranslationY(0);
        } else {
            imgIconoCargaSplash.setTranslationY(-4);
        }

        imgIconoCargaSplash.setRotation(progreso * 3.6f);
    }
}