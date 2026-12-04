package interfaz;

/**
 * Lo implementan los paneles que muestran datos que pueden cambiar
 * (por ejemplo "Mis torneos" después de inscribirse). La ventana principal
 * llama a actualizar() cada vez que el usuario abre el panel desde el menú.
 */
public interface PanelActualizable {

    void actualizar();
}
