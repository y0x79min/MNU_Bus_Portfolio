package com.example.mnu_bus_driver;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.concurrent.TimeUnit;

public class Menu_DRIVER_Form extends AppCompatActivity {
    String id = Login_DRIVER_Form.id;
    static String cheak = "";
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu_driver_form);

        TextView te = findViewById(R.id.WelcomeID);
        te.setText(id+" 환영");
        Button b_book = (Button) findViewById(R.id.b_book);
        b_book.setOnClickListener(new View.OnClickListener() {      //운행관리
            @Override
            public void onClick(View view) {
                SocketThread thread = new SocketThread( "busSet/#/"+id);    //현재 아이디로 운행중인 버스가 있으면 1, 없으면 0 반환(서버에서)
                thread.start();
                try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }
                if(cheak.equals("0")) {
                    Intent intent = new Intent(getApplicationContext(), BusSet_DRIVER_Form.class);
                    startActivity(intent);
                }
                else if (cheak.equals("1")){
                    Intent intent = new Intent(getApplicationContext(), Busing_DRIVER_Form.class);
                    startActivity(intent);
                }
            }
        });

    }
}
