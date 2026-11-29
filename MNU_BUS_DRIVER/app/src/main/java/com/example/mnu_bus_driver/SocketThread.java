package com.example.mnu_bus_driver;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

class SocketThread extends Thread{

    static String serverIP;
    String host; // 서버 IP
    String data; // 전송 데이터

    String response; //서버 응답

    public SocketThread(String data){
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
            
            if(response.split("/#/")[0].equals("busSet"))   //응답헤더가 로그인이면
                Menu_DRIVER_Form.cheak=response.split("/#/")[1];  //로그인시 서버응답 확인

            if(response.split("/#/")[0].equals("운행시작"))   //응답헤더가 로그인이면
                BusSet_DRIVER_Form.chaek_resvation=response.split("/#/")[1];  //로그인시 서버응답 확인

            if(response.split("/#/")[0].equals("운행중")) {   //응답헤더가 운행중
                Busing_DRIVER_Form.서버응답_시간 = response.split("/#/")[1];  //서버에서 받은 운행시간
                String 노선별예약 =  response.split("/#/")[2];
                노선별예약= 노선별예약.substring(1,노선별예약.length()-1);
                노선별예약= 노선별예약.replace(", ","\n\n");
                Busing_DRIVER_Form.서버응답_노선별예약 = 노선별예약;//서버에서 받은 노선별 예약수
                Busing_DRIVER_Form.서버응답_예약수= response.split("/#/")[3];  //서버에서 받은 예약수
            }
            if(response.contains("get_List")) BusSet_DRIVER_Form.getList = response.split("/#/")[1];


            socket.close(); // 소켓 해제

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}