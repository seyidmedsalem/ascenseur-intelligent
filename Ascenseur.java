import java.util.*;
import java.util.concurrent.Semaphore;

public class Ascenseur implements Runnable{
    int etage=0;
    int direction=1;
    List<Personne> cabine=new ArrayList<>();
    Immeuble im;
    Semaphore sem=new Semaphore(4);

    public Ascenseur(Immeuble im){this.im=im;}

    public void run(){
        while(true){
            cabine.removeIf(p -> {
                if(p.dest==etage){ sem.release(); return true;} return false;
            });

            Etage e=im.etages[etage];
            synchronized(e){
                while(!e.file.isEmpty()){
                    Personne p=e.file.peek();

                    if((direction==1 && p.dest>etage) ||
                       (direction==-1 && p.dest<etage)){
                        if(sem.tryAcquire()){
                            cabine.add(p);
                            e.file.poll();
                        } else break;
                    } else break;
                }
            }

            etage+=direction;
            if(etage==4) direction=-1;
            if(etage==0) direction=1;

            try{Thread.sleep(1000);}catch(Exception ex){}
        }
    }
}
