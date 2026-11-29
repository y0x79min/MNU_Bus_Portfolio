package com.example.mnu_bus_user;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.concurrent.TimeUnit;

public class Map extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;
    public static double 위도;
    public static double 경도;

    public static String 날짜;
    public static String 노선번호;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map);

        Intent intent = getIntent();
        위도 = Double.parseDouble(intent.getStringExtra("위도"));
        경도 = Double.parseDouble(intent.getStringExtra("경도"));
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map2);
            mapFragment.getMapAsync(this);


        Button b = (Button) findViewById(R.id.button);
        b.setOnClickListener(new View.OnClickListener() {      //새로고침 버튼
            @Override
            public void onClick(View view) {
                finish();

                SocketThread thread = new SocketThread( "버스조회/#/"+날짜+"/"+노선번호); //서버에 정보전송
                thread.start();

                try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }//1초기다림 서버통신

                if(GPS_USER_Form.받은gps.split("/#/")[1].equals("1")){
                    Intent intent = new Intent(getApplicationContext(), Map.class);
                    intent.putExtra("위도",GPS_USER_Form.받은gps.split("/#/")[2]);
                    intent.putExtra("경도",GPS_USER_Form.받은gps.split("/#/")[3]);
                    startActivity(intent);
                }
                else{
                    Toast.makeText(getApplicationContext(), "버스가 운행중이 아닙니다!", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    @Override
    public void onMapReady(final GoogleMap googleMap) {

        mMap = googleMap;

        LatLng SEOUL = new LatLng(위도, 경도);

        MarkerOptions markerOptions = new MarkerOptions();         // 마커 생성
        markerOptions.position(SEOUL);
        markerOptions.title("버스");                         // 마커 제목
        markerOptions.snippet("목포대의 셔틀버스");         // 마커 설명
        mMap.addMarker(markerOptions);

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(SEOUL, 16));
    }
}