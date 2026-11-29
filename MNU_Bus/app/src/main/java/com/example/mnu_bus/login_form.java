package com.example.mnu_bus;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

public class login_form extends AppCompatActivity {
    EditText dataInput; //서버로 전송할 데이터 입력상자
    static int cheak = 0;
    String str;
    Button socketConnectBtn;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_form);

        dataInput = findViewById(R.id.input_id);
        socketConnectBtn = findViewById(R.id.login);

        socketConnectBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                str= dataInput.getText().toString().trim();
                SocketThread thread = new SocketThread( "Login/#/"+str);
                thread.start();
                try {TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }
                if(cheak == 1){
                    Intent intent = new Intent(getApplicationContext(), student_main.class);
                    intent.putExtra("userID",str);
                    startActivity(intent);
                    cheak = 0;
                }
                else{
                    AlertDialog.Builder builder = new AlertDialog.Builder(login_form.this);
                    builder.setTitle("서버와 연결 실패했습니다."); //AlertDialog의 제목 부분
                    builder.setMessage("서버 문제거나 휴대폰의 네트워크 상태일 수 있습니다"); //AlertDialog의 내용 부분
                    builder.setPositiveButton("확인",null);
                    builder.create().show(); //보이기
                }



            }
        });
    }


}
