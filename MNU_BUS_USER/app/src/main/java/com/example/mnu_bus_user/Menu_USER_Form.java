package com.example.mnu_bus_user;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.TimeUnit;

public class Menu_USER_Form extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu_user_form);

        TextView te = findViewById(R.id.WelcomeID);
        te.setText(Login_USER_Form.id+" 환영");
        Button b_book = (Button) findViewById(R.id.b_book);
        b_book.setOnClickListener(new View.OnClickListener() {      //예약버튼
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), Reservation_User_Form.class);
                startActivity(intent);
            }
        });

        Button c_book = findViewById(R.id.b_chaek);
        c_book.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), Cheak_USER_Form.class);
                startActivity(intent);
            }
        });

        Button gps = findViewById(R.id.gps_b);
        gps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), GPS_USER_Form.class);
                startActivity(intent);
            }
        });
    }
}
