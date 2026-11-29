package com.example.mnu_bus;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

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
        String data = intent.getStringExtra("tit");
        txtText.setText(data);

          //내용 리스트
        locList = (ListView)findViewById(R.id.locList);
        List<String> data2 = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,data2);
        locList.setAdapter(adapter);

        if(data.equals("출발지 선택")) {
            for (int i = 1; i <= 20; i++) {
                data2.add("출발지" + i);

            }
        }
        else {
            for (int i = 1; i <= 20; i++) {
                data2.add("도착지" + i);

            }
        }

        locList.setOnItemClickListener(

                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> a_parent, View a_view, int a_position, long a_id) {
                        if(data.equals("출발지 선택")) { ((bus_book)bus_book.MC).setLoc(1,data2.get(a_position));}
                        else { ((bus_book)bus_book.MC).setLoc(2,data2.get(a_position));}
                        finish();
                    }
                }

        );
    }

    //확인 버튼 클릭
    public void mOnClose(View v){
        //데이터 전달하기
        //Intent intent = new Intent();
        //intent.putExtra("result", "Close Popup");
       // setResult(RESULT_OK, intent);

        //액티비티(팝업) 닫기
        finish();
    }



}
