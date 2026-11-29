package server.bus.mnu;

public class Route {
	String 노선번호;  //노선번호   //메인 키값
	String 지역;
	String 등하교구분;
	String 방향;
	String 출발시간;
	String 노선;
	String 탑승홈;
	
	Route(String 노선번호, String 지역, String 등하교구분, String 방향, String 출발시간, String 노선, String 탑승홈){
		this.노선번호 = 노선번호;
		this.지역 = 지역;
		this.등하교구분 = 등하교구분;
		this.방향 = 방향;
		this.출발시간 = 출발시간;
		this.노선 = 노선;
		this.탑승홈 = 탑승홈;
	}
	
}
