import java.util.ArrayList;
import java.util.List;

/** Synthetic SIGNED-shape abstract class; original publisher code is not copied. */
public abstract class fB0 implements CC2 {
    protected final boolean network;
    protected final List<VJa> listeners=new ArrayList<>();
    private UC2 selectedSpec;
    private boolean started;

    public fB0(boolean network){this.network=network;}

    public final void eLse(VJa listener){
        if(listener!=null)listeners.add(listener);
    }
    public final void tHrow(UC2 spec){
        for(VJa l:new ArrayList<>(listeners))l.cOnst(this,spec,network);
    }
    public final void wHile(UC2 spec){
        selectedSpec=spec;
        started=true;
        for(VJa l:new ArrayList<>(listeners))l.sTrictfp(this,spec,network);
    }
    public final void fInal(int bytes){
        if(!started)return;
        for(VJa l:new ArrayList<>(listeners))l.tHrow(this,selectedSpec,network,bytes);
    }
    public final void sUper(){
        if(!started)return;
        UC2 spec=selectedSpec;
        selectedSpec=null;
        started=false;
        for(VJa l:new ArrayList<>(listeners))l.cLass(this,spec,network);
    }
}
