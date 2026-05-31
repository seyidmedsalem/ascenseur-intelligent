import java.util.*;

public class Etage{
    int num;
    Queue<Personne> file=new LinkedList<>();

    public Etage(int n){num=n;}

    public synchronized void ajouter(Personne p){
        file.add(p);
        notifyAll();
    }
}
