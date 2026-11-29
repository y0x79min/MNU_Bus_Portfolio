package com.example.mnu_bus_driver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Main_DRIVER_FOrm extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_driver_form);

        Button imageButton = (Button) findViewById(R.id.mnu_login);
        imageButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                    Intent intent = new Intent(getApplicationContext(), Login_DRIVER_Form.class);
                    startActivity(intent);

            }
        });

    }
}