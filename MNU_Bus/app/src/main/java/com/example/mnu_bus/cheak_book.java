package com.example.mnu_bus;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class cheak_book extends AppCompatActivity {

    public static String getBook="예약:없음";
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cheak_book);

        String userID = getIntent().getStringExtra("userID");

        TextView c = findViewById(R.id.context);
        c.setText(getBook.split("벌점:")[1]+"점");

    }
}
