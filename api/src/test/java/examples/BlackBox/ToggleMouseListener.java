package examples.BlackBox;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


class ToggleMouseListener implements MouseListener {

    final FlowCtlDisplay owner;

    public ToggleMouseListener(FlowCtlDisplay owner) {
        this.owner = owner;
    }

    @Override
    public void mouseClicked(MouseEvent event) {
    }

    @Override
    public void mouseEntered(MouseEvent event) {
    }

    @Override
    public void mouseExited(MouseEvent event) {
    }

    @Override
    public void mousePressed(MouseEvent event) {
        ToggleLabel var2 = (ToggleLabel) event.getComponent();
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

    @Override
    public void mouseReleased(MouseEvent var1) {
    }
}
