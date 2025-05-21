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
        ToggleLabel component = (ToggleLabel) event.getComponent();
        if (this.owner.port != null) {
            component.setState(!component.getState());
            if (component == this.owner.RTSLabel) {
                this.owner.port.setRTS(component.getState());
                component.setState(this.owner.port.isRTS());
            } else if (component == this.owner.DTRLabel) {
                this.owner.port.setDTR(component.getState());
                component.setState(this.owner.port.isDTR());
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }
}
