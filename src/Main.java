package arbolbst;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import javax.swing.Timer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class Main {

    // ── colores globales ───────────────────────────────────
    static final Color BG       = new Color(13,  15,  20);
    static final Color PANEL    = new Color(19,  22,  30);
    static final Color BORDER_C = new Color(31,  36,  51);
    static final Color GREEN    = new Color(0,   229, 160);
    static final Color PURPLE   = new Color(108, 99,  255);
    static final Color RED      = new Color(255, 107, 107);
    static final Color YELLOW   = new Color(255, 209, 102);
    static final Color TEXT     = new Color(228, 232, 240);
    static final Color MUTED    = new Color(90,  99,  128);

    // ── estado ─────────────────────────────────────────────
    static BST        arbol       = new BST();
    static PanelArbol panelArbol;
    static JTextArea  consola;

    // etiquetas de stats
    static JLabel lblPeso, lblAltura, lblHojas, lblMenor, lblMayor;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::construirVentana);
    }

    // ╔══════════════════════════════════════════════╗
    // ║  CONSTRUCCIÓN DE LA VENTANA                  ║
    // ╚══════════════════════════════════════════════╝
    static void construirVentana() {
        JFrame frame = new JFrame("Árbol BST — Visualizador");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BG);

        // ── Header ────────────────────────────────
        frame.add(crearHeader(), BorderLayout.NORTH);

        // ── Centro: sidebar + canvas ──────────────
        JSplitPane centro = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                crearSidebar(), crearCanvas());
        centro.setDividerLocation(290);
        centro.setDividerSize(1);
        centro.setBorder(null);
        centro.setBackground(BG);

        // ── Sur: consola ──────────────────────────
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(BG);
        contenedor.add(centro, BorderLayout.CENTER);
        contenedor.add(crearConsola(), BorderLayout.SOUTH);
        frame.add(contenedor, BorderLayout.CENTER);

        frame.setVisible(true);
        log("Sistema listo — agrega nodos o presiona 'Cargar demo'", "inf");
    }

    // ╔══════════════════════════════════════════════╗
    // ║  HEADER                                      ║
    // ╚══════════════════════════════════════════════╝
    static JPanel crearHeader() {
        JPanel h = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        h.setBackground(PANEL);
        h.setPreferredSize(new Dimension(0, 56));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_C));

        JLabel titulo = new JLabel("Árbol BST");
        titulo.setFont(new Font("Monospaced", Font.BOLD, 18));
        titulo.setForeground(TEXT);

        JLabel tag = new JLabel("BINARIO DE BÚSQUEDA");
        tag.setFont(new Font("Monospaced", Font.BOLD, 10));
        tag.setForeground(BG);
        tag.setBackground(GREEN);
        tag.setOpaque(true);
        tag.setBorder(new EmptyBorder(2, 8, 2, 8));

        h.add(titulo);
        h.add(tag);

        // stats
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        stats.setBackground(PANEL);
        lblPeso   = statLabel("Peso: ",   "0");
        lblAltura = statLabel("Altura: ", "0");
        lblHojas  = statLabel("Hojas: ",  "0");
        lblMenor  = statLabel("Menor: ",  "—");
        lblMayor  = statLabel("Mayor: ",  "—");
        stats.add(lblPeso); stats.add(lblAltura); stats.add(lblHojas);
        stats.add(lblMenor); stats.add(lblMayor);

        h.add(Box.createHorizontalGlue());
        // hack para empujar stats a la derecha
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(PANEL);
        wrap.add(h, BorderLayout.WEST);
        wrap.add(stats, BorderLayout.EAST);
        wrap.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_C));
        wrap.setPreferredSize(new Dimension(0, 56));
        return wrap;
    }

    static JLabel statLabel(String label, String val) {
        JLabel l = new JLabel(label + val);
        l.setFont(new Font("Monospaced", Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.putClientProperty("valKey", val);
        return l;
    }

    static void actualizarStats() {
        int peso = arbol.obtenerPeso();
        int alt  = arbol.obtenerAltura();
        int hoj  = arbol.contarHojas();
        String mn = arbol.estaVacio() ? "—" : String.valueOf(arbol.obtenerMenor());
        String mx = arbol.estaVacio() ? "—" : String.valueOf(arbol.obtenerMayor());

        lblPeso  .setText("Peso: "   + peso);
        lblAltura.setText("Altura: " + alt);
        lblHojas .setText("Hojas: "  + hoj);
        lblMenor .setText("Menor: "  + mn);
        lblMayor .setText("Mayor: "  + mx);

        // color verde para los valores
        for (JLabel l : new JLabel[]{lblPeso, lblAltura, lblHojas, lblMenor, lblMayor})
            l.setForeground(MUTED);
    }

    // ╔══════════════════════════════════════════════╗
    // ║  SIDEBAR                                     ║
    // ╚══════════════════════════════════════════════╝
    static JPanel crearSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(PANEL);
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_C),
                new EmptyBorder(12, 12, 12, 12)));
        side.setPreferredSize(new Dimension(290, 0));

        // ── Insertar / Buscar ──────────────────────
        side.add(seccion("INSERTAR / BUSCAR"));

        JTextField fAdd = campo("Agregar dato…");
        JButton bAdd    = boton("+ Agregar", GREEN);
        bAdd.addActionListener(e -> opAgregar(fAdd));
        fAdd.addActionListener(e -> opAgregar(fAdd));
        side.add(fila(fAdd, bAdd));
        side.add(gap());

        JTextField fSrc = campo("Buscar dato…");
        JButton bSrc    = boton("¿Existe?", YELLOW);
        bSrc.addActionListener(e -> opExiste(fSrc));
        fSrc.addActionListener(e -> opExiste(fSrc));
        side.add(fila(fSrc, bSrc));
        side.add(gap());

        JTextField fNiv = campo("Nivel de…");
        JButton bNiv    = boton("Nivel", TEXT);
        bNiv.addActionListener(e -> opNivel(fNiv));
        fNiv.addActionListener(e -> opNivel(fNiv));
        side.add(fila(fNiv, bNiv));
        side.add(gap());

        JTextField fDel = campo("Eliminar dato…");
        JButton bDel    = boton("Eliminar", RED);
        bDel.addActionListener(e -> opEliminar(fDel));
        fDel.addActionListener(e -> opEliminar(fDel));
        side.add(fila(fDel, bDel));
        side.add(gap(12));

        // ── Recorridos ─────────────────────────────
        side.add(seccion("RECORRIDOS"));
        side.add(grilla(
                botonFull("Inorden",   PURPLE, e -> opRecorrer("Inorden")),
                botonFull("Preorden",  PURPLE, e -> opRecorrer("Preorden")),
                botonFull("Postorden", PURPLE, e -> opRecorrer("Postorden")),
                botonFull("Amplitud",  PURPLE, e -> opAmplitud())
        ));
        side.add(gap(12));

        // ── Información ────────────────────────────
        side.add(seccion("INFORMACIÓN"));
        side.add(grilla(
                botonFull("estaVacio",    TEXT, e -> opEstaVacio()),
                botonFull("obtenerPeso",  TEXT, e -> opPeso()),
                botonFull("obtenerAltura",TEXT, e -> opAltura()),
                botonFull("contarHojas",  TEXT, e -> opHojas()),
                botonFull("NodoMenor",    TEXT, e -> opMenor()),
                botonFull("NodoMayor",    TEXT, e -> opMayor())
        ));
        side.add(gap(12));

        // ── Acciones ───────────────────────────────
        side.add(seccion("ACCIONES"));
        JButton bBorrar = botonFull("🗑  borrarArbol()", RED,   e -> opBorrar());
        JButton bDemo   = botonFull("▶  Cargar demo",   GREEN, e -> opDemo());
        side.add(bBorrar); side.add(gap()); side.add(bDemo);

        side.add(Box.createVerticalGlue());
        return side;
    }

    // ╔══════════════════════════════════════════════╗
    // ║  CANVAS                                      ║
    // ╚══════════════════════════════════════════════╝
    static JPanel crearCanvas() {
        panelArbol = new PanelArbol(arbol);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG);
        wrap.add(panelArbol, BorderLayout.CENTER);
        return wrap;
    }

    // ╔══════════════════════════════════════════════╗
    // ║  CONSOLA                                     ║
    // ╚══════════════════════════════════════════════╝
    static JPanel crearConsola() {
        consola = new JTextArea(6, 0);
        consola.setEditable(false);
        consola.setBackground(PANEL);
        consola.setForeground(TEXT);
        consola.setFont(new Font("Monospaced", Font.PLAIN, 12));
        consola.setCaretColor(GREEN);
        consola.setBorder(new EmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(consola);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_C));
        scroll.setBackground(PANEL);
        scroll.getViewport().setBackground(PANEL);

        JLabel etiqueta = new JLabel("CONSOLA");
        etiqueta.setFont(new Font("Monospaced", Font.PLAIN, 10));
        etiqueta.setForeground(MUTED);
        etiqueta.setBorder(new EmptyBorder(0, 10, 0, 10));
        etiqueta.setBackground(PANEL);
        etiqueta.setOpaque(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.add(etiqueta, BorderLayout.WEST);
        panel.add(scroll,   BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(0, 160));
        return panel;
    }

    static void log(String msg, String tipo) {
        java.time.LocalTime t = java.time.LocalTime.now();
        String ts = String.format("%02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond());
        String prefix = switch (tipo) {
            case "ok"  -> "✓";
            case "err" -> "✗";
            case "wa"  -> "⚠";
            default    -> "ℹ";
        };
        consola.append(ts + "  " + prefix + "  " + msg + "\n");
        consola.setCaretPosition(consola.getDocument().getLength());
    }

    // ╔══════════════════════════════════════════════╗
    // ║  OPERACIONES                                 ║
    // ╚══════════════════════════════════════════════╝
    static void opAgregar(JTextField f) {
        try {
            int v  = Integer.parseInt(f.getText().trim()); f.setText("");
            boolean ok = arbol.agregar(v);
            if (ok) { log("Nodo " + v + " agregado", "ok"); panelArbol.resaltar(List.of(v), PanelArbol.HL_NUEVO, 1000); }
            else    { log("El valor " + v + " ya existe", "wa"); panelArbol.resaltar(List.of(v), PanelArbol.HL_FOUND, 900); }
            actualizarStats(); panelArbol.repaint();
        } catch (NumberFormatException e) { log("Ingresa un número válido", "wa"); }
    }

    static void opExiste(JTextField f) {
        try {
            int v = Integer.parseInt(f.getText().trim()); f.setText("");
            BST.ResultadoBusqueda r = arbol.existeConCamino(v);
            Map<Integer, String> mapa = new HashMap<>();
            for (Nodo n : r.camino)
                mapa.put(n.dato, n.dato == v ? PanelArbol.HL_FOUND : PanelArbol.HL_PATH);
            panelArbol.resaltarMapa(mapa, 2000);
            if (r.encontrado) log("existe(" + v + ") → true  — nivel " + arbol.obtenerNivel(v), "ok");
            else              log("existe(" + v + ") → false", "err");
        } catch (NumberFormatException e) { log("Ingresa un número válido", "wa"); }
    }

    static void opNivel(JTextField f) {
        try {
            int v   = Integer.parseInt(f.getText().trim()); f.setText("");
            int niv = arbol.obtenerNivel(v);
            if (niv == -1) log("obtenerNivel(" + v + ") — no encontrado", "err");
            else { log("obtenerNivel(" + v + ") → nivel " + niv, "ok"); panelArbol.resaltar(List.of(v), PanelArbol.HL_FOUND, 1500); }
        } catch (NumberFormatException e) { log("Ingresa un número válido", "wa"); }
    }

    static void opEliminar(JTextField f) {
        try {
            int v = Integer.parseInt(f.getText().trim()); f.setText("");
            panelArbol.resaltar(List.of(v), PanelArbol.HL_ELIMINAR, 500);
            Timer t = new Timer(480, e -> {
                boolean ok = arbol.eliminar(v);
                if (ok) log("Nodo " + v + " eliminado", "ok");
                else    log("El dato " + v + " no está en el árbol", "err");
                actualizarStats(); panelArbol.repaint();
            });
            t.setRepeats(false); t.start();
        } catch (NumberFormatException e) { log("Ingresa un número válido", "wa"); }
    }

    static void opRecorrer(String tipo) {
        List<Integer> arr = switch (tipo) {
            case "Inorden"   -> arbol.inorden();
            case "Preorden"  -> arbol.preorden();
            default          -> arbol.postorden();
        };
        log(tipo + ": " + arr.toString().replace("[","").replace("]",""), "ok");
        animarRecorrido(arr, PanelArbol.HL_FOUND);
    }

    static void opAmplitud() {
        List<Integer> arr = arbol.amplitud();
        log("Amplitud (BFS): " + arr.toString().replace("[","").replace("]",""), "ok");
        animarRecorrido(arr, PanelArbol.HL_PATH);
    }

    static void animarRecorrido(List<Integer> arr, String tipo) {
        final int[] i = {0};
        Timer timer = new Timer(340, null);
        timer.addActionListener(e -> {
            if (i[0] > 0) panelArbol.limpiarResaltado();
            if (i[0] < arr.size()) {
                panelArbol.resaltar(List.of(arr.get(i[0])), tipo, 380);
                i[0]++;
            } else { timer.stop(); panelArbol.limpiarResaltado(); }
        });
        timer.start();
    }

    static void opEstaVacio() { log("estaVacio() → " + arbol.estaVacio(), "ok"); }
    static void opPeso()      { log("obtenerPeso()    → " + arbol.obtenerPeso() + " nodo(s)", "ok"); }
    static void opAltura()    { log("obtenerAltura()  → " + arbol.obtenerAltura() + " nivel(es)", "ok"); }
    static void opHojas()     { log("contarHojas()    → " + arbol.contarHojas() + " hoja(s)", "ok"); }
    static void opMenor() {
        if (arbol.estaVacio()) { log("Árbol vacío", "wa"); return; }
        int m = arbol.obtenerMenor();
        log("obtenerNodoMenor() → " + m, "ok");
        panelArbol.resaltar(List.of(m), PanelArbol.HL_FOUND, 1500);
    }
    static void opMayor() {
        if (arbol.estaVacio()) { log("Árbol vacío", "wa"); return; }
        int m = arbol.obtenerMayor();
        log("obtenerNodoMayor() → " + m, "ok");
        panelArbol.resaltar(List.of(m), PanelArbol.HL_FOUND, 1500);
    }
    static void opBorrar() {
        arbol.borrarArbol(); panelArbol.limpiarResaltado();
        log("borrarArbol() — árbol eliminado", "err");
        actualizarStats(); panelArbol.repaint();
    }
    static void opDemo() {
        arbol.borrarArbol();
        for (int v : new int[]{50,30,70,20,40,60,80,10,35,45,55,75,90})
            arbol.agregar(v);
        log("Demo cargado: 50 30 70 20 40 60 80 10 35 45 55 75 90", "ok");
        actualizarStats(); panelArbol.repaint();
    }

    // ╔══════════════════════════════════════════════╗
    // ║  HELPERS DE UI                               ║
    // ╚══════════════════════════════════════════════╝
    static JLabel seccion(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Monospaced", Font.PLAIN, 10));
        l.setForeground(MUTED);
        l.setBorder(new EmptyBorder(6, 0, 2, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    static JTextField campo(String placeholder) {
        JTextField f = new JTextField();
        f.setBackground(BG); f.setForeground(TEXT); f.setCaretColor(GREEN);
        f.setFont(new Font("Monospaced", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1),
                new EmptyBorder(6, 8, 6, 8)));
        f.setToolTipText(placeholder);
        return f;
    }
    static JButton boton(String txt, Color color) {
        JButton b = new JButton(txt);
        b.setBackground(BG); b.setForeground(color);
        b.setFont(new Font("Monospaced", Font.BOLD, 11));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                new EmptyBorder(6, 10, 6, 10)));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JButton botonFull(String txt, Color color,
                             java.awt.event.ActionListener al) {
        JButton b = boton(txt, color);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(al);
        return b;
    }
    static JPanel fila(JComponent a, JComponent b) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setBackground(PANEL); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(a, BorderLayout.CENTER); p.add(b, BorderLayout.EAST);
        return p;
    }
    static JPanel grilla(JButton... btns) {
        JPanel g = new JPanel(new GridLayout(0, 2, 6, 6));
        g.setBackground(PANEL);
        g.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        g.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton b : btns) g.add(b);
        return g;
    }
    static Component gap()         { return Box.createRigidArea(new Dimension(0, 6)); }
    static Component gap(int px)   { return Box.createRigidArea(new Dimension(0, px)); }
}