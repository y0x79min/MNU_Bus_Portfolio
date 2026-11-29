package com.example.mnu_bus_user;

import android.widget.Toast;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

class SocketThread extends Thread{

    static String serverIP;
    String host; // 서버 IP
    String data; // 전송 데이터

    String response; //서버 응답

    public SocketThread( String data){
        this.host = BuildConfig.BUS_SERVER_HOST;
        this.data = data;
    }

    @Override
    public void run() {

        try{
            int port = 5050; //포트 번호는 서버측과 똑같이
            Socket socket = new Socket(host, port); // 소켓 열어주기
            ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 참조
            outstream.writeObject(data); // 출력 스트림에 데이터 넣기
            outstream.flush(); // 출력

            ObjectInputStream instream = new ObjectInputStream(socket.getInputStream()); // 소켓의 입력 스트림 참조


            response = (String) instream.readObject(); // 응답 가져오기
            
            if(response.split("/#/")[0].equals("login"))   //응답헤더가 로그인이면
                Login_USER_Form.cheak=1;  //로그인시 서버응답 확인
            if(response.split("/#/")[0].equals("예약하기"))   //응답헤더가
                Reservation_User_Form.chaek_resvation = response.split("/#/")[1];  //로그인시 서버응답 확인
            if(response.split("/#/")[0].equals("예약확인"))   //응답헤더가
                Cheak_USER_Form.getRev = response;

            if(response.split("/#/")[0].equals("gps"))   //응답헤더가
                GPS_USER_Form.받은노선 = response;

            if(response.split("/#/")[0].equals("버스조회"))//응답헤더가
                GPS_USER_Form.받은gps = response;


            if(response.contains("체크")) Cheak_USER_Form.getBook = response;
            if(response.contains("get_List")) Reservation_User_Form.getList = response.split("/#/")[1];


            socket.close(); // 소켓 해제

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}