package pro.celikom.a1exitwitness;

final class NativeSuggestionRequestGate {
    static final class Ticket {
        final long generation;
        final String identity;
        private Ticket(long generation,String identity) {
            this.generation=generation;
            this.identity=identity;
        }
    }
    private long generation;
    private Ticket active;
    synchronized Ticket begin(String identity) {
        if(identity==null||identity.isEmpty())return null;
        if(active!=null&&active.identity.equals(identity))return null;
        Ticket next=new Ticket(++generation,identity);
        active=next;
        return next;
    }
    synchronized boolean isCurrent(Ticket ticket) {
        return ticket!=null&&active==ticket;
    }
    synchronized void finish(Ticket ticket) {
        if(ticket!=null&&active==ticket)active=null;
    }
}
