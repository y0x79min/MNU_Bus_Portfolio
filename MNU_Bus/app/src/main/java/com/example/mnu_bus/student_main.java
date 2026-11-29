package com.example.mnu_bus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.TimeUnit;

public class student_main extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        String[] Bd = getIntent().getStringArrayExtra("bookData");
        String userID = getIntent().getStringExtra("userID");

        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_main);

        TextView te = findViewById(R.id.WelcomeID);
        te.setText(userID+" 환영");
        Button b_book = (Button) findViewById(R.id.b_book);
        b_book.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), bus_book.class);
                intent.putExtra("userID",userID);
                startActivity(intent);
            }
        });

        Button c_book = findViewById(R.id.b_chaek);
        c_book.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SocketThread thread = new SocketThread( "Cheak/#/"+userID);
                thread.start();
                try {TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }

                Intent intent = new Intent(getApplicationContext(), cheak_book.class);
                intent.putExtra("userID",userID);
                startActivity(intent);
            }
        });

    }
}
