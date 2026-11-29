package com.example.mnu_bus_user;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class GPS_USER_Form extends AppCompatActivity {

    public static String 받은노선="";
    public static String 받은gps="";
    public static int 작동중 = 1;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.gps_user_form);

        SocketThread thread = new SocketThread( "gps/#/"+Login_USER_Form.id);
        thread.start();
        try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }//1초기다림 서버통신
        받은노선=받은노선.replace("gps/#/","");   
        List<String> 정렬전예약 =new ArrayList<String>(Arrays.asList(받은노선.split("/#/")));        //값 :
        정렬전예약.remove("");  //공백값 제거
        Collections.sort(정렬전예약);

        List<String> list2 = new ArrayList<>();
        for(int i = 0; i< 정렬전예약.size(); i++){
            String 한줄 = 정렬전예약.get(i);    // = [날짜, 등교노선번호, 승차위치, 하교노선번호, 하차위치]
            한줄 = 한줄.substring(1,한줄.length()-1); // = 날짜, 등교노선번호, 승차위치, 하교노선번호, 하차위치


            String ttext = "\n["+ 한줄.split(", ")[0]+"]\n";   //날짜
            if(! 한줄.split(", ")[1].equals("-"))             // 등교가 - 가 아닐때 (예약이 있을때)
                ttext += "\n\t[등교 "+  한줄.split(", ")[1]+"번 노선]\n\t승차위치: " +  한줄.split(", ")[2] + "\n";


            if(! 한줄.split(", ")[3].equals("-"))     // 하교가 - 가 아닐때 (예약이 있을때)
                ttext += "\n\t[하교 "+  한줄.split(", ")[3]+"번 노선]\n\t승차위치: " + 한줄.split(", ")[4] + "\n";
            list2.add(ttext);
        }

        Collections.sort(list2);

        ArrayAdapter<String> adpater = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, list2);
        ListView cl = findViewById(R.id.route_list);
        cl.setAdapter(adpater);
        cl.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> a_parent, View a_view, int a_position, long a_id) {                  //진짜 리스트 선택

                        AlertDialog.Builder builder = new AlertDialog.Builder(GPS_USER_Form.this);
                        builder.setTitle("예약"); //AlertDialog의 제목 부분
                        builder.setMessage(list2.get(a_position)); //AlertDialog의 내용 부분
                        if(list2.get(a_position).contains("하교"))
                            builder.setPositiveButton("하교버스 조회",new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                            String get = 정렬전예약.get(a_position);          //선택한거 리스트
                                            get = get.substring(1,get.length()-1);          // [와 ] 제거
                                            String 날짜 = get.split(", ")[0];
                                            String 노선번호 = get.split(", ")[3];
                                            openMap(날짜 ,노선번호);

                                }
                            });
                        if(list2.get(a_position).contains("등교"))
                            builder.setNegativeButton("등교버스 조회",  new DialogInterface.OnClickListener() {
                                public void onClick(
                                        DialogInterface dialog, int id) {
                                            String get = 정렬전예약.get(a_position);          //선택한거 리스트
                                            get = get.substring(1,get.length()-1);          // [와 ] 제거
                                            String 날짜 = get.split(", ")[0];
                                            String 노선번호 = get.split(", ")[1];
                                    openMap(날짜 ,노선번호);
                                }
                            });
                        builder.setNeutralButton("확인", null);
                        builder.create().show(); //보이기
                    }
                }
        );




    }
    public void openMap(String 날짜,String 노선번호){

        SocketThread thread = new SocketThread( "버스조회/#/"+날짜+"/"+노선번호); //서버에 정보전송
        thread.start();

        try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }//1초기다림 서버통신

        if(받은gps.split("/#/")[1].equals("1")){
            Intent intent = new Intent(getApplicationContext(), Map.class);
            intent.putExtra("위도",받은gps.split("/#/")[2]);
            intent.putExtra("경도",받은gps.split("/#/")[3]);
            startActivity(intent);
            Map.날짜 = 날짜;
            Map.노선번호 = 노선번호;
        }
        else{
            Toast.makeText(getApplicationContext(), "버스가 운행중이 아닙니다!", Toast.LENGTH_SHORT).show();
        }

    }



}
