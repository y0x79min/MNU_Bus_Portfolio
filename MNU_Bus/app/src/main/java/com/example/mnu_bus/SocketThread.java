package com.example.mnu_bus;


import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

class SocketThread extends Thread{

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
            if(response.equals("hi")) login_form.cheak = 1;
            else cheak_book.getBook = response;

            socket.close(); // 소켓 해제

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}