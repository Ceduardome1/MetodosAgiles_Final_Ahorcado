package infraestructura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EntradaDiccionario;
import dtos.Dificultad;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para el proveedor temporal en memoria {@link RepositorioDiccionarioMemoria}.
 */
class RepositorioDiccionarioMemoriaTest {

    @Test
    @DisplayName("El catalogo base en memoria contiene palabras para las tres dificultades")
    void catalogoBaseContieneTodasLasDificultades() throws IOException {
        RepositorioDiccionarioMemoria repo = new RepositorioDiccionarioMemoria();
        List<EntradaDiccionario> todas = repo.listarTodos();

        assertTrue(todas.stream().anyMatch(e -> e.dificultad() == Dificultad.FACIL));
        assertTrue(todas.stream().anyMatch(e -> e.dificultad() == Dificultad.MEDIA));
        assertTrue(todas.stream().anyMatch(e -> e.dificultad() == Dificultad.DIFICIL));
    }

    @Test
    @DisplayName("Soporta operaciones CRUD basicas y valida argumentos nulos")
    void operacionesCrudYValidaciones() throws IOException {
        RepositorioDiccionarioMemoria repo = new RepositorioDiccionarioMemoria(List.of());
        EntradaDiccionario java = new EntradaDiccionario(Dificultad.MEDIA, "JAVA");
        EntradaDiccionario javaFacil = new EntradaDiccionario(Dificultad.FACIL, "JAVA");

        assertEquals(java, repo.guardar(java));
        assertEquals(Optional.of(java), repo.buscarPorId("java"));
        assertEquals(1, repo.listarTodos().size());

        assertEquals(javaFacil, repo.actualizar("JAVA", javaFacil));
        assertEquals(Optional.of(javaFacil), repo.buscarPorId("JAVA"));

        assertTrue(repo.eliminarPorId("JAVA"));
        assertFalse(repo.eliminarPorId("INEXISTENTE"));
        assertEquals(Optional.empty(), repo.buscarPorId("JAVA"));

        assertThrows(IllegalArgumentException.class, () -> new RepositorioDiccionarioMemoria(null));
        assertThrows(IllegalArgumentException.class, () -> repo.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(" "));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar(null, java));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar("JAVA", null));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar("INEXISTENTE", java));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(""));
    }
}
