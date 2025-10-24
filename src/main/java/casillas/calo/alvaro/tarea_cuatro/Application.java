package casillas.calo.alvaro.tarea_cuatro;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

/**
 * Crea un programa Java que consulte la cantidad de asistentes a un evento
 * específico utilizando la función almacenada obtener_numero_asistentes. La
 * función recibe como parámetro el código del evento y devuelve el número de
 * asistentes a dicho evento. (2 puntos)
 */
public class Application {

	// CONSTANTES con los datos de conexión a la BBDD
	private static final String BASE_DATOS = "dbeventos";
	private static final String HOST = "localhost";
	private static final String PORT = "3306";
	private static final String URL_CONNECTION = "jdbc:mysql://" + HOST + ":" + PORT + "/" + BASE_DATOS;
	private static final String USUARIO = "dbeventos";
	private static final String PASSWORD = "dbeventos";

	public static void main(String[] args) {

		// Vairables para el programa
		Scanner leerTeclado = new Scanner(System.in);
		int numeroEvento = -1;

		// Objetos para conectar con la BBDD
		Connection conn = null;
		CallableStatement datos = null;

		System.out.println("Lista de eventos");
		recuperarEvenetos();

		System.out.println("Introduce el ID del evento para consultar la cantidad de asistentes: ");
		numeroEvento = leerTeclado.nextInt();
		recuperarAsistentesEvento(numeroEvento);
		

	}

	/**
	 * 
	 * Método para imprimir el listado de eventos disponibles
	 * 
	 */
	public static void recuperarEvenetos() {

		Connection conn = null;
		Statement statm = null;
		ResultSet rs = null;

		try {
			conn = DriverManager.getConnection(URL_CONNECTION, USUARIO, PASSWORD);
			statm = conn.createStatement();
			rs = statm.executeQuery("SELECT id_evento, nombre_evento FROM eventos;");

			while (rs.next()) {
				System.out.print(rs.getInt(1) + ". ");
				System.out.println(rs.getString(2));
			}
		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
				if (statm != null) {
					statm.close();
				}
				if (conn != null) {
					conn.close();
				}

			} catch (Exception e) {
				e.printStackTrace(System.err);
			}

		}

	}
	
	/**
	 * 
	 * Método para recuperar el número de asistentes a un evento dado
	 * 
	 * @param numeroEvento
	 * @return
	 */
	public static int recuperarAsistentesEvento(int numeroEvento) {
		
		
		return 3;
	}

	/**
	 * Función para mostrar en salida estandar los mensajes de error que pueda
	 * generar la conexión a la BBDD
	 * 
	 * @param sqle Para recoger el error de la excepción
	 * @return void
	 */
	public static void mostrarErroresSQL(SQLException sqle) {

		System.err.println("SQL ERROR mensaje:" + sqle.getMessage());
		System.err.println("SQL código ERROR:" + sqle.getErrorCode());
		System.err.println("SQL estado:" + sqle.getSQLState());

	}

}
