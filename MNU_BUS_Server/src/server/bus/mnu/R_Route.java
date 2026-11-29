package server.bus.mnu;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class R_Route {		
	String 노선번호;
	String 날짜;
	HashMap<String, Integer> 승하차예약수 = new LinkedHashMap<String, Integer>(); //승하차위치 
	
	R_Route( String 날짜와노선번호, String 승하차예약수){
		this.노선번호 = 날짜와노선번호.split("/")[1];
		this.날짜 = 날짜와노선번호.split("/")[0];
		
		Route r = Server.노선들.get(Integer.parseInt(this.노선번호));
		String 노선하나하나[] = r.노선.split("⇒"); //계림동E마트(07:00)⇒백림약국건너편(07:02)⇒산수오거리육교(07:04)⇒조선대 이런걸 받아서 화살표로 나누어 저장
		for(int i = 0; i<노선하나하나.length;i++) {
			this.승하차예약수.put(노선하나하나[i], 0);    // 노선 각각 예약수 0을 등록
		}
		
		
		if(!승하차예약수.equals("-")) {
			승하차예약수 = 승하차예약수.substring(1,승하차예약수.length()-1); // {가=1, 다=3, 나=2} => 가=1, 다=3, 나=2
			
			String sp[] = 승하차예약수.split(", ");  //가=1, 다=3, 나=2 => [0]: 가=1 [1]: 다=3 [2]: 나=2
			for(int i = 0 ;i<sp.length;i++) {	//가=1   다=3   나=2
				this.승하차예약수.put(sp[i].split("=")[0] , Integer.parseInt(sp[i].split("=")[1]));	//가=1 을 =로 쪼갬 , 1을 정수형으로
			}
		}
		
	}
	public int 예약수() {
		int count=0;
		for(Entry<String,Integer > entry : 승하차예약수.entrySet()) {
			count+=entry.getValue();
		}
		return count;
	}
}
