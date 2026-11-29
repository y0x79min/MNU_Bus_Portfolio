package com.example.mnu_bus_driver;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.TimeUnit;

public class Login_DRIVER_Form extends AppCompatActivity{
    static String id="";
    EditText dataInput; //데이터 입력상자
    Button socketConnectBtn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_driver_form);

        dataInput = findViewById(R.id.input_id);
        socketConnectBtn = findViewById(R.id.login);
        socketConnectBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                id= dataInput.getText().toString().trim();     //아이디 입력창

                Intent intent = new Intent(getApplicationContext(), Menu_DRIVER_Form.class);
                startActivity(intent);

            }
        });

    }
}
