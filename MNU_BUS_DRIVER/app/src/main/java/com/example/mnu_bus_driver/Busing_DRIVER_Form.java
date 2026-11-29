package com.example.mnu_bus_driver;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.concurrent.TimeUnit;

public class Busing_DRIVER_Form extends AppCompatActivity {
    static int 운행종료 = 0;  //운행 종료 버튼을 누르면 1로 변경
    static int 운행중=0;  //초기값 0 오직 BusSet으로 운행시작 버튼 눌러야만 1으로
    static String id;
    static String 날짜노선;

    static String 서버응답_시간="";
    static String 서버응답_노선별예약="";
    static String 서버응답_예약수="";
    
    static double 경도=0;
    static double 위도=0;

    TextView tv; //서버응답_시간
    TextView tv_no; //서버응답_노선별예약
    TextView tv_num; //서버응답_예약수
    final Handler handler = new Handler()
    {
        public void handleMessage(Message msg)
        {
            tv.setText(서버응답_시간 + "초");
            tv_no.setText(서버응답_노선별예약);
            tv_num.setText("총 예약자: "+서버응답_예약수+"명");
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.busing_driver);
        id = Login_DRIVER_Form.id;
        tv =  (TextView)findViewById(R.id.timeSec);
        tv_no = (TextView)findViewById(R.id.노선별예약);
        tv_num = (TextView)findViewById(R.id.총예약);
        TextView 예약노선번호 = (TextView)findViewById(R.id.예약노선번호);
        예약노선번호.setText(날짜노선+"번 노선");
        final LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);        //gps

        if ( Build.VERSION.SDK_INT >= 23 && ContextCompat.checkSelfPermission( getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION ) != PackageManager.PERMISSION_GRANTED ) { ActivityCompat.requestPermissions( Busing_DRIVER_Form.this, new String[] { android.Manifest.permission.ACCESS_FINE_LOCATION }, 0 ); }

        if(운행중==1) {
                    Location location = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    // GPS 제공자의 정보가 바뀌면 콜백하도록 리스너 등록하기~!!!
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, // 등록할 위치제공자
                            100, // 통지사이의 최소 시간간격 (miliSecond)
                            1, // 통지사이의 최소 변경거리 (m)
                            mLocationListener);
                    lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, // 등록할 위치제공자
                            100, // 통지사이의 최소 시간간격 (miliSecond)
                            1, // 통지사이의 최소 변경거리 (m)
                            mLocationListener);
                }
                else{
                    lm.removeUpdates(mLocationListener);  //  GPS자원해제
                }





        Button bu = findViewById(R.id.button);
        bu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick (View v){
                운행종료=1;
            }
        });

        try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  } //1초

        Thread thread2 = new Thread(new Runnable() {        //위치와 현재 실행중임을 알림
            public void run() {
                while (운행중 >= 1) {  //서버에게 계속 운행상태를 알림    or  정보전달(위치)
                    if (운행종료 == 1) {

                        SocketThread thread = new SocketThread("운행중/#/" + 날짜노선 + "/#/0");  //0을 보냄으로 운행 종료를 알리고 버스객체 삭제
                        thread.start();
                        운행종료 = 0;
                        운행중 = 0;

                        Intent intent = new Intent(getApplicationContext(), Menu_DRIVER_Form.class);
                        startActivity(intent);

                        finish();
                        break;
                    } else { //운행중일때
                        SocketThread thread = new SocketThread("운행중/#/" + 날짜노선 + "/#/1/#/"+경도+"/#/"+위도);  //1을 보냄으로 운행중임을 알리고 현재위치를 보냄  뒤에 경도 위도도
                        thread.start();
                        try {
                            TimeUnit.SECONDS.sleep(1);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        } //1초마다
                        Message msg = handler.obtainMessage();
                        handler.sendMessage(msg);

                    }
                }
            }
        });

        if(운행중 ==1) {
            운행중++;   //운행중을 2로만들어 나갔다 들어와도 실행 안되게
            thread2.start();        //운행중 시작
        }




    }// 온크리 끝

    public final LocationListener mLocationListener = new LocationListener() {
        public void onLocationChanged(Location location) {
            //여기서 위치값이 갱신되면 이벤트가 발생한다.
            //값은 Location 형태로 리턴되며 좌표 출력 방법은 다음과 같다.

            경도 = location.getLongitude(); //경도
            위도 = location.getLatitude();   //위도
            //Gps 위치제공자에 의한 위치변화. 오차범위가 좁다.
            //Network 위치제공자에 의한 위치변화
            //Network 위치는 Gps에 비해 정확도가 많이 떨어진다.
        }
        public void onProviderDisabled(String provider) {
        }

        public void onProviderEnabled(String provider) {
        }

        public void onStatusChanged(String provider, int status, Bundle extras) {
        }
    };

    @Override
    public void onBackPressed() { //뒤로가기 막기
        //super.onBackPressed();
    }
}