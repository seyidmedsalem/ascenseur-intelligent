public class Immeuble{
    Etage[] etages=new Etage[5];

    public Immeuble(){
        for(int i=0;i<5;i++) etages[i]=new Etage(i);
    }
}
