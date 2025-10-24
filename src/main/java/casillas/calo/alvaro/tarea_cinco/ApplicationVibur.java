package casillas.calo.alvaro.tarea_cinco;

import java.sql.Connection;
import java.sql.SQLException;

import org.vibur.dbcp.ViburDBCPDataSource;

public class ApplicationVibur {

	public static void main(String[] args) {

		ViburDBCPDataSource dataSource = new ViburDBCPDataSource();

		dataSource.setJdbcUrl("jdbc:hsqldb:file:pruebadbeventos");
		dataSource.setUsername("dbeventos");
		dataSource.setPassword("dbeventos");
		dataSource.setDriverClassName("org.hsqldb.jdbcDriver");

		// la linea adicional respecto a h2
		dataSource.start();

		try (Connection conn = dataSource.getConnection()) {
			System.out.println("conn.isValid(0) = " + conn.isValid(0));
		} catch (SQLException sqle) {
			sqle.printStackTrace();
		}
		
		dataSource.close();
	}

}
