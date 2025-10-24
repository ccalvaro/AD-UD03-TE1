package casillas.calo.alvaro.tarea_tres;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Crea un programa que permita registrar un asistente a un evento. Se pedirá el
 * dni. Se mostrará en consola el listado de eventos, cada uno con un número y
 * se le pedirá al usuario que elija el evento. Si el dni no se encuentra en la
 * BD se guarda en la tabla de asistentes. Si el evento ya alcanzó su capacidad
 * máxima (basado en la ubicación), el programa debe negar la entrada. Se debe
 * controlar que el dni tenga formato de 8 números y una letra seguido.
 * 
 */
public class Application {

	public static void main(String[] args) {

		// Variables para usar en todo el programa
		Scanner leerTeclado = new Scanner(System.in);
		String dniLeido = "";
		String nombreLeidoBBDD = "";

		// Variables con los datos de conexión a la BBDD
		String baseDatos = "dbeventos";
		String host = "localhost";
		String port = "3306";
		String urlConnection = "jdbc:mysql://" + host + ":" + port + "/" + baseDatos;
		String usuario = "dbeventos";
		String password = "dbeventos";

		// Pedir el DNI y verificar el DNI es formato correcto

		dniLeido = pedirDni(leerTeclado);
		System.out.println(dniLeido);

		// Si el DNI no está en la BBDD se pide nombre y se guarda
		nombreLeidoBBDD = comprobarDniBD(dniLeido, leerTeclado, urlConnection, usuario, password);
		System.out.println(nombreLeidoBBDD);

		// Mostrar listado de Eventos

		// Pedir al usuario a que evento quiere ir

		// Comprobar si hay hueco

		// Si hay hueco palante como los de Alicante

		// Si no hay hueco: oyes las llaves? a tu casa que es tarde

	}

	/**
	 * 
	 * Le pide el DNI al usuario hasta que introduce uno que cumple con el formato
	 * requerido
	 * 
	 * @param leerTeclado Objeto Scanner para leer de teclado
	 * @return String con el DNI introducido y validado
	 */
	public static String pedirDni(Scanner leerTeclado) {
		String dni = "";

		System.out.println("Introduce el DNI del asistente: ");

		dni = leerTeclado.nextLine();

		while (!comprobarDNI(dni)) {
			System.out.println("El formato del DNI no es adecuado.");
			System.out.println("Introduce el DNI del asistente: ");
			dni = leerTeclado.nextLine();
		}

		return dni;
	}

	/**
	 * 
	 * Método para verificar que el DNI introducido cumple con el formato requerido
	 * 
	 * @param dniLeido Le pasamos por parámetro el DNI leído por teclado
	 * @return boolean Si formato ok true
	 */
	public static boolean comprobarDNI(String dniLeido) {

		Pattern formatoDni = Pattern.compile("\\d{8}[A-Z]");
		Matcher comparaFormato = formatoDni.matcher(dniLeido);

		if (comparaFormato.matches()) {
			return true;
		}

		return false;

	}

	/**
	 * 
	 * Comprueba si el DNI leido está en la BBDD. Si no está pide un nombre y lo
	 * introduce en la BBDD. Después devuelve el nombre asociado al DNI dentro de la
	 * BBDD
	 * 
	 * @param dniLeido DNI proporcionado por el usario en consola
	 * @param urlConnection URL para conectar a la BBDD
	 * @param usuario Usuario para conectar a la BBDD
	 * @param password Contraseña para conectar a la BBDD
	 * @return Devuelve String con el nombre recogido de la tabla asistentes
	 */
	public static String comprobarDniBD(String dniLeido, Scanner leerTeclado, String urlConnection, String usuario,
			String password) {

		// comprobar si el dni esta en la base de datos
		if (buscarDni(dniLeido, urlConnection, usuario, password) != 1) {

			// si no esta en la BDD se pide nombre y se introduce
			System.out.println("No se encontró un asistente con el DNI proporcionado.");
			System.out.println("Introduce el nombre del asistente: ");
			String nombre = leerTeclado.nextLine();
			introducirAsistente(dniLeido, nombre, urlConnection, usuario, password);
		}

		// se devuelve el nombre asociado al dni
		String nombre = comprobarNombreAsociadoDni(dniLeido, urlConnection, usuario, password);

		return nombre;
	}

	/**
	 * 
	 * Busca si el DNI leído está en la BBDD
	 * 
	 * @param dni      Introducido por el usuario
	 * @param url      URL para conectar a la BBDD
	 * @param usuario  Usuario para conectar a la BBDD
	 * @param password Contraseña para conectar a la BBDD
	 * @return Devuelve un entero con el resultado del Count del Select
	 */
	public static int buscarDni(String dni, String url, String usuario, String password) {

		int contenido = 0;

		// Uso try-catch-with-resources para no tener que cerrar los recursos
		try (Connection conn = DriverManager.getConnection(url, usuario, password);
				PreparedStatement ps = conn.prepareStatement("select count(nombre) from asistentes where dni = ?;")) {

			ps.setString(1, dni);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					contenido = rs.getInt(1);
				}
			}

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		}

		return contenido;
	}

	/**
	 * 
	 * Método para introducir un nuevo asistente en la BBD
	 * 
	 * @param dni      DNI del nuevo asistente
	 * @param nombre   Nombre del nuevo asistente
	 * @param url      Url para conectar a la BBDD
	 * @param usuario  Usuario para conectar a la BBDD
	 * @param password Contraseña para conectar a la BBDD
	 */
	public static void introducirAsistente(String dni, String nombre, String url, String usuario, String password) {

		Connection conn = null;
		PreparedStatement psInsert = null;

		try {
			conn = DriverManager.getConnection(url, usuario, password);
			psInsert = conn.prepareStatement("INSERT INTO asistentes (dni, nombre) VALUES (?, ?);");

			psInsert.setString(1, dni);
			psInsert.setString(2, nombre);

			psInsert.executeUpdate();

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			try {

				if (psInsert != null) {
					psInsert.close();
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
	 * Método para conseguir el nombre de un asistente asociado a su DNI
	 * 
	 * @param dniLeido      El DNI que ha proporcionado el usuario por teclado
	 * @param urlConnection URL para conectar a la BBDD
	 * @param usuario       Usuario para conectar a la BBDD
	 * @param password      Contraseña para conectar a la BBDD
	 * @return Devuelve un String con el nombre asociado al DNI en la BBDD
	 */
	public static String comprobarNombreAsociadoDni(String dniLeido, String urlConnection, String usuario,
			String password) {

		String nombreEnBBDD = "";

		// Uso try-catch-with-resources para no tener que cerrar los recursos
		try (Connection conn = DriverManager.getConnection(urlConnection, usuario, password);
				PreparedStatement ps = conn.prepareStatement("select nombre from asistentes where dni = ?;")) {

			ps.setString(1, dniLeido);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					nombreEnBBDD = rs.getString("nombre");
				}
			}

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		}

		return nombreEnBBDD;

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

}
