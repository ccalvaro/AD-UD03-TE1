package casillas.calo.alvaro.tarea_dos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * 
 * Crea un programa Java que te permita modificar el nombre de una asistente. El
 * programa recibe desde la línea de comandos o consola el dni del asistente. A
 * partir de ese dato mostrará por pantalla el nombre almacenado actualmente y
 * nos pedirá un nuevo nombre. Si el usuario no escribe un nuevo nombre no se
 * realizará ninguna modificación en la BBDD.(2 puntos)
 * 
 */
public class Application {

	public static void main(String[] args) {

		// Variables para usar en todo el programa
		Scanner leerTeclado = new Scanner(System.in);
		String dniLeido = "";
		String nombreActual = "";
		String nuevoNombre = "";

		// Variables con los datos de conexión a la BBDD
		String baseDatos = "dbeventos";
		String host = "localhost";
		String port = "3306";
		String urlConnection = "jdbc:mysql://" + host + ":" + port + "/" + baseDatos;
		String usuario = "dbeventos";
		String password = "dbeventos";

		// Almaceno el dni leido
		dniLeido = leerDni(leerTeclado);

		// Consultar e imprimir el nombre asociado al DNI

		nombreActual = consultarNombreConDNI(dniLeido, urlConnection, usuario, password);
		System.out.println("Nombre actual: " + nombreActual);

		// Le pregunto el nuevo nombre

		nuevoNombre = leerNombre(leerTeclado);

		if (nuevoNombre.isBlank()) {
			System.out.println("No es necesario actualizar la BBDD");
		} else {
			int filasModificadas = actualizarNombre(nuevoNombre, dniLeido, urlConnection, usuario, password);
			if (filasModificadas == 1) {
				System.out.println("Nombre actualizado con éxito.");
			} else {
				System.out.println("No hay un error visible, pero la BBDD ha actualizado más de una fila");
			}
		}
		
		leerTeclado.close();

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
	 * 
	 * Método para buscar el nombre asociado al DNI que introduce el usuario
	 * 
	 * @param dniBuscado    El DNI que ha introducido el usuario para buscar el
	 *                      nombre asociado
	 * @param urlConnection La URL para conectar a la BBDD
	 * @param usuario       El usuario para conectar a la BBDD
	 * @param password      La contraseña para conectar a la BBDD
	 * @return Devuelve un String con el nombre de la persona asociada al DNI
	 *         buscado
	 */
	public static String consultarNombreConDNI(String dniBuscado, String urlConnection, String usuario,
			String password) {

		String nombreDevuelto = "";

		// Uso try-catch-with-resources para no tener que cerrar los recursos
		try (Connection conn = DriverManager.getConnection(urlConnection, usuario, password);
				PreparedStatement ps = conn.prepareStatement("select nombre from asistentes where dni = ?;")) {

			ps.setString(1, dniBuscado);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					nombreDevuelto = rs.getString("nombre");
				}
			}

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		}

		return nombreDevuelto;
	}

	/**
	 * 
	 * Método para actualizar el nombre en la BBDD
	 * 
	 * @param nuevoNombre   El nombre que el usuario nos da para actualizar
	 * @param urlConnection La URL para conectar a la BBDD
	 * @param usuario       El usuario para conectar a la BBDD
	 * @param password      La contraseña para conectar a la BBDD
	 * @return int para controlar que solo actualiza un registro
	 */
	public static int actualizarNombre(String nuevoNombre, String dniLeido, String urlConnection, String usuario,
			String password) {

		Connection conn = null;
		PreparedStatement psUpdate = null;
		int filasModificadas = 0;

		try {
			conn = DriverManager.getConnection(urlConnection, usuario, password);
			psUpdate = conn.prepareStatement("UPDATE asistentes SET nombre = ? WHERE dni = ?;");

			psUpdate.setString(1, nuevoNombre);
			psUpdate.setString(2, dniLeido);

			filasModificadas = psUpdate.executeUpdate();

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			try {

				if (psUpdate != null) {
					psUpdate.close();
				}
				if (conn != null) {
					conn.close();
				}

			} catch (Exception e) {
				e.printStackTrace(System.err);
			}

		}

		return filasModificadas;
	}

	/**
	 * 
	 * Metodo para leer de teclado el DNI que se buscara en la BBDD
	 * 
	 * @param leerTeclado Objeto Scanner para leer de teclado
	 * @return String que es el DNI que se ha leido para buscar en BBDD
	 */
	public static String leerDni(Scanner leerTeclado) {
		System.out.println("Introduce el DNI del asistente");
		String dniLeido = leerTeclado.nextLine();
		return dniLeido;

	}

	/**
	 * 
	 * Método para leer de teclado el nuevo nombre para modificar la BBDD
	 * 
	 * @param leerTeclado Objeto Scanner para poder leer desde teclado
	 * @return String con el nuevo nombre que se ha leido de teclado
	 */
	public static String leerNombre(Scanner leerTeclado) {
		System.out.println("Introduce el nuevo nombre (Deja en blanco para no modificar):");
		String nuevoNombre = leerTeclado.nextLine();
		return nuevoNombre;
	}

}
