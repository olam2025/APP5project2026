package UPsay.decouverteAndroid;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;

public class MonView extends View {

    private final Paint p = new Paint();
    private float xText, yText;
    private float textSize = 50f;
    private boolean growing = true;

    private float x1, y1;
    private String directionText = "";

    private int pencheX = 0, pencheY = 0;

    public MonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setXYText(540, 1000);

        Handler timerHandler = new Handler(Looper.getMainLooper());
        Runnable updateTimerThread = new Runnable() {
            @Override
            public void run() {
                // Animation : faire varier la taille du texte périodiquement
                if (growing) {
                    textSize += 2f;
                    if (textSize >= 120f) growing = false;
                } else {
                    textSize -= 2f;
                    if (textSize <= 50f) growing = true;
                }

                timerHandler.postDelayed(this, 100);
                invalidate(); // Rappel de onDraw pour redessiner
            }
        };
        timerHandler.postDelayed(updateTimerThread, 10);

        // Gestion du clic (déplacement instantané du texte) et du swipe Pacman
        setOnTouchListener((v, event) -> {
            float dx, dy;
            float x2, y2;
            String direction;

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    x1 = event.getX();
                    y1 = event.getY();
                    Log.i("pacman", "appuyé");
                    break;

                case MotionEvent.ACTION_UP:
                    x2 = event.getX();
                    y2 = event.getY();
                    dx = x2 - x1;
                    dy = y2 - y1;

                    // Si c'est un swipe (mouvement > 50 pixels)
                    if (Math.abs(dx) > 50 || Math.abs(dy) > 50) {
                        if (Math.abs(dx) > Math.abs(dy)) {
                            if (dx > 0) {
                                direction = "right";
                            } else {
                                direction = "left";
                            }
                        } else {
                            if (dy > 0) {
                                direction = "down";
                            } else {
                                direction = "up";
                            }
                        }

                        directionText = direction;
                        Log.i("pacman", "laché " + direction);
                        Log.i("pacman", "dx = " + dx + "; dy = " + dy);
                    } else {
                        // Clic simple : déplacer le texte vert aux coordonnées exactes du clic instantanément
                        xText = x2;
                        yText = y2;
                        directionText = "";
                    }
                    v.performClick();
                    break;
            }

            invalidate();
            return true;
        });

        // Étape 6 : Accéléromètre
        // - Rotation sur l'axe Y (gauche/droite, rawX) -> déplacement horizontal (xText)
        // - Rotation sur l'axe X (haut/bas, rawY) -> déplacement vertical (yText)
        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer != null) {
                SensorEventListener sensorEventListener = new SensorEventListener() {
                    @Override
                    public void onSensorChanged(SensorEvent event) {
                        float rawX = event.values[0];
                        float rawY = event.values[1];

                        pencheX = (int) rawX;
                        pencheY = (int) rawY;

                        // Zone morte à plat (< 0.5 m/s²)
                        float tiltX = (Math.abs(rawX) < 0.5f) ? 0f : rawX;
                        float tiltY = (Math.abs(rawY) < 0.5f) ? 0f : rawY;

                        // Rotation axe Y (tiltX/rawX) -> mouvement horizontal xText
                        // Rotation axe X (tiltY/rawY) -> mouvement vertical yText
                        xText += -tiltX * 2.0f;
                        yText += tiltY * 2.0f;

                        int w = getWidth();
                        int h = getHeight();
                        if (w > 0 && h > 0) {
                            xText = Math.max(150f, Math.min(w - 150f, xText));
                            yText = Math.max(150f, Math.min(h - 150f, yText));
                        }

                        invalidate();
                    }

                    @Override
                    public void onAccuracyChanged(Sensor sensor, int accuracy) {
                    }
                };
                sensorManager.registerListener(sensorEventListener, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            }
        }
    }

    public void setXYText(float x, float y) {
        this.xText = x;
        this.yText = y;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        /* Définir la couleur de l'objet de dessin */
        p.setColor(Color.BLACK);

        /* Définir son style en remplissage */
        p.setStyle(Paint.Style.FILL);

        /* Dessiner un rectangle qui occupe la totalité du View */
        canvas.drawRect(0, 0, getWidth(), getHeight(), p);

        /* Dessiner l'emoji robot 🤖 (Question 12) */
        p.setTextSize(120);
        p.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("🤖", getWidth() / 2f, 220f, p);

        /* Définir une autre couleur pour dessiner un texte */
        p.setColor(Color.GREEN);

        /* Définir la taille animée du texte */
        p.setTextSize(textSize);

        /* Définir le centre du texte comme étant son origine */
        p.setTextAlign(Paint.Align.CENTER);

        /* Dessiner le texte en positionnant son origine aux coordonnées xText, yText */
        String texte = "Bonjour MONDE";
        canvas.drawText(texte, xText, yText, p);

        /* Afficher la direction détectée le cas échéant */
        if (!directionText.isEmpty()) {
            p.setColor(Color.YELLOW);
            p.setTextSize(60);
            canvas.drawText("Direction : " + directionText, getWidth() / 2f, getHeight() - 100f, p);
        }

        /* Afficher les valeurs de l'accéléromètre */
        p.setColor(Color.CYAN);
        p.setTextSize(40);
        canvas.drawText("Accéléromètre : X=" + pencheX + ", Y=" + pencheY, getWidth() / 2f, 100f, p);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
