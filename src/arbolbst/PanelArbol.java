package arbolbst;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class PanelArbol extends JPanel {

    private final BST arbol;

    // tipos de resaltado y sus colores
    public static final String HL_NUEVO    = "nuevo";
    public static final String HL_FOUND    = "found";
    public static final String HL_PATH     = "path";
    public static final String HL_ELIMINAR = "eliminar";

    private final Map<Integer, String> resaltados = new HashMap<>();
    private Timer timerResaltado;

    // colores de la app
    private final Color BG        = new Color(13, 15, 20);
    private final Color BORDE_DEF = new Color(0, 229, 160);
    private final Color BORDE_FOUND = new Color(255, 209, 102);
    private final Color BORDE_PATH  = new Color(108, 99, 255);
    private final Color BORDE_DEL   = new Color(255, 107, 107);
    private final Color BORDE_NEW   = new Color(0, 229, 160);
    private final Color FILL_DEF    = new Color(26, 29, 46);
    private final Color TEXT_COLOR  = new Color(228, 232, 240);
    private final Color GRID_COLOR  = new Color(255, 255, 255, 7);
    private final Color EDGE_COLOR  = new Color(90, 99, 128, 100);

    public PanelArbol(BST arbol) {
        this.arbol = arbol;
        setBackground(BG);
    }

    // ── resaltar nodos ─────────────────────────────────────
    public void resaltar(java.util.List<Integer> datos, String tipo, int duracionMs) {
        resaltados.clear();
        for (int d : datos) resaltados.put(d, tipo);
        repaint();
        if (timerResaltado != null) timerResaltado.stop();
        timerResaltado = new Timer(duracionMs, e -> {
            resaltados.clear(); repaint();
        });
        timerResaltado.setRepeats(false);
        timerResaltado.start();
    }

    public void resaltarMapa(Map<Integer, String> mapa, int duracionMs) {
        resaltados.clear();
        resaltados.putAll(mapa);
        repaint();
        if (timerResaltado != null) timerResaltado.stop();
        timerResaltado = new Timer(duracionMs, e -> {
            resaltados.clear(); repaint();
        });
        timerResaltado.setRepeats(false);
        timerResaltado.start();
    }

    public void limpiarResaltado() {
        resaltados.clear(); repaint();
    }

    // ── paintComponent: aquí se dibuja todo ───────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();

        // cuadrícula de fondo
        g2.setColor(GRID_COLOR);
        for (int x = 0; x < W; x += 44) g2.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 44) g2.drawLine(0, y, W, y);

        if (arbol.estaVacio()) {
            g2.setColor(new Color(90, 99, 128, 150));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
            String msg = "Árbol vacío — agrega un nodo para comenzar";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (W - fm.stringWidth(msg)) / 2, H / 2);
            return;
        }

        // calcular posiciones de cada nodo
        Map<Nodo, int[]> posiciones = new HashMap<>();
        calcularPosiciones(arbol.raiz, 0, 0, 1, posiciones, W, H);

        // radio del nodo
        int altura  = arbol.obtenerAltura();
        int PAD     = 55;
        int R       = Math.min(24, (H - PAD * 2) / (2 * (altura + 1)));

        // dibujar aristas primero
        dibujarAristas(g2, arbol.raiz, posiciones);

        // dibujar nodos encima
        dibujarNodos(g2, arbol.raiz, posiciones, R);
    }

    // ── calcular posición (x,y) de cada nodo ──────────────
    private void calcularPosiciones(Nodo nodo, int prof,
                                    double izqLim, double derLim,
                                    Map<Nodo, int[]> pos, int W, int H) {
        if (nodo == null) return;
        int altura = arbol.obtenerAltura();
        int PAD    = 55;
        double nx  = (izqLim + derLim) / 2.0;
        double ny  = prof;
        int px = PAD + (int)(nx * (W - PAD * 2));
        int py = PAD + (int)(ny * (H - PAD * 2 - PAD) / Math.max(altura - 1, 1));
        pos.put(nodo, new int[]{px, py});
        calcularPosiciones(nodo.izq, prof + 1, izqLim, nx, pos, W, H);
        calcularPosiciones(nodo.der, prof + 1, nx, derLim, pos, W, H);
    }

    // ── dibujar líneas entre nodos ─────────────────────────
    private void dibujarAristas(Graphics2D g2, Nodo nodo, Map<Nodo, int[]> pos) {
        if (nodo == null) return;
        int[] p = pos.get(nodo);
        for (Nodo hijo : new Nodo[]{nodo.izq, nodo.der}) {
            if (hijo == null) continue;
            int[] ph = pos.get(hijo);
            g2.setColor(EDGE_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(p[0], p[1], ph[0], ph[1]);
            dibujarAristas(g2, hijo, pos);
        }
    }

    // ── dibujar cada nodo (círculo + número) ───────────────
    private void dibujarNodos(Graphics2D g2, Nodo nodo,
                              Map<Nodo, int[]> pos, int R) {
        if (nodo == null) return;
        int[] p  = pos.get(nodo);
        int x = p[0], y = p[1];
        String tipo = resaltados.getOrDefault(nodo.dato, "");

        Color relleno = FILL_DEF;
        Color borde   = BORDE_DEF;

        switch (tipo) {
            case HL_FOUND    -> { relleno = new Color(255, 209, 102, 38);  borde = BORDE_FOUND; }
            case HL_PATH     -> { relleno = new Color(108, 99,  255, 30);  borde = BORDE_PATH;  }
            case HL_ELIMINAR -> { relleno = new Color(255, 107, 107, 38);  borde = BORDE_DEL;   }
            case HL_NUEVO    -> { relleno = new Color(0,   229, 160, 38);  borde = BORDE_NEW;   }
        }

        // glow suave para nodos resaltados
        if (!tipo.isEmpty() && !tipo.equals(HL_PATH)) {
            for (int i = 6; i > 0; i--) {
                Color glow = new Color(borde.getRed(), borde.getGreen(), borde.getBlue(), i * 10);
                g2.setColor(glow);
                g2.setStroke(new BasicStroke(i * 2));
                g2.drawOval(x - R - i, y - R - i, (R + i) * 2, (R + i) * 2);
            }
        }

        // círculo del nodo
        g2.setColor(relleno);
        g2.fillOval(x - R, y - R, R * 2, R * 2);
        g2.setColor(borde);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - R, y - R, R * 2, R * 2);

        // número dentro del nodo
        g2.setColor(TEXT_COLOR);
        int fontSize = Math.max(10, (int)(R * 0.72));
        g2.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        String txt = String.valueOf(nodo.dato);
        g2.drawString(txt, x - fm.stringWidth(txt) / 2, y + fm.getAscent() / 2 - 1);

        dibujarNodos(g2, nodo.izq, pos, R);
        dibujarNodos(g2, nodo.der, pos, R);
    }
}