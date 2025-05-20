import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


class ToggleMouseListener implements MouseListener {

    CtlSigDisplay owner;

    public ToggleMouseListener(CtlSigDisplay var1) {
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
        if (this.owner.port != null) {
            var2.setState(!var2.getState());
            if (var2 == this.owner.RTSLabel) {
                this.owner.port.setRTS(var2.getState());
                var2.setState(this.owner.port.isRTS());
            } else if (var2 == this.owner.DTRLabel) {
                this.owner.port.setDTR(var2.getState());
                var2.setState(this.owner.port.isDTR());
            }
        }

    }

    public void mouseReleased(MouseEvent var1) {
    }
}
