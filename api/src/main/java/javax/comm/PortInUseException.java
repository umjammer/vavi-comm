package javax.comm;

public class PortInUseException extends Exception {
   public String currentOwner;

   PortInUseException(String owner) {
      super("Port currently owned by " + owner);
      this.currentOwner = owner;
   }
}
