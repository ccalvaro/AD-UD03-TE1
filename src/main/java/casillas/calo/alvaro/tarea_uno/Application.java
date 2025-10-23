package casillas.calo.alvaro.tarea_uno;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Crea un programa Java que muestre por pantalla un listado de eventos, junto
 * con el número de asistentes, ubicación y dirección. (2 puntos)
 */
public class Application {

	public static void main(String[] args) {

		// Variables con los datos de conexión a la BBDD
		String baseDatos = "dbeventos";
		String host = "localhost";
		String port = "3306";
		String urlConnection = "jdbc:mysql://" + host + ":" + port + "/" + baseDatos;
		String usuario = "dbeventos";
		String password = "dbeventos";

		// Objetos para conectar con la BBDD
		Connection conn = null;
		Statement statm = null;
		ResultSet rs = null;

		try {
			conn = DriverManager.getConnection(urlConnection, usuario, password);
			statm = conn.createStatement();
			// Creo la Query para la consulta
			rs = statm.executeQuery(
					"SELECT e.nombre_evento AS Evento, count(ae.id_evento) as Asistentes, u.nombre AS Ubicacion, "
							+ "u.direccion AS Direccion FROM eventos e JOIN ubicaciones u ON u.id_ubicacion = e.id_ubicacion "
							+ "JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento GROUP BY ae.id_evento, e.nombre_evento, "
							+ "u.nombre, u.direccion;");

			imprimirCabeceraTabla();

			// Itero sobre el resultado de la consulta
			while (rs.next()) {
				String evento = rs.getString("Evento");
				String asistentes = rs.getString("Asistentes");
				String ubicacion = rs.getString("Ubicacion");
				String direccion = rs.getString("Direccion");
				System.out.printf("%-30s | %-10s | %-35s | %-30s %n", evento, asistentes, ubicacion, direccion);
			}
		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			// Cerrar los objetos de conexión a la BBDD
			try {
				if (conn != null) {
					conn.close();
				}
				if (statm != null) {
					statm.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (Exception e) {
				e.printStackTrace(System.err);
			}

		}

	}

	/**
	 * Función para mostrar en salida estandar los mensajes de error que pueda
	 * generar la conexión a la BBDD
	 * 
	 * @param sqle Para recoger el error de la excepción
	 * @return void
	 */
	public static void mostrarErroresSQL(SQLException sqle) {

		System.err.println("SQL mensaje de ERROR:" + sqle.getMessage());
		System.err.println("SQL código de ERROR:" + sqle.getErrorCode());
		System.err.println("SQL estado:" + sqle.getSQLState());

	}

	/**
	 * Función para imprimir la cabecera la tabla de resultados
	 * 
	 * @param void
	 * @return void
	 */
	public static void imprimirCabeceraTabla() {

		System.out.printf("%-30s | %-10s | %-35s | %-30s %n", "Evento", "Asistentes", "Ubicacion", "Direccion");
		for (int i = 0; i < 120; i++) {
			System.out.print("-");
		}

		System.out.println();

	}

}
