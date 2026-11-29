package com.example.mnu_bus_driver;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BusSet_DRIVER_Form extends AppCompatActivity {
    String id;      //내아이디
    static String chaek_type = "";         //등교 하교 체크 저장;
    static String sel_route_num = "";         //선택한 노선 번호;
    static String chaek_resvation = "";         //운행버튼시 서버의 응답 1= 응답완료 0= 이미 누가 운행중
    public static Context MC;

    static String getList ="";
    static List<HashMap<String,String>> 노선들;

    String def2 = "노선을 선택하세요.";
    static List<HashMap<String,String>> List_Book =new ArrayList<>();       //데이터베이스에서 받은 모든 노선 정보

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        id = Login_DRIVER_Form.id;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.busset_driver_form);
        MC=this;

        if ( Build.VERSION.SDK_INT >= 23 && ContextCompat.checkSelfPermission( getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION ) != PackageManager.PERMISSION_GRANTED ) {
            ActivityCompat.requestPermissions( BusSet_DRIVER_Form.this, new String[] { android.Manifest.permission.ACCESS_FINE_LOCATION }, 0 );
        }

        chaek_resvation = "";       //우선 초기화
        chaek_type = "";
        //날짜 선택한것을 저장
        long now = System.currentTimeMillis();
        Date mDate = new Date(now);
        SimpleDateFormat simpleDate = new SimpleDateFormat("  yyyy.  MM.  dd.");
        String getTime = simpleDate.format(mDate);

        TextView dateT = findViewById(R.id.nowT);  //날짜
        dateT.setText(getTime);                    //날짜를 지금날짜로 설정

        //등교 하교 버튼 체크시 이벤트
        RadioGroup sel_go = findViewById(R.id.radioG);      //라디오버튼
        sel_go.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {

                TextView go = (TextView) findViewById(R.id.go_select);
                if(checkedId == R.id.등교)
                {
                    chaek_type = "등교";
                    go.setText(def2);
                }else if(checkedId == R.id.하교) {
                    chaek_type = "하교";
                    go.setText(def2);
                }
            }
        });

        //노선 선택 클릭 이벤트
        TextView route = (TextView) findViewById(R.id.go_select);
        route.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(chaek_type!="") {
                    get_List();
                    TextView dateT = findViewById(R.id.nowT);
                    TextView go = (TextView) findViewById(R.id.go_select);

                    //재선택시 초기화(오류방지)
                    go.setText(def2);
                    sel_route_num = "";         //선택한 노선 번호;\

                    openPop(v);
                }
            }
        });

        Button book = findViewById(R.id.BookOK);                 //예약버튼
        book.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {                                          //예약버튼 클릭
                if(chaek_resvation.equals("-1")) return;  //버튼 중복클릭 방지
                chaek_resvation = "-1";

                TextView t = findViewById(R.id.go_select);
                String go2 = t.getText().toString();
                if(go2.contains("선택하세요")) return;   //노선 선택 안 하면 리턴

                if(sel_route_num==null){
                    t.setText("다시 선택해주세요.");
                    return;
                }

                SocketThread thread = new SocketThread( "운행시작/#/"+id+"/#/"+dateT.getText().toString()+"/#/"+sel_route_num);
                thread.start();

                try {   TimeUnit.SECONDS.sleep(1);} catch (InterruptedException e) {e.printStackTrace();  }
                if(chaek_resvation.equals("0")){
                    t.setText("이미 누군가가 운행중인 노선입니다.");
                    return;
                }

                else if(chaek_resvation.equals("1")){       //운행시작~
                    Toast.makeText(getApplicationContext(), "운행시작!", Toast.LENGTH_SHORT).show();
                    Busing_DRIVER_Form.운행중 = 1;
                    Busing_DRIVER_Form.날짜노선 = dateT.getText().toString()+"/"+sel_route_num;
                    Intent intent = new Intent(getApplicationContext(), Busing_DRIVER_Form.class);
                    startActivity(intent);
                    finish();
                }
            }
        });


    }

    public void openPop(View v){
        Intent intent = new Intent(this, select_loc_driver.class);

        intent.putExtra("tit", chaek_type);
        intent.putExtra("dan", 0);
        startActivityForResult(intent, 1);
    }

    public void setLoc(){
        TextView go = (TextView) findViewById(R.id.go_select);
        go.setText(sel_route_num+"번 노선");
    }
    public void get_List(){

        SocketThread thread = new SocketThread( "get_List/#/");
        thread.start();
        while(getList==""){ }      //응답 받을때까지 기다림

        //받았으면
        //getList = [{가=1, 다=3, 나=2}, {가2=12, 다2=32, 나2=22}]
        getList= getList.substring(1,getList.length()-1); //앞 뒤 [ ]제거  {가=1, 다=3, 나=2}, {가2=12, 다2=32, 나2=22}
        getList= getList.substring(0,getList.length()-1); // 뒤 }제거     {가=1, 다=3, 나=2}, {가2=12, 다2=32, 나2=22

        List<HashMap<String,String>> 모두 = new ArrayList<HashMap<String, String>>();
        for(int i = 0; i< getList.split("\\}, ").length ; i++){
            String 한줄 = getList.split("\\}, ")[i]; //{가=1, 다=3, 나=2
            한줄= 한줄.substring(1); //가=1, 다=3, 나=2

            HashMap<String,String> 해시 = new HashMap<String,String>();

            for(int j=0;j< 한줄.split(", ").length;j++)
                해시.put(한줄.split(", ")[j].split("=")[0] , 한줄.split(", ")[j].split("=")[1]);
            모두.add(해시);
        }
        노선들 = 모두;

    }

}
