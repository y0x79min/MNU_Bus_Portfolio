package com.example.mnu_bus_user;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.TimeUnit;

public class Login_USER_Form extends AppCompatActivity {

    EditText dataInput; //서버로 전송할 데이터 입력상자
    static int cheak = 0;
    static String id;
    Button socketConnectBtn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_user_form);

        dataInput = findViewById(R.id.input_id);
        socketConnectBtn = findViewById(R.id.login);

        socketConnectBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                id= dataInput.getText().toString().trim();     //아이디 입력창
                SocketThread thread = new SocketThread( "Login/#/"+id); //  Login/#/+id 정보를 담은 소켓생성
                thread.start();                                              //   소켓 실행
                try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }
                if(cheak == 1){                 //서버에서 응답 받았을때

                    Intent intent = new Intent(getApplicationContext(), Menu_USER_Form.class);
                    startActivity(intent);
                    cheak = 0;
                }
                else{
                    AlertDialog.Builder builder = new AlertDialog.Builder(Login_USER_Form.this);
                    builder.setTitle("서버와 연결 실패했습니다."); //AlertDialog의 제목 부분
                    builder.setMessage("서버 문제거나 휴대폰의 네트워크 상태일 수 있습니다"); //AlertDialog의 내용 부분
                    builder.setPositiveButton("확인",null);
                    builder.create().show(); //보이기
                }



            }
        });

    }
}
