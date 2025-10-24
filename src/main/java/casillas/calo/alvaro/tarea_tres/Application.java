package casillas.calo.alvaro.tarea_tres;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
		int numeroEvento = 0;

		// Variables con los datos de conexión a la BBDD
		String baseDatos = "dbeventos";
		String host = "localhost";
		String port = "3306";
		String urlConnection = "jdbc:mysql://" + host + ":" + port + "/" + baseDatos;
		String usuario = "dbeventos";
		String password = "dbeventos";

		// Pedir el DNI y verificar el DNI es formato correcto

		dniLeido = pedirDni(leerTeclado);

		// Si el DNI no está en la BBDD se pide nombre y se guarda
		nombreLeidoBBDD = comprobarDniBD(dniLeido, leerTeclado, urlConnection, usuario, password);
		System.out.println("Estas realizando la reserva para: " + nombreLeidoBBDD);

		// Mostrar listado de Eventos
		System.out.println("Lista de eventos: ");
		mostrarListadoEventos(urlConnection, usuario, password);

		// Pedir al usuario a que evento quiere ir
		System.out.println("Elige el número del evento al que quieres asistir: ");
		numeroEvento = leerTeclado.nextInt();
		

		// Comprobar si hay hueco
		if (comprobarSitiosDisponibles(numeroEvento, urlConnection, usuario, password) > 0) {
			insertarAsistenteEvento(numeroEvento, dniLeido, nombreLeidoBBDD, urlConnection, usuario, password);
		} else {
			System.out.println("El evento esta lleno, la próxima vez será");
		}
		
		leerTeclado.close();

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

		do {
			System.out.println("Introduce el DNI del asistente: ");
			dni = leerTeclado.nextLine();

			if (!comprobarDNI(dni)) {
				System.out.println("El formato del DNI no es adecuado.");
			}

		} while (!comprobarDNI(dni));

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
	 * @param dniLeido      DNI proporcionado por el usario en consola
	 * @param urlConnection URL para conectar a la BBDD
	 * @param usuario       Usuario para conectar a la BBDD
	 * @param password      Contraseña para conectar a la BBDD
	 * @return Devuelve String con el nombre recogido de la tabla asistentes
	 */
	public static String comprobarDniBD(String dniLeido, Scanner leerTeclado, String urlConnection, String usuario,
			String password) {

		// Intento obtener el nombre de la BBDD
		String nombre = comprobarNombreAsociadoDni(dniLeido, urlConnection, usuario, password);

		// Si no existe el nombre le pido nombre nuevo para insertar
		if (nombre.isEmpty()) {
			System.out.println("No se encontró un asistente con el DNI proporcionado");
			System.out.println("Introduce el nombre del asistente: ");
			nombre = leerTeclado.nextLine();
			introducirAsistente(dniLeido, nombre, urlConnection, usuario, password);
		}

		return nombre;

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
	 * 
	 * Método para mostrar el listado de eventos con sus espacios disponibles
	 * 
	 * @param urlConnection URL para conectar a la BBDD
	 * @param usuario       Usuario para conectar a la BBDD
	 * @param password      Contraseña para conectar a la BBDD
	 */
	public static void mostrarListadoEventos(String urlConnection, String usuario, String password) {

		Connection conn = null;
		Statement statm = null;
		ResultSet rs = null;

		try {
			conn = DriverManager.getConnection(urlConnection, usuario, password);
			statm = conn.createStatement();
			rs = statm.executeQuery(
					"select e.id_evento, e.nombre_evento, u.capacidad - count(ae.id_evento) as sitios_disponibles "
							+ "from eventos e " + "JOIN asistentes_eventos ae ON ae.id_evento = e.id_evento "
							+ "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion "
							+ "GROUP by e.id_evento, e.nombre_evento;");

			while (rs.next()) {
				System.out.print(rs.getInt(1) + ". ");
				System.out.print(rs.getString(2) + " - ");
				System.out.println("Espacios disponibles: " + rs.getInt(3));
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
	 * Método para comprobar si todavia hay plazas disponibles en el evento
	 * 
	 * @param numeroEvento  El numero de evento al que quiere asistir el usuario
	 * @param urlConnection La URL para conectar a la BBDD
	 * @param usuario       El usuario para conectar a la BBDD
	 * @param password      La contraseña para conectar a la BBDD
	 * @return Devuelve un int con el número de plazas disponibles en el evento
	 */
	public static int comprobarSitiosDisponibles(int numeroEvento, String urlConnection, String usuario,
			String password) {

		int sitiosDisponibles = -1;

		// Uso try-catch-with-resources para no tener que cerrar los recursos
		try (Connection conn = DriverManager.getConnection(urlConnection, usuario, password);
				PreparedStatement ps = conn
						.prepareStatement("select u.capacidad - count(ae.id_evento) as sitios_disponibles "
								+ "from eventos e " + "JOIN asistentes_eventos ae ON ae.id_evento = e.id_evento "
								+ "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion " + "WHERE e.id_evento = ? "
								+ "GROUP by e.id_evento, e.nombre_evento;")) {

			ps.setInt(1, numeroEvento);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					sitiosDisponibles = rs.getInt("sitios_disponibles");
				}
			}

		} catch (SQLException sqle) {
			mostrarErroresSQL(sqle);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		}

		return sitiosDisponibles;

	}

	/**
	 * 
	 * Método para insertar un nuevo asistente en asistentes_eventos
	 * 
	 * @param numeroEvento  El número de evento en el que se registra el asistente
	 * @param dniLeido      El DNI para registrarlo en el evento
	 * @param nombre        El nombre para imprimir en consola
	 * @param urlConnection La URL para conectar a la BBDD
	 * @param usuario       El usuario para conectar a la BBDD
	 * @param password      La contraseña para conectar a la BBDD
	 */
	public static void insertarAsistenteEvento(int numeroEvento, String dniLeido, String nombre, String urlConnection,
			String usuario, String password) {

		Connection conn = null;
		PreparedStatement psInsert = null;

		try {
			conn = DriverManager.getConnection(urlConnection, usuario, password);
			psInsert = conn.prepareStatement("INSERT INTO asistentes_eventos (dni, id_evento) VALUES (?, ?);");

			psInsert.setString(1, dniLeido);
			psInsert.setInt(2, numeroEvento);

			psInsert.executeUpdate();

			System.out.println(nombre + " ha sido registrado para el evento seleccionado");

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
