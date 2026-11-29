package server.bus.mnu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
 
public class Connect_DB {
	static String DB_ID;
	static String DB_PW;
    String driver = "org.mariadb.jdbc.Driver";
    Connection con;
    PreparedStatement pstmt;
    ResultSet rs;
 
    public Connect_DB() {
         try {
            Class.forName(driver);
            con = DriverManager.getConnection(
                    System.getenv("MNU_BUS_JDBC_URL"),
                    DB_ID,
                    DB_PW);
            
            if( con != null ) {
                System.out.println("DB 접속 성공");
            }
            
        } catch (ClassNotFoundException e) { 
            System.out.println("드라이버 로드 실패");
        } catch (SQLException e) {
            System.out.println("DB 접속 실패");
            e.printStackTrace();
        }
    }
    
}
