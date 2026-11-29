 package com.example.mnu_bus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import java.text.SimpleDateFormat;
import java.util.Date;


public class bus_book extends AppCompatActivity {
    public static Context MC;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bus_book);

        long now = System.currentTimeMillis();
        Date mDate = new Date(now);
        SimpleDateFormat simpleDate = new SimpleDateFormat("  yyyy.  MM.  dd.");
        String getTime = simpleDate.format(mDate);


        TextView dateT = findViewById(R.id.nowT);
        dateT.setText(getTime);

        MC=this;

        Button book = findViewById(R.id.BookOK);
        book.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                TextView t = findViewById(R.id.go_select);
                String go = t.getText().toString();



                String userID = getIntent().getStringExtra("userID");
                SocketThread thread = new SocketThread( "Book/#/"+userID+"/#/"+go+"/#/");
                thread.start();


                Intent intent = new Intent(getApplicationContext(), student_main.class);
                intent.putExtra("userID",userID);
                startActivity(intent);
            }
        });

    }

    public void showDatePicker(View view) {
        DialogFragment newFragment = new DatePickerFragment();
        newFragment.show(getSupportFragmentManager(),"datePicker");
    }

    public void showGoSelectLoc(View v){
        Intent intent = new Intent(this, select_loc.class);

        intent.putExtra("tit", "출발지 선택");
        startActivityForResult(intent, 1);


}

    public void showDesSelectLoc(View v){
        Intent intent = new Intent(this, select_loc.class);
        intent.putExtra("tit", "도착지 선택");
        startActivityForResult(intent, 1);

    }


    public void processDatePickerResult(int year, int month, int day){
        String month_string = Integer.toString(month+1);
        String day_string = Integer.toString(day);
        String year_string = Integer.toString(year);

        TextView dateT = findViewById(R.id.nowT);
        dateT.setText("  "+year_string+".  "+month_string+".  "+day_string+".");

    }

    public void setLoc(int goS, String des){
        TextView sel;
        if(goS ==1)
            sel = findViewById(R.id.go_select);
    }
}
