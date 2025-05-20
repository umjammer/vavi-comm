package purejavacomm;

public interface CommPortOwnershipListener {

    int PORT_OWNED = 1;
    int PORT_OWNERSHIP_REQUESTED = 3;
    int PORT_UNOWNED = 2;

    void ownershipChange(int type);
}
