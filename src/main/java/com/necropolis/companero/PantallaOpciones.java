package com.necropolis.companero;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PantallaOpciones extends Screen {
    private static final String[] PROVEEDORES = {"groq", "gemini", "openrouter", "openai"};
    private final Screen anterior;
    private final Config config = Config.leer();

    public PantallaOpciones(Screen anterior) {
        super(Component.literal("Opciones de Necrópolis"));
        this.anterior = anterior;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        texto(x, 12, "Opciones de Necrópolis");
        addRenderableWidget(Button.builder(Component.literal("Compañero: " + siNo(config.activado)), boton -> {
            config.activado = !config.activado;
            boton.setMessage(Component.literal("Compañero: " + siNo(config.activado)));
        }).bounds(x, 26, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Voz: " + siNo(config.voz)), boton -> {
            config.voz = !config.voz;
            boton.setMessage(Component.literal("Voz: " + siNo(config.voz)));
        }).bounds(x + 102, 26, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("IA: " + config.proveedor), boton -> {
            int i = 0;
            while (i < PROVEEDORES.length && !PROVEEDORES[i].equals(config.proveedor)) i++;
            config.proveedor = PROVEEDORES[(i + 1) % PROVEEDORES.length];
            config.modelo = "";
            boton.setMessage(Component.literal("IA: " + config.proveedor));
        }).bounds(x, 50, 200, 20).build());
        interruptor(x - 104, 26, "Eventos", config.eventos, v -> config.eventos = v);
        interruptor(x - 104, 50, "Infección", config.infeccion, v -> config.infeccion = v);
        interruptor(x - 104, 74, "Gusano", config.gusano, v -> config.gusano = v);
        interruptor(x - 104, 98, "Trenes", config.trenes, v -> config.trenes = v);
        interruptor(x - 104, 122, "Aldeanos", config.aldeanos, v -> config.aldeanos = v);
        interruptor(x - 104, 146, "Control IA", config.control_ia, v -> config.control_ia = v);
        campo(x, 74, "API key", config.api_key, valor -> config.api_key = valor);
        campo(x, 106, "Clave de voz (Groq, opcional)", config.api_key_voz, valor -> config.api_key_voz = valor);
        campo(x, 138, "Nombre", config.nombre, valor -> config.nombre = valor);
        campo(x, 170, "Modelo (vacío = automático)", config.modelo, valor -> config.modelo = valor);
        addRenderableWidget(Button.builder(Component.literal("Guardar"), boton -> {
            config.guardar();
            onClose();
        }).bounds(x, 206, 200, 20).build());
    }

    private void interruptor(int x, int y, String titulo, boolean inicial, java.util.function.Consumer<Boolean> alCambiar) {
        boolean[] valor = {inicial};
        addRenderableWidget(Button.builder(Component.literal(titulo + ": " + siNo(inicial)), boton -> {
            valor[0] = !valor[0];
            alCambiar.accept(valor[0]);
            boton.setMessage(Component.literal(titulo + ": " + siNo(valor[0])));
        }).bounds(x, y, 98, 20).build());
    }

    private void texto(int x, int y, String contenido) {
        addRenderableWidget(new StringWidget(x, y, 200, 10, Component.literal(contenido), font));
    }

    private void campo(int x, int y, String titulo, String valor, java.util.function.Consumer<String> alCambiar) {
        texto(x, y, titulo);
        EditBox caja = new EditBox(font, x, y + 11, 200, 18, Component.literal(titulo));
        caja.setMaxLength(300);
        caja.setValue(valor == null ? "" : valor);
        if (titulo.startsWith("API") || titulo.startsWith("Clave")) {
            caja.addFormatter((parte, desde) -> Component.literal("*".repeat(parte.length())).getVisualOrderText());
        }
        caja.setResponder(alCambiar);
        addRenderableWidget(caja);
    }

    private static String siNo(boolean valor) {
        return valor ? "SÍ" : "NO";
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(anterior);
    }
}
