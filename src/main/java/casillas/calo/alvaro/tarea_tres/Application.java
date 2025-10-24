package casillas.calo.alvaro.tarea_tres;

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
		String nombreLeido = "";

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

		// Mostra listado de Eventos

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

}
