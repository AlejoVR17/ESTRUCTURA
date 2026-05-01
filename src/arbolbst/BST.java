package arbolbst;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BST {

    Nodo raiz;

    public BST() { this.raiz = null; }

    // ── estaVacio ──────────────────────────────────────────
    public boolean estaVacio() {
        return raiz == null;
    }

    // ── agregar ────────────────────────────────────────────
    public boolean agregar(int dato) {
        Nodo nuevo = new Nodo(dato);
        if (raiz == null) { raiz = nuevo; return true; }
        Nodo actual = raiz;
        while (true) {
            if (dato == actual.dato) return false; // ya existe
            if (dato < actual.dato) {
                if (actual.izq == null) { actual.izq = nuevo; return true; }
                actual = actual.izq;
            } else {
                if (actual.der == null) { actual.der = nuevo; return true; }
                actual = actual.der;
            }
        }
    }

    // ── existe ─────────────────────────────────────────────
    public boolean existe(int dato) {
        Nodo actual = raiz;
        while (actual != null) {
            if (dato == actual.dato) return true;
            actual = dato < actual.dato ? actual.izq : actual.der;
        }
        return false;
    }

    // ── obtenerPeso ────────────────────────────────────────
    public int obtenerPeso() { return pesoRec(raiz); }
    private int pesoRec(Nodo n) {
        if (n == null) return 0;
        return 1 + pesoRec(n.izq) + pesoRec(n.der);
    }

    // ── obtenerAltura ──────────────────────────────────────
    public int obtenerAltura() { return alturaRec(raiz); }
    private int alturaRec(Nodo n) {
        if (n == null) return 0;
        return 1 + Math.max(alturaRec(n.izq), alturaRec(n.der));
    }

    // ── obtenerNivel ───────────────────────────────────────
    public int obtenerNivel(int dato) {
        int nivel = 0;
        Nodo actual = raiz;
        while (actual != null) {
            if (dato == actual.dato) return nivel;
            nivel++;
            actual = dato < actual.dato ? actual.izq : actual.der;
        }
        return -1; // no encontrado
    }

    // ── contarHojas ────────────────────────────────────────
    public int contarHojas() { return hojasRec(raiz); }
    private int hojasRec(Nodo n) {
        if (n == null) return 0;
        if (n.izq == null && n.der == null) return 1;
        return hojasRec(n.izq) + hojasRec(n.der);
    }

    // ── obtenerMenor / Mayor ───────────────────────────────
    public int obtenerMenor() {
        if (raiz == null) throw new RuntimeException("Árbol vacío");
        Nodo n = raiz;
        while (n.izq != null) n = n.izq;
        return n.dato;
    }
    public int obtenerMayor() {
        if (raiz == null) throw new RuntimeException("Árbol vacío");
        Nodo n = raiz;
        while (n.der != null) n = n.der;
        return n.dato;
    }

    // ── recorridos ─────────────────────────────────────────
    public List<Integer> inorden() {
        List<Integer> res = new ArrayList<>();
        inordenRec(raiz, res);
        return res;
    }
    private void inordenRec(Nodo n, List<Integer> res) {
        if (n == null) return;
        inordenRec(n.izq, res);
        res.add(n.dato);
        inordenRec(n.der, res);
    }

    public List<Integer> preorden() {
        List<Integer> res = new ArrayList<>();
        preordenRec(raiz, res);
        return res;
    }
    private void preordenRec(Nodo n, List<Integer> res) {
        if (n == null) return;
        res.add(n.dato);
        preordenRec(n.izq, res);
        preordenRec(n.der, res);
    }

    public List<Integer> postorden() {
        List<Integer> res = new ArrayList<>();
        postordenRec(raiz, res);
        return res;
    }
    private void postordenRec(Nodo n, List<Integer> res) {
        if (n == null) return;
        postordenRec(n.izq, res);
        postordenRec(n.der, res);
        res.add(n.dato);
    }

    // ── imprimirAmplitud (BFS) ─────────────────────────────
    public List<Integer> amplitud() {
        List<Integer> res = new ArrayList<>();
        if (raiz == null) return res;
        Queue<Nodo> cola = new LinkedList<>();
        cola.add(raiz);
        while (!cola.isEmpty()) {
            Nodo n = cola.poll();
            res.add(n.dato);
            if (n.izq != null) cola.add(n.izq);
            if (n.der != null) cola.add(n.der);
        }
        return res;
    }

    // ── eliminar ───────────────────────────────────────────
    public boolean eliminar(int dato) {
        int[] eliminado = {0};
        raiz = eliminarRec(raiz, dato, eliminado);
        return eliminado[0] == 1;
    }
    private Nodo eliminarRec(Nodo n, int dato, int[] flag) {
        if (n == null) return null;
        if (dato < n.dato) {
            n.izq = eliminarRec(n.izq, dato, flag);
        } else if (dato > n.dato) {
            n.der = eliminarRec(n.der, dato, flag);
        } else {
            flag[0] = 1;
            if (n.izq == null) return n.der;
            if (n.der == null) return n.izq;
            // dos hijos: reemplazar con el sucesor inorden
            Nodo sucesor = n.der;
            while (sucesor.izq != null) sucesor = sucesor.izq;
            n.dato = sucesor.dato;
            n.der  = eliminarRec(n.der, sucesor.dato, new int[]{0});
        }
        return n;
    }

    // ── borrarArbol ────────────────────────────────────────
    public void borrarArbol() { raiz = null; }

    // clase para devolver resultado + camino recorrido
    public static class ResultadoBusqueda {
        public boolean encontrado;
        public List<Nodo> camino;
        public ResultadoBusqueda(boolean encontrado, List<Nodo> camino) {
            this.encontrado = encontrado;
            this.camino     = camino;
        }
    }

    public ResultadoBusqueda existeConCamino(int dato) {
        Nodo actual = raiz;
        List<Nodo> camino = new ArrayList<>();
        while (actual != null) {
            camino.add(actual);
            if (dato == actual.dato) return new ResultadoBusqueda(true, camino);
            actual = dato < actual.dato ? actual.izq : actual.der;
        }
        return new ResultadoBusqueda(false, camino);
    }
}