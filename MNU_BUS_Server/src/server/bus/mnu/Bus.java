package server.bus.mnu;


public class Bus {
	String 버스기사;	//배정된 버스기사		
	String 예약노선;		//예약된 노선 (노선의 키번호(날짜/노선번호))  //메인 키값
	
	int 운행시간;
	
	double 위도;
	double 경도;

	Bus(String 버스기사, String 예약노선){
		this.버스기사 = 버스기사;
		this.예약노선 = 예약노선;
		운행시간 = 0;
	}
	
	public void gps(String x, String y, String z) {}
}
