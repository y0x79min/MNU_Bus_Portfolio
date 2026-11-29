package server.bus.mnu;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Scanner;

public class Server {   
		static Connection con = null; // 데이터 베이스와 연결을 위한 객체 
		static PreparedStatement pstmt = null; // SQL 문을 데이터베이스에 보내기위한 객체
		static Statement stmt = null;
		static ResultSet rs = null;
		static Connect_DB dbcon;
		

		static HashMap<String, User> 유저들 = new HashMap<String, User>();	//키: 아이디		//서버 열떄 데이터베이스에서 받음
		static HashMap<String, Bus> 버스들 = new HashMap<String, Bus>();	//키: 버스기사 아이디		//데이터베이스에서 받지 않고 버스운행을 시작할때 객체생성
		static HashMap<Integer, Route> 노선들 = new HashMap<Integer, Route>();	//키: 노선번호		//서버 열떄 데이터베이스에서 받음
		static HashMap<String, R_Route> 예약노선들 = new HashMap<String, R_Route>();	//키: 날짜/노선번호		//서버 열떄 데이터베이스에서 받음
		
	    public static void main(String[] args) throws IOException{
	    	Scanner scanner = new Scanner(System.in);
	    	
	        int portNumber = 5050;

	        try {
	            System.out.println("서버를 시작합니다...");
	            @SuppressWarnings("resource")
				ServerSocket serverSocket = new ServerSocket(portNumber); //포트번호로 서버열기
	            
	            System.out.print("데이터베이스 ID : ");
	            String DB_ID = scanner.next();
	            System.out.print("데이터베이스 PW : ");
	            String DB_PW = scanner.next();
	            
	            Connect_DB.DB_ID= DB_ID;
	            Connect_DB.DB_PW= DB_PW;
	            
	            dbcon = new Connect_DB();
	            con = dbcon.con;
	            System.out.println("서버를 구동완료.\n\n");

	            System.out.println("DB데이터를 불러옵니다...");
	            get_UserDB();
	            get_RouteDB();
	            get_R_RouteDB();
	            System.out.println("DB데이터를 로드완료.");
	            
	            
	            System.out.println(" 요청 대기중    포트: " + portNumber  );
	            while(true) {								//클라이언트대기
	            	
	                Socket socket = serverSocket.accept(); //클라이언트가 접근대기
	                InetAddress clientHost = socket.getLocalAddress();	//클라이언트 아이피
	                int clientPort = socket.getPort();					//클라이언트 포트
	                
	                System.out.println("\n\n클라이언트 연결됨. 호스트 : " + clientHost + ", 포트 : " + clientPort);

	                ObjectInputStream instream = new ObjectInputStream(socket.getInputStream()); //클라이언트가 보낸 정보
	                Object obj = instream.readObject();											 // 정보를 가져옴
	                System.out.println("클라이언트로부터 받은 데이터 : " + obj.toString()); 			// 가져온 객체 출력

	                String[] data = obj.toString().split("/#/");
	                
	                //스트림 받는 부분 ###############################################################################################################3
	                if(data[0].equals("Login")) login(data, socket);
	                else if(data[0].equals("예약추가")) add_reserv(data,socket);
	                else if(data[0].equals("get_List")) serch_route(socket);
	                else if(data[0].equals("예약확인")) 예약확인(data,socket);
	                else if(data[0].equals("예약취소")) sub_reserv(data,socket);
	                
	                else if(data[0].equals("busSet")) busSet(data,socket);	//버스기사가 운행창 들어간거
	                else if(data[0].equals("운행시작")) 운행시작(data,socket);	//버스기사가 운행시작 누른거
	                else if(data[0].equals("운행중")) 운행중(data,socket);	//버스기사가 운행중일때 실행
	                else if(data[0].equals("gps")) gps(data,socket);	//실시간버스위치 확인(실상 기능은 예약확인과 같음)
	                
	                else if(data[0].equals("버스조회")) 버스조회(data,socket);	//버스위치 조회할때 실행
	                //스트림 받는 부분 ##########################################################################################################3
	                
	                socket.close(); //소켓 해제
	            }
	        }catch(Exception e) {
	            e.printStackTrace();
	        }
	   }
	   public static void get_UserDB() throws SQLException {
		 //모든유저 데이터 저장
		   System.out.println("유저DB ==> 유저 해시맵");
		   String sql = "SELECT * FROM user";		//모든 유저 가져오는 구문
		   pstmt = con.prepareStatement(sql);		//실행
		   rs = pstmt.executeQuery();				//실행결과
		   
		   while(rs.next()) {						//실행결과가 있을때 까지
			   User u = new User(rs.getString(1),rs.getInt(2),rs.getString(3));			//유저객체 생성(이름, 벌점, 노선목록)
			   유저들.put(rs.getString(1),u);
		   }
	   }
	   public static void get_RouteDB() throws SQLException {
		   System.out.println("노선DB ==> 노선 해시맵");
		   String sql = "SELECT * FROM routes";		//모든 노선 가져오는 구문
		   pstmt = con.prepareStatement(sql);		//실행
		   rs = pstmt.executeQuery();				//실행결과
		   
		   while(rs.next()) {						//실행결과가 있을때 까지
			   Route r = new Route(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7));//노선객체 생성
			   노선들.put(rs.getInt(1),r);
		   }
		   
	   }
	   public static void get_R_RouteDB() throws SQLException {
		   System.out.println("예약된 노선DB ==> 예약된 노선 해시맵");
		   String sql = "SELECT * FROM reserved";		//모든 예약내역 가져오는 구문
		   pstmt = con.prepareStatement(sql);		//실행
		   rs = pstmt.executeQuery();				//실행결과
		   
		   while(rs.next()) {						//실행결과가 있을때 까지
			   R_Route r = new R_Route(rs.getString(1),rs.getString(2));//노선객체 생성 (날짜/노선번호, 승하차)
			   예약노선들.put(rs.getString(1),r);
		   }
	   }
	  
	   public static void save_UserDB() throws SQLException {
		   
		   for(Entry<String, User> entry : 유저들.entrySet()) {
			   String sql = "UPDATE user SET demerit = ? , route = ? WHERE id = ?";
			   con = dbcon.con;
			   pstmt = con.prepareStatement(sql);
			   
			   User u = entry.getValue();
			   
			   String id = u.아이디;
			   int 벌점 = u.벌점;
			   String 모든예약 ="";
			   
			   for(Entry<String, String[]> entry2 : u.예약.entrySet()) 		// 키: 날짜 |  값:  [0]:날짜(키), [1]:등교노선, [2]:승차지역, [4]: 하교노선, [5]:하차지역
				   모든예약+=Arrays.toString(entry2.getValue())+"/#/"; 	// [날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/[날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/.../#/.../#/
			   
			   pstmt.setInt(1, 벌점 );
			   pstmt.setString(2, 모든예약);
			   pstmt.setString(3, id);
			   rs = pstmt.executeQuery();
		   }
	   }
	   public static void save_R_RouteDB() throws SQLException {
		   for(Entry<String, R_Route> entry : 예약노선들.entrySet()) {
			   String 예약수해시맵 =entry.getValue().승하차예약수.toString();
			   
			   String sql = "INSERT INTO reserved(날짜노선, 승하차) VALUES('"+entry.getKey()+"', '"+예약수해시맵+"') ON DUPLICATE KEY UPDATE 승하차 = '"+예약수해시맵+"';";
			   con = dbcon.con;
			   pstmt = con.prepareStatement(sql);
			   rs = pstmt.executeQuery();
		   }
	   }
	   
	   public static void add_reserv(String[] data,Socket socket) throws IOException, SQLException { //data[1]:아이디 [2]:날짜 [3]:등하교 [4]:노선번호 [5]:승하차 위치
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   //User에 추가부분
		   User u =  유저들.get(data[1]); //예약한 유저데이터의 객체
		   String[] 예약한줄; //받은 날짜로 유저예약된 날짜를 찾아옴;[0];날짜 [1]:등교노선, [2]:승차지역, [3]: 하교노선, [4]:하차지역
		   if(u.예약.get(data[2]) == null ) {		//유저에 예약정보가 없으면 초기화
			   예약한줄 = new String[5];
			   예약한줄[0] = data[2]; 예약한줄[1] = "-"; 예약한줄[2] = "-";예약한줄[3] = "-";예약한줄[4] = "-";
		   }
		   else { 									//있으면 일단 받아와
			   예약한줄 = u.예약.get(data[2]);
		   }
		   예약한줄[0] = data[2]; //날짜 추가
		   
		   int tt = 1;
		   if(data[3].equals("하교")) tt = 3; 
		   if(!예약한줄[tt].equals("-")) { outstream.writeObject("예약하기/#/0"); outstream.flush(); return; }	//이미 예약있을때 오류 
		   
		   예약한줄[tt]   = data[4];			//없으면 등록
		   예약한줄[tt+1] = data[5];

		   u.예약.put(data[2], 예약한줄);	//user에 저장
		   유저들.put(data[1], u);  //서버 유저변수에 저장
		   
		   //R_Route에 추가부분
		   R_Route rr = 예약노선들.get(data[2]+"/"+data[4]);	// 날짜/노선번호 의 키값을 가진 예약노선 소환
		   
		   if(rr == null) {		//없으면
			   R_Route new_rr = new R_Route(data[2]+"/"+data[4],  "{"+data[5]+"=1}");	//새로만들고
			   예약노선들.put(data[2]+"/"+data[4],new_rr);		//넣어
			   outstream.writeObject("예약하기/#/1"); outstream.flush(); 		//예약 성공했다고 전함
			   save_UserDB();save_R_RouteDB();
			   return;
		   }
		   
		  
		   int 위치예약수 = rr.승하차예약수.get(data[5]);			//승하차 지역의 예약수를 얻고
		   rr.승하차예약수.put(data[5], 위치예약수+1);			//1 플러스하고 넣음
		   
		   예약노선들.put(data[2]+"/"+data[4], rr);			//서버 변수에 저장
		   outstream.writeObject("예약하기/#/1"); outstream.flush(); 		//예약 성공했다고 전함
		   save_UserDB();save_R_RouteDB();   //몇분마다 저장으로 해야하는데 테스트로 우선 함
	   }

	   public static void sub_reserv(String[] data,Socket socket) throws SQLException, IOException {  //data[1]:아이디 [2]:날짜 [3]:등하교 [4]: 노선번호 [5]:승하차 위치
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   //유저 예약정보에서 삭제
		   User u = 유저들.get(data[1]);       	
		   String[] 예약 = u.예약.get(data[2]);  //[0]:날짜(키), [1]:등교노선, [2]:승차지역, [3]: 하교노선, [4]:하차지역
		   int num = 1;
		   if(data[3].equals("하교")) num = 3;
		   
		   예약[num]="-";
		   예약[num+1]="-";			//없는 데이터는 -로 저장
		   
		   int c=0;							// -가 아닌게 몇개인지 테스트
		   for(int i = 1; i<=4;i++) 
			   if(!예약[i].equals("-")) 
				   c++;	//만약 모두 - 이면 예약이 없는거니까 
		   
		   if(c==0) 
			   u.예약.remove(data[2]);    //삭제
		   else 							//아니면 -로 바꾼 데이터를 다시 저장
			   u.예약.put(data[2], 예약);
		   
		   //노선 예약수 줄이기
		   R_Route rr = 예약노선들.get(data[2]+"/"+data[4]);
		   int 승하차예약수 = rr.승하차예약수.get(data[5]);
		   승하차예약수-= 1; //예약 취소했으니 하나 빼고
		   rr.승하차예약수.put(data[5], 승하차예약수); //1을뺀 값을 다시 저장

		   outstream.writeObject("예약취소/#/1"); outstream.flush(); 		//예약 취소했다고 전함

		   save_UserDB();save_R_RouteDB();   //몇분마다 저장으로 해야하는데 테스트로 우선 함
	   }
	   
	   public static void login(String[] data,Socket socket) throws IOException {		//아이디 없으면 만들기
		   try {
			   
			   if(유저들.get(data[1]) == null) {   //data[1] == 아이디
				   System.out.println("신규아이디: "+data[1]);
				   con =dbcon.con;
				   String sql = "INSERT INTO user ( id , demerit ) VALUES  ('"+data[1]+"',0);";		//데베에 생성
				   stmt = con.createStatement();
				   stmt.executeQuery(sql);
				   User u = new User(data[1]); //새로 생성
				   유저들.put(data[1], u);  //서버에 등록
			   }
               
			   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
               outstream.writeObject("login/#/");	//로그인 응답
               outstream.flush(); // 출력
			   System.out.println(" 로그인 허가여부 전송완료 ");
			   
		   } catch (SQLException e) {e.printStackTrace();}
	   }
	   
	   public static void serch_route(Socket socket) throws IOException {
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   
		   List<String> 모든노선 = new ArrayList< String>();
		   
		   for(Entry<Integer, Route> entry : 노선들.entrySet()) {
			   HashMap<String, String> 한줄 = new HashMap<String, String>();
			   한줄.put("키", entry.getValue().노선번호);
			   한줄.put("지역", entry.getValue().지역);
			   한줄.put("등하교구분", entry.getValue().등하교구분);
			   한줄.put("방향", entry.getValue().방향);
			   한줄.put("출발시간", entry.getValue().출발시간);
			   한줄.put("노선", entry.getValue().노선);
			   한줄.put("탑승홈", entry.getValue().탑승홈);
			   
			   모든노선.add(한줄.toString());
		   }
           outstream.writeObject("get_List/#/"+모든노선.toString());	//노선 응답
           outstream.flush(); // 출력
		   
	   }

	   public static void 예약확인(String[] data, Socket socket) throws IOException {

		   User u = 유저들.get(data[1]);
		   int 벌점 = u.벌점;
		   String 모든예약 = "";
		   
		   for(Entry<String, String[]> entry2 : u.예약.entrySet()) 		// 키: 날짜 |  값:  [0]:날짜(키), [1]:등교노선, [2]:승차지역, [4]: 하교노선, [5]:하차지역
			   모든예약+=Arrays.toString(entry2.getValue())+"/#/"; 	// [날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/[날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/.../#/.../#/
		  
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   outstream.writeObject("예약확인/#/"+벌점+"/#/"+모든예약); outstream.flush(); 		//예약 성공했다고 전함
	   }

	   public static void busSet(String[] data, Socket socket) throws IOException {
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   Bus b = 버스들.get(data[1]);
		   if(b==null) {
			   outstream.writeObject("busSet/#/0"); outstream.flush();} 		//버스 운행안함
		   else {
			   outstream.writeObject("busSet/#/1"); outstream.flush(); }		//버스 운행중
				  
			   
	   }

	   public static void 운행시작(String[] data, Socket socket) throws IOException { //data[1] = id [2] = 날짜   [3]= 노선번호

		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   
		   Bus b = 버스들.get(data[2]+"/"+data[3]);			//버스들의 키값 날짜/노선번호
		   
		   if(b==null) {//운행중인 버스가아니면 
			   b = new Bus(data[1],data[2]+"/"+data[3]);	//버스객체를 생성!  (아이디와  예약노선 키인 날짜/노선번호 전달)
			   버스들.put(data[2]+"/"+data[3], b);  //서버 변수에 저장   //버스는 운행시간이 있고 그시간엔 항상 서버가 켜져있으니 데베로 안보내는것 혹여나 삭제되지않는 버스도 있으면 다른날 운영에 차질
			   outstream.writeObject("운행시작/#/1"); outstream.flush();		//운행중 띄움
			   System.out.println("버스객체 생성! 기사: "+data[1]+"  예약노선: "+data[2]+"/"+data[3]);
		   }
		   else {
			   outstream.writeObject("운행시작/#/0"); outstream.flush(); 
		   }		//누군가가 버스 운행중 그래서 오류코드 0 전송
		   		
	   }
	   
	   public static void 운행중(String[] data, Socket socket) throws IOException {		//data[1] = 예약노선번호   data[2] = 0,1  data[3~  GPS
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); 
		   if(data[2].equals("0")) {	//운행종료를 알림
			   버스들.remove(data[1]);
			   outstream.writeObject(" "); outstream.flush();//뭐라도 안보내면 오류남 
		   }
		   else if(data[2].equals("1")){
			   Bus b = 버스들.get(data[1]); //버스객체 불러오고
			   R_Route rr = 예약노선들.get(b.예약노선);
			   if(rr==null) rr= new R_Route(b.예약노선, "-");
			   b.경도 = Double.parseDouble( data[3]);
			   b.위도 = Double.parseDouble(data[4]);
			   b.운행시간++;  //운행시간 플라스 하고
			   //예약노선 정보 보내줌 (예약수)
			   outstream.writeObject("운행중/#/"+b.운행시간+"/#/"+rr.승하차예약수+"/#/"+rr.예약수()); outstream.flush();
			   }
		   
	   }

	   public static void gps(String[] data, Socket socket) throws IOException {
		   User u = 유저들.get(data[1]);
		   String 모든예약 = "";
		   
		   for(Entry<String, String[]> entry2 : u.예약.entrySet()) 		// 키: 날짜 |  값:  [0]:날짜(키), [1]:등교노선, [2]:승차지역, [4]: 하교노선, [5]:하차지역
			   모든예약+=Arrays.toString(entry2.getValue())+"/#/"; 	// [날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/[날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/.../#/.../#/
		  
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   outstream.writeObject("gps/#/"+모든예약); outstream.flush(); 	
		  
 	   }
	   
	   public static void 버스조회(String[] data, Socket socket) throws IOException {
		   ObjectOutputStream outstream = new ObjectOutputStream(socket.getOutputStream()); //소켓의 출력 스트림 객체 참조
		   
		   Bus b = 버스들.get(data[1]);
		  
		   
		   if(b==null) {		//만약 null일떄( 일치하는 노선을 찾ㅈ못하면)
			   outstream.writeObject("버스조회/#/0"); outstream.flush(); 			//버스가 운행중이지 않음을 알림
		   }
		   else {

			   outstream.writeObject("버스조회/#/1/#/"+b.위도+"/#/"+b.경도); outstream.flush(); 			//버스가 운행중이지 않음을 알림
		   }
		   
		  
 	   }
}