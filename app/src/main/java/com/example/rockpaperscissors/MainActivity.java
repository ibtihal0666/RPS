 package com.example.rockpaperscissors;


 import android.os.Bundle;
 import android.os.CountDownTimer;
 import android.os.Handler;
 import android.os.Looper;
 import android.os.SystemClock;
 import android.view.View;
 import android.widget.Button;
 import android.widget.ImageView;
 import android.widget.TextView;

 import androidx.appcompat.app.AppCompatActivity;

 import java.util.Random;

 public class MainActivity extends AppCompatActivity {

     private static final long SPIN_MS = 900;   // how long the images keep changing
     private static final long STEP_MS = 90;    // speed of changing

     // 0 = rock, 1 = paper, 2 = scissors
     private final int[] images = {R.drawable.rock, R.drawable.paper, R.drawable.scissors};
     private final Random random = new Random();
     private final Handler handler = new Handler(Looper.getMainLooper());

     private Button btn1, btn2;
     private ImageView img1, img2;
     private TextView tvResult, tvTimer;

     private int choice1 = -1, choice2 = -1;
     private CountDownTimer timer;

     @Override
     protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
         setContentView(R.layout.activity_main);

         btn1 = findViewById(R.id.btn1);
         btn2 = findViewById(R.id.btn2);
         img1 = findViewById(R.id.img1);
         img2 = findViewById(R.id.img2);
         tvResult = findViewById(R.id.tvResult);
         tvTimer = findViewById(R.id.tvTimer);

         showRandomImages();

         btn1.setOnClickListener(v -> choose(1, btn1, img1));
         btn2.setOnClickListener(v -> choose(2, btn2, img2));
     }

     // Images keep changing, then settle on the final choice
     private void choose(int player, Button btn, ImageView img) {
         btn.setEnabled(false);
         final long end = SystemClock.uptimeMillis() + SPIN_MS;

         handler.post(new Runnable() {
             @Override
             public void run() {
                 if (SystemClock.uptimeMillis() < end) {
                     img.setImageResource(images[random.nextInt(3)]);
                     handler.postDelayed(this, STEP_MS);
                 } else {
                     int c = random.nextInt(3);
                     img.setImageResource(images[c]);
                     if (player == 1) choice1 = c;
                     else choice2 = c;
                     checkResult();
                 }
             }
         });
     }

     // Random picture shown at the start of every game
     private void showRandomImages() {
         img1.setImageResource(images[random.nextInt(3)]);
         img2.setImageResource(images[random.nextInt(3)]);
     }

     private void checkResult() {
         if (choice1 == -1 || choice2 == -1) return;

         String message;
         if (choice1 == choice2) {
             message = "Draw!";
         } else if ((choice1 - choice2 + 3) % 3 == 1) {
             message = "Player 1 wins!";
         } else {
             message = "Player 2 wins!";
         }

         tvResult.setText(message);
         tvResult.setVisibility(View.VISIBLE);
         startCountdown();
     }

     private void startCountdown() {
         timer = new CountDownTimer(10000, 1000) {
             @Override
             public void onTick(long ms) {
                 tvTimer.setText("New game starts after " + ((ms + 500) / 1000));
             }

             @Override
             public void onFinish() {
                 resetGame();
             }
         }.start();
     }

     private void resetGame() {
         choice1 = -1;
         choice2 = -1;
         btn1.setEnabled(true);
         btn2.setEnabled(true);
         tvResult.setVisibility(View.INVISIBLE);
         tvTimer.setText("");
         showRandomImages();
     }

     @Override
     protected void onDestroy() {
         super.onDestroy();
         handler.removeCallbacksAndMessages(null);
         if (timer != null) timer.cancel();
     }
 }