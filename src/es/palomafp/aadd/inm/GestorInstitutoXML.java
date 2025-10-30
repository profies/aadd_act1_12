package es.palomafp.aadd.inm;

import java.io.File;
import java.util.Scanner;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.dataformat.xml.XmlMapper;

/**
 *
 * GestorInstitutoXML: Clase que procesa un fichero XML de un instituto
 * utilizando Jackson
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 26 sept 2025
 */

public class GestorInstitutoXML {
	private static final String RUTA_FICHERO_XML = "informacion-IES.xml";
	private static final String RUTA_FICHERO_JSON = "informacion-IES.json";

	public static void main(String[] args) {
		GestorInstitutoXML gestor = new GestorInstitutoXML();

		Scanner scanner = new Scanner(System.in); // Crear el scanner

		System.out.print("Introduce una opción de procesamiento XML: \n");
		String opcion = scanner.nextLine(); // Leer una opción introducida.

		switch (opcion) {
		case "1":
			System.out.println("Imprimir instituto");
			gestor.imprimirInstituto();
			break;
		case "2":
			System.out.println("Imprimir ciclos");
			gestor.imprimirCiclos();
			break;
		case "3":
			System.out.println("Imprimir módulos que empiezan por 'Programa'");
			gestor.imprimirModulosPrograma();
			break;
		}

		scanner.close();
	}

	private void imprimirInstituto() {
		JsonNode nodoRaiz = obtenerJsonNodeDeFicheroJSON(); // El nodo raíz es el nodo "instituto" (y únicamente hay uno).
		// Obtener los atributos del nodo "instituto"
		String nombreInstituto = nodoRaiz.path("nombre").asString();
		String tipoInstituto = nodoRaiz.path("tipo").asString();

		System.out.println("Nombre del Instituto: " + nombreInstituto +  " - Tipo del Instituto: " + tipoInstituto);
	}

	private void imprimirCiclos() {
		JsonNode nodoRaiz = obtenerJsonNodeDeFicheroJSON();
		// Obtener los nodos "ciclo"
		ArrayNode ciclos = convertirJsonNodeEnArrayNode(nodoRaiz.path("ciclo"));

		for (JsonNode ciclo : ciclos) {
			String codigo = ciclo.path("codigo").asString();// Accedemos al atributo 'codigo'
			String nombreCorto = ciclo.path("nombre_corto").asString();// Accedemos al atributo 'nombre corto'

			System.out.println("Ciclo - Código: " + codigo + ", Nombre Corto: " + nombreCorto);

		}
	}

	private void imprimirModulosPrograma() {
		JsonNode nodoRaiz = obtenerJsonNodeDeFicheroJSON();

		// Obtener los nodos "ciclo"
		ArrayNode ciclos = convertirJsonNodeEnArrayNode(nodoRaiz.path("ciclo"));
		for (JsonNode ciclo : ciclos) {
			// Obtener los nodos "curso"
			ArrayNode cursos = convertirJsonNodeEnArrayNode(ciclo.path("curso"));
			for (JsonNode curso : cursos) {
				// Obtener los nodos "modulo"
				ArrayNode modulos = convertirJsonNodeEnArrayNode(curso.path("modulo"));

				for (JsonNode modulo : modulos) {
					String titulo = modulo.path("titulo").asString();
					if (!titulo.isEmpty() && titulo.startsWith("Programa")) {
						String id = modulo.path("id").asString();
						String referencia = modulo.path("ref").asString();
						String numeroHoras = modulo.path("numerohoras").asString();

						System.out.println("Modelo: - Id: " + id + ", Referencia: " + referencia + ", Título: " + titulo
								+ ", Número de horas: " + numeroHoras);
					}
				}

			}

		}

	}

	private JsonNode obtenerJsonNodeDeFicheroXML() {
		// Cargar el XML
		XmlMapper xmlMapper = new XmlMapper();
		JsonNode root = xmlMapper.readTree(new File(RUTA_FICHERO_XML));

		return root;
	}

	private JsonNode obtenerJsonNodeDeFicheroJSON() {
		// Cargar el XML
		ObjectMapper xmlMapper = new ObjectMapper();
		JsonNode root = xmlMapper.readTree(new File(RUTA_FICHERO_JSON));

		return root;
	}

	private ArrayNode convertirJsonNodeEnArrayNode(JsonNode node) {
		ObjectMapper mapper = new ObjectMapper();
		if (node.isArray()) {
			return (ArrayNode) node;
		} else {
			ArrayNode arrayNode = mapper.createArrayNode();
			if (!node.isMissingNode()) {
				arrayNode.add(node);
			}
			return arrayNode;
		}
	}
}
