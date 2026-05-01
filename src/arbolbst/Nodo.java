package arbolbst;

public class Nodo {
    int dato;
    Nodo izq, der;

    public Nodo(int dato) {
        this.dato = dato;
        this.izq  = null;
        this.der  = null;
    }
}