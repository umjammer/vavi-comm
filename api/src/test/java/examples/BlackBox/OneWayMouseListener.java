import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


class OneWayMouseListener implements MouseListener {

    CtlSigDisplay owner;

    public OneWayMouseListener(CtlSigDisplay var1) {
        this.owner = var1;
    }

    public void mouseClicked(MouseEvent var1) {
    }

    public void mouseEntered(MouseEvent var1) {
    }

    public void mouseExited(MouseEvent var1) {
    }

    public void mousePressed(MouseEvent var1) {
        ToggleLabel var2 = (ToggleLabel) var1.getComponent();
        var2.setState(false);
    }

    public void mouseReleased(MouseEvent var1) {
    }
}
