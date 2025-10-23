package casillas.calo.alvaro.tarea_dos;

import java.sql.SQLException;
import java.util.Scanner;


/**
 * 
 * Crea un programa Java que te permita modificar el nombre de una asistente. 
 * El programa recibe desde la línea de comandos o consola el dni del asistente. 
 * A partir de ese dato mostrará por pantalla el nombre almacenado actualmente y 
 * nos pedirá un nuevo nombre. Si el usuario no escribe un nuevo nombre no se 
 * realizará ninguna modificación en la BBDD.(2 puntos)

 */
public class Application {
	
	public static void main(String[] args) {
		
		Scanner leerTeclado = new Scanner(System.in);
		
		String dniLeido = leerDni(leerTeclado);
		
		System.out.println(dniLeido);
		
		// Pedir desde consola el dni del asistente
		
		// con una prepared statement saco el nombre de la persona con el dni
		
		// le pregunto por el nombre nuevo
		
		//  si me dice un nombre diferente hago un update usando el dni introducido de referecencia
		
		// si no lo deja en blanco, hasta luego buenas tardes
		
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
	
	public static String leerDni(Scanner leerTeclado) {
		System.out.println("Introduce el DNI que buscamos");
		String dniLeido = leerTeclado.nextLine();
		return dniLeido;
		
	}

}
