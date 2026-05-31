public class Personne implements Runnable{
    int id,depart,dest;
    Immeuble im;

    public Personne(int i,int d,int de,Immeuble im){
        id=i;depart=d;dest=de;this.im=im;
    }

    public void run(){
        im.etages[depart].ajouter(this);
    }
}
