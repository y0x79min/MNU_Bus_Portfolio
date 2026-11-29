package server.bus.mnu;

import java.util.HashMap;

public class User {
	String 아이디;	//메인 키값
	int 벌점;
	
	HashMap<String, String[]> 예약 = new HashMap<String, String[]>();	// 키: 날짜 |  값:  [0]:날짜(키), [1]:등교노선, [2]:승차지역, [3]: 하교노선, [4]:하차지역
	
	User(String 아이디){  //신규유저

		this.아이디 = 아이디;
		this.벌점 = 0;
	}
	User(String 아이디, int 벌점, String str_예약){
		this.아이디 = 아이디;
		this.벌점 = 벌점;
		
		for(int i = 0 ;i<str_예약.split("/#/").length;i++) {
			String[] 값 = str_예약.split("/#/");  			//값: [날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/[날짜, 등교노선, 승차지역, 하교노선, 하차지역]/#/.../#/.../#/
			if(값[i].length()<1) return;
			값[i] = 값[i].substring(1,값[i].length()-1); // [날짜, 등교노선, 승차지역, 하교노선, 하차지역] => 날짜, 등교노선, 승차지역, 하교노선, 하차지역
			예약.put(값[i].split(", ")[0], 값[i].split(", "));  // 날짜와 값을 , 로 구분한거
		}
		
		
	}
}
