package com.example.mnu_bus_user;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.mnu_bus_user.Reservation_User_Form;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class select_loc extends Activity {


    ListView locList;
    TextView txtText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.select_loc);


        //타이틀 설정 (출발지선택, 도착지선택)

        txtText = (TextView)findViewById(R.id.출발도착);

        Intent intent = getIntent();
        String type = intent.getStringExtra("tit");

        List<String> data2;
        if(intent.getIntExtra("dan",-1) == 0) {
            remove_list("등하교구분",type);
            data2 = serch_list("지역", 1);//등하교구분이 type 일때 지역 리스트를 보내줘 중복제거 해주고
            txtText.setText("지역선택");
        }
        else if(intent.getIntExtra("dan",-1) == 1) {
            remove_list("지역",type);
            data2 = serch_list("방향", 1);
            txtText.setText("방향선택");
        }
        else if(intent.getIntExtra("dan",-1) == 2) {
            remove_list("방향",type);
            List<String> re=new ArrayList<>();
            for(int i = 0; i< Reservation_User_Form.노선들.size(); i++) {
                HashMap<String, String> one = Reservation_User_Form.노선들.get(i);
                String oneS = "[출발시간: "+ one.get("출발시간")+"]\n"+one.get("노선");
                re.add(oneS);
            }
            data2 = re;
            txtText.setText("노선을 선택해주세요.");
        }
        else if(intent.getIntExtra("dan",-1) == 3) {

            String[] re = type.split("⇒");
            re[0] = re[0].split("]\n")[1];
            data2 =  Arrays.asList(re);
            txtText.setText("타거나 내릴곳을 정해주세요.");
        }

        else return;
        //내용 리스트 선택
        locList = (ListView)findViewById(R.id.locList);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,data2);
        locList.setAdapter(adapter);
        locList.setOnItemClickListener(

                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> a_parent, View a_view, int a_position, long a_id) {                  //진짜 리스트 선택
                        if(intent.getIntExtra("dan",-1) == 0) {
                            intent.putExtra("tit", data2.get(a_position));
                            intent.putExtra("dan", 1);
                            startActivityForResult(intent, 1);
                            finish();
                        }
                        else if(intent.getIntExtra("dan",-1) == 1) {
                            intent.putExtra("tit", data2.get(a_position));
                            intent.putExtra("dan", 2);
                            startActivityForResult(intent, 1);
                            finish();
                        }
                        else if(intent.getIntExtra("dan",-1) == 2) {  
                            intent.putExtra("tit", data2.get(a_position));
                            Reservation_User_Form.sel_route_num =  Reservation_User_Form.노선들.get(a_position).get("키");
                            intent.putExtra("dan", 3);
                            startActivityForResult(intent, 1);
                            finish();
                        }
                        else if(intent.getIntExtra("dan",-1) == 3) {
                            if(data2.get(a_position).equals("도림캠퍼스"))
                                return;
                            Reservation_User_Form.sel_route_loc =  data2.get(a_position);
                            ((Reservation_User_Form)Reservation_User_Form.MC).setLoc();
                            finish();
                        }
                    }
                }

        );
    }


    public List<String> serch_list(String c,int d){ //  c= 반환값   d= 1일때 중복제거
        List<String> re=new ArrayList<>();
        for(int i = 0; i<Reservation_User_Form.노선들.size();i++){
            HashMap<String,String> one = Reservation_User_Form.노선들.get(i);
            if(d==0){
                re.add(one.get(c));
            }
            else {
                if (!re.contains(one.get(c)))
                    re.add(one.get(c));
            }

        }
        return re;
    }

    public void remove_list(String a, String b){   // a구분  b구분의 내용   b 빼고 다 삭제
        for(int i = 0 ; i< Reservation_User_Form.노선들.size();i++){
            if(!Reservation_User_Form.노선들.get(i).get(a).equals(b)){
                Reservation_User_Form.노선들.remove(i);
                i--;
            }
        }
    }

}
